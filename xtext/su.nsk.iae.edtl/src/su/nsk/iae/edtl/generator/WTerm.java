package su.nsk.iae.edtl.generator;

import java.util.Objects;

public final class WTerm implements Term {
    public final Term left;
    public final Term right;

    public WTerm(Term left, Term right) {
        this.left = Objects.requireNonNull(left);
        this.right = Objects.requireNonNull(right);
    }

    @Override
    public WTerm copy() {
        return new WTerm(left.copy(), right.copy());
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof WTerm t && left.equals(t.left) && right.equals(t.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(WTerm.class, left, right);
    }
}
