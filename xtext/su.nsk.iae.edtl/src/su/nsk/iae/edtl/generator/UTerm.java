package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class UTerm implements Term {
    public final Term left;
    public final Term right;

    public UTerm(Term left, Term right) {
        this.left = left;
        this.right = right;
    }

    public UTerm(UTerm source) {
        this.left = source.left == null ? null : source.left.copy();
        this.right = source.right == null ? null : source.right.copy();
    }

    @Override
    public Term copy() {
        return new UTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        UTerm term = (UTerm) other;
        return Objects.equals(left, term.left) && Objects.equals(right, term.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), left, right);
    }
}
