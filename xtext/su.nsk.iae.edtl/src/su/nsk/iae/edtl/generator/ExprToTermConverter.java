package su.nsk.iae.edtl.generator;

import su.nsk.iae.edtl.edtl.*;

public final class ExprToTermConverter {
    private final Expression expr;
    private final Attribute attribute;

    public ExprToTermConverter(Expression expr, Attribute attribute) {
        this.expr = expr;
        this.attribute = attribute;
    }

    public static Term convertOrDefault(Expression expr, Attribute attribute, Term defaultTerm) {
        return expr == null ? defaultTerm : new ExprToTermConverter(expr, attribute).convert();
    }

    public Term convert() {
        return convertExprToTerm(expr);
    }

    private Term convertExprToTerm(Expression e) {
        if (e == null) {
            throw new IllegalArgumentException("Missing operand");
        }
        if (e instanceof PrimaryExpression) {
            PrimaryExpression p = (PrimaryExpression) e;
            if (p.getConstant() != null) {
                if ("TRUE".equals(p.getConstant())) {
                    return new BoolTerm(true);
                }
                if ("FALSE".equals(p.getConstant())) {
                    return new BoolTerm(false);
                }
                return new IntTerm(p.getConstant());
            }
            if (p.getTau() != null) {
                return new TimeTerm(p.getTau().getTime().getInterval(), attribute);
            }
            if (p.getV() instanceof Variable && !p.getV().eIsProxy()) {
                return new VarTerm(p.getV().getName());
            }
            if (p.getNestExpr() != null) {
                return convertExprToTerm(p.getNestExpr());
            }
            throw new IllegalArgumentException("Unexpanded or unsupported primary expression");
        }
        if (e instanceof UnExpression) {
            Term operand = convertExprToTerm(e.getRight());
            switch (((UnExpression) e).getUnOp()) {
                case "NOT":
                case "!":
                    return new NotTerm(operand);
                case "+":
                    return operand;
                case "-":
                    return new NegateTerm(operand);
                case "FE":
                    return new FeTerm(operand);
                case "RE":
                    return new ReTerm(operand);
                case "HIGH":
                    return new HighTerm(operand);
                case "LOW":
                    return new LowTerm(operand);
                default:
                    throw new IllegalArgumentException("Unsupported unary operator");
            }
        }
        Term l = convertExprToTerm(e.getLeft()), r = convertExprToTerm(e.getRight());
        return switch (AstExpressions.binaryOperator(e)) {
            case "AND" -> new AndTerm(l, r);
            case "OR" -> new OrTerm(l, r);
            case "XOR" -> new XorTerm(l, r);
            case "+", "-", "*", "/", "MOD" -> new ArithmeticTerm(l, AstExpressions.binaryOperator(e), r);
            case "=", "==", "<>", "<", ">", "<=", ">=" -> new ComparisonTerm(l, AstExpressions.binaryOperator(e),
                r);
            default -> throw new IllegalArgumentException("Unsupported binary expression");
        };
    }
}
