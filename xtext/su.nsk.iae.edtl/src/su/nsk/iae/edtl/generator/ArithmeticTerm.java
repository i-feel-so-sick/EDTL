package su.nsk.iae.edtl.generator;

import java.util.Objects;
import java.util.Set;

public final class ArithmeticTerm implements Term {
    public final Term left;
    public final Term right;
    public final String operator;

    public ArithmeticTerm(Term left, String operator, Term right) {
        if (!Set.of("+", "-", "*", "/", "MOD").contains(operator)) {
            throw new IllegalArgumentException("Unknown arithmetic operator: " + operator);
        }
        this.left = Objects.requireNonNull(left);
        this.right = Objects.requireNonNull(right);
        this.operator = operator;
    }

    @Override
    public ArithmeticTerm copy() {
        return new ArithmeticTerm(left.copy(), operator, right.copy());
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ArithmeticTerm t && left.equals(t.left) && right.equals(t.right) && operator.equals(t.operator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ArithmeticTerm.class, left, operator, right);
    }
}
