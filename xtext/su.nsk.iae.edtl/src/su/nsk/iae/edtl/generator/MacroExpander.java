package su.nsk.iae.edtl.generator;

import java.util.*;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;

import su.nsk.iae.edtl.edtl.*;

public final class MacroExpander {
    private static final EdtlFactory F = EdtlFactory.eINSTANCE;
    private static final int MAX_DEPTH = 256;
    private static final int MAX_NODES = 100_000;
    private final Deque<EObject> active = new ArrayDeque<>();
    private int nodes;

    public static Expression expand(Expression expression) {
        Expression result = new MacroExpander().visit(expression, Collections.emptyMap(), 0);
        if (result != null) {
            checkSize(result);
        }
        return result;
    }

    private record NodeDepth(EObject node, int depth) {
    }

    private static void checkSize(Expression expression) {
        Deque<NodeDepth> todo = new ArrayDeque<>();
        todo.add(new NodeDepth(expression, 0));
        int count = 0;
        while (!todo.isEmpty()) {
            NodeDepth n = todo.removeLast();
            if (++count > MAX_NODES || n.depth() > MAX_DEPTH) {
                throw new IllegalArgumentException("ABBR/MACROS expansion limit exceeded");
            }
            for (EObject child : n.node().eContents()) {
                todo.add(new NodeDepth(child, n.depth() + 1));
            }
        }
    }

    private static String name(EObject x) {
        return x instanceof Macros ? ((Macros) x).getName() : ((Abbr) x).getName();
    }

    private void enter(EObject declaration) {
        if (active.contains(declaration)) {
            StringJoiner path = new StringJoiner(" -> ");
            active.forEach(x -> path.add(name(x)));
            path.add(name(declaration));
            throw new IllegalArgumentException("Recursive ABBR/MACROS cycle: " + path);
        }
        active.addLast(declaration);
    }

    private static PrimaryExpression wrap(Expression expression) {
        if (expression instanceof PrimaryExpression) {
            return (PrimaryExpression) expression;
        }
        PrimaryExpression result = F.createPrimaryExpression();
        result.setNestExpr(expression);
        return result;
    }

    private Expression reference(CrossVarAbbr reference, Map<Variable, Expression> parameters, int depth) {
        if (reference == null || reference.eIsProxy()) {
            throw new IllegalArgumentException("Unresolved variable or abbreviation");
        }
        if (reference instanceof Variable && parameters.containsKey(reference)) {
            return copyBound(parameters.get(reference), depth + 1);
        }
        if (reference instanceof Abbr) {
            enter(reference);
            try {
                return visit(((Abbr) reference).getExpr(), Collections.emptyMap(), depth + 1);
            } finally {
                active.removeLast();
            }
        }
        PrimaryExpression result = F.createPrimaryExpression();
        result.setV(reference);
        return result;
    }

    public static int expectedArguments(Macros macro) {
        return macro.getArgs() == null ? 0 : macro.getArgs().getVars().size();
    }

    public static int actualArguments(PrimaryExpression call) {
        return call.getArgs() == null ? 0 : call.getArgs().getElements().size();
    }

    public static void checkArity(PrimaryExpression call) {
        Macros macro = call.getMacros();
        if (macro == null || macro.eIsProxy()) {
            return;
        }
        int expected = expectedArguments(macro), actual = actualArguments(call);
        if (expected != actual) {
            throw new IllegalArgumentException("Macro " + macro.getName() + " expects " + expected + " arguments, got "
                + actual);
        }
    }

    private Expression copyBound(Expression expression, int depth) {
        int count = 1;
        for (Iterator<EObject> it = expression.eAllContents(); it.hasNext(); ) {
            it.next();
            if (++count > MAX_NODES - nodes) {
                throw new IllegalArgumentException("ABBR/MACROS expansion limit exceeded");
            }
        }
        nodes += count;
        if (nodes > MAX_NODES || depth > MAX_DEPTH) {
            throw new IllegalArgumentException("ABBR/MACROS expansion limit exceeded");
        }
        return EcoreUtil.copy(expression);
    }

    private Expression visit(Expression expression, Map<Variable, Expression> parameters, int depth) {
        if (expression == null) {
            return null;
        }
        if (++nodes > MAX_NODES || depth > MAX_DEPTH) {
            throw new IllegalArgumentException("ABBR/MACROS expansion limit exceeded");
        }
        if (expression instanceof PrimaryExpression) {
            PrimaryExpression p = (PrimaryExpression) expression;
            if (p.getMacros() != null) {
                Macros macro = p.getMacros();
                if (macro.eIsProxy()) {
                    throw new IllegalArgumentException("Unresolved macro");
                }
                checkArity(p);
                Map<Variable, Expression> bindings = new IdentityHashMap<>();
                for (int i = 0; i < expectedArguments(macro); i++) {
                    bindings.put(macro.getArgs().getVars().get(i), visit(AstExpressions.argument(p.getArgs().getElements().get(i)),
                        parameters, depth + 1));
                }
                enter(macro);
                try {
                    return wrap(visit(macro.getExpr(), bindings, depth + 1));
                } finally {
                    active.removeLast();
                }
            }
            if (p.getV() != null) {
                return wrap(reference(p.getV(), parameters, depth + 1));
            }
            PrimaryExpression result;
            if (p.getNestExpr() != null) {
                result = F.createPrimaryExpression();
                result.setNestExpr(visit(p.getNestExpr(), parameters, depth + 1));
            } else {
                result = EcoreUtil.copy(p);
            }
            return result;
        }
        Expression result = (Expression) F.create(expression.eClass());
        for (var attr : expression.eClass().getEAllAttributes()) {
            if (expression.eIsSet(attr)) {
                result.eSet(attr, expression.eGet(attr));
            }
        }
        if (expression.getLeft() != null) {
            result.setLeft(visit(expression.getLeft(), parameters, depth + 1));
        }
        if (expression.getRight() != null) {
            Expression right = visit(expression.getRight(), parameters, depth + 1);
            result.setRight(right instanceof XorExpression ? (XorExpression) right : wrap(right));
        }
        return result;
    }
}
