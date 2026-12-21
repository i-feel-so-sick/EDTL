package su.nsk.iae.edtl.generator;

import org.eclipse.emf.ecore.EStructuralFeature;

import su.nsk.iae.edtl.edtl.*;

public final class AstExpressions {
    private AstExpressions() {
    }

    public static String binaryOperator(Expression e) {
        String kind = e.eClass().getName();
        if (kind.equals("AddExpression") || kind.equals("MulExpression")) {
            EStructuralFeature f = e.eClass().getEStructuralFeature(kind.equals("AddExpression") ? "addOp" : "mulOp");
            return (String) e.eGet(f);
        }
        if (kind.equals("EquExpression") && e instanceof EquExpression x) {
            return x.getEquOp().getLiteral();
        }
        if (kind.equals("CompExpression") && e instanceof CompExpression x) {
            return x.getCompOp().getLiteral();
        }
        if (kind.equals("AndExpression")) {
            return "AND";
        }
        if (kind.equals("XorExpression")) {
            return "XOR";
        }
        if (e.getOrOp() != null) {
            return "OR";
        }
        throw new IllegalArgumentException("Unsupported expression: " + kind);
    }

    public static Expression argument(Object value) {
        if (value instanceof Expression e) {
            return e;
        }
        if (value instanceof CrossVarAbbr ref) {
            PrimaryExpression p = EdtlFactory.eINSTANCE.createPrimaryExpression();
            p.setV(ref);
            return p;
        }
        throw new IllegalArgumentException("Missing macro argument");
    }
}
