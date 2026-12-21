package su.nsk.iae.edtl.generator;

import java.util.Objects;

public final class XorTerm implements Term {
    public final Term left;
    public final Term right;

    public XorTerm(Term left, Term right) {
        this.left = Objects.requireNonNull(left);
        this.right = Objects.requireNonNull(right);
    }

    @Override
    public Term copy() {
        return new XorTerm(left.copy(), right.copy());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof XorTerm && left.equals(((XorTerm) other).left) && right.equals(((XorTerm) other).right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), left, right);
    }
}
