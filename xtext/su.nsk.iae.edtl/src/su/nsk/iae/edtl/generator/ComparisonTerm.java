package su.nsk.iae.edtl.generator;

import java.util.Objects;

public final class ComparisonTerm implements Term {
    public final Term left;
    public final Term right;
    public final String operator;

    public ComparisonTerm(Term left, String operator, Term right) {
        this.left = Objects.requireNonNull(left);
        this.right = Objects.requireNonNull(right);
        this.operator = Objects.requireNonNull(operator);
    }

    @Override
    public Term copy() {
        return new ComparisonTerm(left.copy(), operator, right.copy());
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ComparisonTerm)) {
            return false;
        }
        ComparisonTerm t = (ComparisonTerm) other;
        return left.equals(t.left) && operator.equals(t.operator) && right.equals(t.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), left, operator, right);
    }
}
