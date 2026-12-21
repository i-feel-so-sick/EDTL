package su.nsk.iae.edtl.validation;

import java.math.BigInteger;
import java.util.*;

import org.eclipse.emf.ecore.EObject;

import su.nsk.iae.edtl.edtl.*;
import su.nsk.iae.edtl.generator.*;

public final class ExpressionTypeChecker {
    public static final String TYPE = EdtlIssueCodes.TYPE_MISMATCH;
    public static final String ARITY = EdtlIssueCodes.MACRO_ARITY;
    public static final String CYCLE = EdtlIssueCodes.RECURSIVE_DEFINITION;
    public static final String CONSTANT = EdtlIssueCodes.INVALID_CONSTANT;
    public static final String LIMIT = EdtlIssueCodes.EXPANSION_LIMIT;
    public static final String DIVISOR = EdtlIssueCodes.POSSIBLE_ZERO_DIVISOR;
    private static final int MAX_NODES = 100_000, MAX_DEPTH = 256;

    public enum Type {
        BOOL, INT
    }

    public record Diagnostic(String code, String message, EObject location, boolean warning) {
    }

    private static final class Problem extends RuntimeException {
        private static final long serialVersionUID = 1L;
        final Diagnostic diagnostic;

        Problem(String code, String message, EObject location) {
            diagnostic = new Diagnostic(code, message, location, false);
        }
    }

    private static final class Slot {
        Slot parent = this;
        Type type;

        Slot(Type type) {
            this.type = type;
        }

        Slot root() {
            if (parent != this) {
                parent = parent.root();
            }
            return parent;
        }
    }

    private record Typed(Slot slot, BigInteger constant, EObject actual) {
        Typed(Type type) {
            this(new Slot(type), null, null);
        }

        Typed(Type type, BigInteger constant) {
            this(new Slot(type), constant, null);
        }

        Typed at(EObject e) {
            return new Typed(slot, constant, actual == null ? e : actual);
        }
    }
    private final List<Diagnostic> diagnostics = new ArrayList<>();
    private final Deque<EObject> active = new ArrayDeque<>();
    private int nodes;
    private boolean inRequirement;

    private ExpressionTypeChecker() {
    }

    public static List<Diagnostic> check(Model model) {
        var checker = new ExpressionTypeChecker();
        for (Abbr a : model.getAbbrs()) {
            checker.checkRoot(a.getExpr(), a, Map.of(), false);
        }
        for (Macros m : model.getMacroses()) {
            Map<Variable, Typed> env = new IdentityHashMap<>();
            if (m.getArgs() != null) {
                for (Variable v : m.getArgs().getVars()) {
                    env.put(v, new Typed((Type) null));
                }
            }
            checker.checkRoot(m.getExpr(), m, env, false);
        }
        for (Requirement r : model.getReqs()) {
            for (Expression e : LtlGenerator.expressions(r)) {
                if (e != null) {
                    checker.checkRoot(e, null, Map.of(), true);
                }
            }
        }
        return List.copyOf(new LinkedHashSet<>(checker.diagnostics));
    }

    private void checkRoot(Expression e, EObject declaration, Map<Variable, Typed> env, boolean requireBool) {
        active.clear();
        nodes = 0;
        inRequirement = requireBool;
        if (declaration != null) {
            active.add(declaration);
        }
        try {
            if (e == null) {
                return;
            }
            Typed t = infer(e, env, 0);
            if (requireBool) {
                require(t, Type.BOOL, e, "Requirement section");
            }
            MacroExpander.expand(e);
        } catch (Problem p) {
            if (p.diagnostic.code() != null) {
                diagnostics.add(p.diagnostic);
            }
        } catch (IllegalArgumentException ex) {
            diagnostics.add(new Diagnostic(LIMIT, ex.getMessage(), e, false));
        } finally {
            active.clear();
        }
    }

    private static Problem fail(String code, String msg, EObject e) {
        return new Problem(code, msg, e);
    }

    private static String name(EObject e) {
        return e instanceof Abbr a ? a.getName() : ((Macros) e).getName();
    }

    private void enter(EObject declaration, EObject call) {
        if (active.contains(declaration)) {
            StringJoiner names = new StringJoiner(" -> ");
            active.forEach(d -> names.add(name(d)));
            names.add(name(declaration));
            throw fail(CYCLE, "Recursive ABBR/MACROS cycle: " + names, call);
        }
        active.addLast(declaration);
    }

    private static void require(Typed t, Type expected, EObject e, String context) {
        Slot slot = t.slot.root();
        if (slot.type == null) {
            slot.type = expected;
        } else if (slot.type != expected) {
            throw fail(TYPE, context + " expects " + expected + ", got " + slot.type, t.actual != null ? t.actual : e);
        }
    }

    private static void equalTypes(Typed a, Typed b, EObject e) {
        Slot x = a.slot.root(), y = b.slot.root();
        if (x == y) {
            return;
        }
        if (x.type != null && y.type != null && x.type != y.type) {
            throw fail(TYPE, "Equality requires operands of the same type (" + x.type + " and " + y.type + ")", b.actual != null
                ? b.actual : a.actual != null ? a.actual : e);
        }
        if (x.type == null) {
            x.type = y.type;
        }
        y.parent = x;
    }

    private static BigInteger parseInt(String value, EObject e) {
        try {
            return IntegerMath.parse(value);
        } catch (IllegalArgumentException ex) {
            throw fail(CONSTANT, ex.getMessage(), e);
        }
    }

    private Typed infer(Expression e, Map<Variable, Typed> env, int depth) {
        if (e == null) {
            throw fail(null, "Incomplete expression", null);
        }
        if (++nodes > MAX_NODES || depth > MAX_DEPTH) {
            throw fail(LIMIT, "ABBR/MACROS expansion limit exceeded", e);
        }
        if (e instanceof PrimaryExpression p) {
            if (p.getConstant() != null) {
                String c = p.getConstant();
                return c.equals("TRUE") || c.equals("FALSE") ? new Typed(Type.BOOL) : new Typed(Type.INT, parseInt(c,
                    p));
            }
            if (p.getTau() != null) {
                return new Typed(Type.BOOL);
            }
            if (p.getNestExpr() != null) {
                return infer(p.getNestExpr(), env, depth + 1);
            }
            if (p.getV() != null) {
                CrossVarAbbr ref = p.getV();
                if (ref.eIsProxy()) {
                    throw fail(null, "Unresolved identifier", p);
                }
                if (ref instanceof Abbr a) {
                    enter(a, p);
                    try {
                        return infer(a.getExpr(), Map.of(), depth + 1);
                    } finally {
                        active.removeLast();
                    }
                }
                if (ref instanceof Variable var) {
                    if (env.containsKey(var)) {
                        return env.get(var);
                    }
                    if (var.eContainer() instanceof VarDeclaration d) {
                        if ("BOOL".equals(d.getType())) {
                            return new Typed(Type.BOOL);
                        }
                        if ("INT".equals(d.getType())) {
                            return new Typed(Type.INT);
                        }
                    }
                    throw fail(null, "Unresolved variable type", p);
                }
            }
            if (p.getMacros() != null) {
                Macros m = p.getMacros();
                if (m.eIsProxy()) {
                    throw fail(null, "Unresolved macro", p);
                }
                int expected = MacroExpander.expectedArguments(m), actual = MacroExpander.actualArguments(p);
                if (expected != actual) {
                    throw fail(ARITY, "Macro " + m.getName() + " expects " + expected + " arguments, got " + actual,
                        p);
                }
                Map<Variable, Typed> bindings = new IdentityHashMap<>();
                for (int i = 0; i < actual; i++) {
                    Object raw = p.getArgs().getElements().get(i);
                    Expression arg = AstExpressions.argument(raw);
                    bindings.put(m.getArgs().getVars().get(i), infer(arg, env, depth + 1).at(raw instanceof Expression x
                        ? x : p));
                }
                enter(m, p);
                try {
                    return infer(m.getExpr(), bindings, depth + 1);
                } finally {
                    active.removeLast();
                }
            }
            throw fail(null, "Incomplete or unresolved expression", p);
        }
        if (e instanceof UnExpression u) {
            Typed t = infer(e.getRight(), env, depth + 1);
            String op = u.getUnOp();
            if ("+".equals(op) || "-".equals(op)) {
                require(t, Type.INT, e, op);
                return new Typed(Type.INT, t.constant == null ? null : op.equals("-") ? t.constant.negate() : t.constant);
            }
            require(t, Type.BOOL, e, op);
            return new Typed(Type.BOOL);
        }
        Typed l = infer(e.getLeft(), env, depth + 1), r = infer(e.getRight(), env, depth + 1);
        String op = AstExpressions.binaryOperator(e);
        switch (op) {
            case "AND", "OR", "XOR":
                require(l, Type.BOOL, e, op);
                require(r, Type.BOOL, e, op);
                return new Typed(Type.BOOL);
            case "=", "==", "<>":
                equalTypes(l, r, e);
                return new Typed(Type.BOOL);
            case "<", ">", "<=", ">=":
                require(l, Type.INT, e, op);
                require(r, Type.INT, e, op);
                return new Typed(Type.BOOL);
            case "+", "-", "*", "/", "MOD":
                require(l, Type.INT, e, op);
                require(r, Type.INT, e, op);
                if (op.equals("/") || op.equals("MOD")) {
                    if (r.constant != null && r.constant.signum() == 0) {
                        throw fail(CONSTANT, "Division or MOD by zero", r.actual != null ? r.actual : e.getRight());
                    }
                    if (r.constant == null && inRequirement) {
                        diagnostics.add(new Diagnostic(DIVISOR, "Divisor may be zero; ensure it is nonzero before evaluation",
                            r.actual != null ? r.actual : e.getRight(), true));
                    }
                }
                try {
                    return new Typed(Type.INT, l.constant != null && r.constant != null ? IntegerMath.apply(op, l.constant,
                        r.constant) : null);
                } catch (IllegalArgumentException ex) {
                    throw fail(CONSTANT, ex.getMessage(), e);
                }
            default:
                throw fail(TYPE, "Unsupported operator: " + op, e);
        }
    }
}
