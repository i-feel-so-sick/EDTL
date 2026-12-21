package su.nsk.iae.edtl.validation;

import java.util.*;

import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.EcoreUtil2;
import org.eclipse.xtext.Keyword;
import org.eclipse.xtext.nodemodel.ICompositeNode;
import org.eclipse.xtext.nodemodel.ILeafNode;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;
import org.eclipse.xtext.validation.Check;

import su.nsk.iae.edtl.edtl.*;
import su.nsk.iae.edtl.generator.*;

public class EdtlValidator extends AbstractEdtlValidator {
    private static final EdtlPackage P = EdtlPackage.eINSTANCE;

    private Model model(EObject e) {
        return EcoreUtil2.getContainerOfType(e, Model.class);
    }

    private List<Variable> globals(Model m) {
        List<Variable> result = new ArrayList<>();
        m.getDeclVarInput().forEach(b -> b.getVarDecls().forEach(d -> result.add(d.getV())));
        m.getDeclVarOutput().forEach(b -> b.getVarDecls().forEach(d -> result.add(d.getV())));
        return result;
    }

    private void unique(Map<String, EObject> names, String name, EObject object, EStructuralFeature feature) {
        if (name != null && names.putIfAbsent(name, object) != null) {
            error("Duplicate or conflicting name: " + name, object, feature, EdtlIssueCodes.DUPLICATE_NAME);
        }
    }

    @Check
    public void checkGlobalNames(Model m) {
        Map<String, EObject> names = new HashMap<>();
        for (Variable v : globals(m)) {
            if (v != null) {
                unique(names, v.getName(), v, P.getCrossVarAbbr_Name());
            }
        }
        for (Abbr a : m.getAbbrs()) {
            unique(names, a.getName(), a, P.getCrossVarAbbr_Name());
        }
        for (Macros macro : m.getMacroses()) {
            unique(names, macro.getName(), macro, P.getMacros_Name());
        }
        for (Requirement r : m.getReqs()) {
            unique(names, r.getName(), r, P.getRequirement_Name());
        }
    }

    @Check
    public void checkFormalParameters(Macros m) {
        if (m.getArgs() == null) {
            return;
        }
        Map<String, EObject> names = new HashMap<>();
        for (Variable v : m.getArgs().getVars()) {
            unique(names, v.getName(), v, P.getCrossVarAbbr_Name());
        }
    }

    @Check
    public void checkAssignment(VarAssign assignment) {
        Variable v = assignment.getVariable();
        if (v == null || v.eIsProxy() || !(v.eContainer() instanceof VarDeclaration)) {
            return;
        }
        String type = ((VarDeclaration) v.eContainer()).getType(), value = assignment.getValue();
        if (value == null) {
            return;
        }
        boolean bool = "TRUE".equals(value) || "FALSE".equals(value);
        if (("BOOL".equals(type) && !bool) || ("INT".equals(type) && bool)) {
            error("Wrong value for " + type, P.getVarAssign_Value(), EdtlIssueCodes.TYPE_MISMATCH);
        } else if (!bool) {
            try {
                IntegerMath.parse(value);
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage(), P.getVarAssign_Value(), EdtlIssueCodes.INVALID_CONSTANT);
            }
        }
    }

    @Check
    public void checkUnusedVariable(Variable v) {
        Model m = model(v);
        if (m != null && EcoreUtil.UsageCrossReferencer.find(v, m).isEmpty()) {
            warning("Variable is never used", P.getCrossVarAbbr_Name(), EdtlIssueCodes.UNUSED_VARIABLE);
        }
    }

    @Check
    public void checkEmptyInit(VarInit block) {
        if (block.getVarAssign().isEmpty()) {
            warning("VAR_INIT is empty", P.getVarInit_VarAssign(), EdtlIssueCodes.EMPTY_INITIALIZATION);
        }
    }

    @Check
    public void checkIntervalMultiplicity(Model m) {
        ICompositeNode node = NodeModelUtils.getNode(m);
        int count = 0;
        if (node != null) {
            for (ILeafNode leaf : node.getLeafNodes()) {
                if (!leaf.isHidden() && leaf.getGrammarElement() instanceof Keyword && "INTERVAL".equals(((Keyword) leaf.getGrammarElement()).getValue())) {
                    count++;
                }
            }
        }
        if (count > 1) {
            error("Only one global INTERVAL declaration is allowed", P.getModel_GlobInterval(), EdtlIssueCodes.INVALID_TIME);
        }
        if (m.getGlobInterval() == null && !m.getReqs().isEmpty()) {
            warning("LTL generation: INTERVAL not specified; default 10ms will be used", m.getReqs().get(0), P.getRequirement_Name(),
                EdtlIssueCodes.DEFAULT_INTERVAL);
        }
    }

    @Check
    public void checkTimeLiteral(TimeLiteral literal) {
        String text = literal.getInterval();
        if (text == null) {
            return;
        }
        long duration;
        try {
            duration = TimeIntervalParser.parseTimeIntervalToNanos(text);
            if (literal.eContainer() instanceof GlobInterval) {
                TimeIntervalParser.positiveInterval(text);
            }
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage(), P.getTimeLiteral_Interval(), EdtlIssueCodes.INVALID_TIME);
            return;
        }
        try {
            long resolution = TimeIntervalParser.resolution();
            if (duration % resolution != 0) {
                warning("Time literal is finer than the configured resolution; exact value retained", P.getTimeLiteral_Interval(),
                    EdtlIssueCodes.TIME_RESOLUTION);
            }
        } catch (IllegalArgumentException ex) {
            error("Invalid edtl.time.resolution: " + ex.getMessage(), P.getTimeLiteral_Interval(), EdtlIssueCodes.INVALID_TIME);
        }
        if (literal.eContainer() instanceof TauExpression) {
            Model m = model(literal);
            if (m == null) {
                return;
            }
            try {
                long interval = TimeIntervalParser.positiveInterval(LtlGenerator.interval(m));
                try {
                    var d = TimeIntervalParser.discretize(duration, interval);
                    if (d.remainderNanos() != 0) {
                        warning("TAU is not a multiple of INTERVAL; rounded " + (TimeIntervalParser.rounding() == TimeIntervalParser.Rounding.FLOOR
                            ? "down" : "up") + " to " + d.cycles() + " cycles for LTL" + (duration > 0 && d.cycles() == 0
                            ? " (nonzero delay becomes zero cycles)" : ""), P.getTimeLiteral_Interval(), EdtlIssueCodes.TIME_ROUNDING);
                    }
                } catch (IllegalArgumentException ex) {
                    error(ex.getMessage(), P.getTimeLiteral_Interval(), EdtlIssueCodes.INVALID_TIME);
                }
            } catch (IllegalArgumentException | NullPointerException ignored) {
            }
        }
    }

    @Check
    public void checkStaticSemantics(Model m) {
        for (ExpressionTypeChecker.Diagnostic d : ExpressionTypeChecker.check(m)) {
            if (d.location() == null || d.location().eResource() != m.eResource()) {
                continue;
            }
            if (d.warning()) {
                warning(d.message(), d.location(), null, d.code());
            } else {
                error(d.message(), d.location(), null, d.code());
            }
        }
    }

    @Check
    public void checkRequirement(Requirement r) {
        Expression[] expr = LtlGenerator.expressions(r);
        StringJoiner missing = new StringJoiner(", ");
        for (int i = 0; i < expr.length; i++) {
            if (expr[i] == null) {
                missing.add(Attribute.values()[i].name() + "=" + String.valueOf(Attribute.values()[i].defaultValue()).toUpperCase(Locale.ROOT));
            }
        }
        if (missing.length() > 0 && Boolean.parseBoolean(System.getProperty("edtl.warnDefaults", "true"))) {
            warning("Default sections: " + missing, P.getRequirement_Name(), EdtlIssueCodes.DEFAULT_ATTRIBUTES);
        }
    }

    @Check
    public void checkOperatorStyle(Model m) {
        boolean words = false, symbols = false;
        for (Iterator<EObject> it = m.eAllContents(); it.hasNext(); ) {
            EObject n = it.next();
            if (n instanceof Expression) {
                Expression e = (Expression) n;
                List<String> operators = new ArrayList<>();
                operators.add(e.getOrOp());
                if (e instanceof AndExpression) {
                    operators.add(((AndExpression) e).getAndOp());
                }
                if (e instanceof UnExpression) {
                    operators.add(((UnExpression) e).getUnOp());
                }
                for (String op : operators) {
                    words |= "AND".equals(op) || "OR".equals(op) || "NOT".equals(op);
                    symbols |= "&&".equals(op) || "||".equals(op) || "!".equals(op);
                }
            }
        }
        if (words && symbols) {
            warning("Use a consistent logical operator style (word or symbolic operators)", P.getModel_Reqs(), EdtlIssueCodes.MIXED_OPERATOR_STYLE);
        }
    }
}
