package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class ImplTerm implements Term {
    public final Term left;
    public final Term right;

    public ImplTerm(Term left, Term right) {
        this.left = left;
        this.right = right;
    }

    public ImplTerm(ImplTerm source) {
        this.left = source.left == null ? null : source.left.copy();
        this.right = source.right == null ? null : source.right.copy();
    }

    @Override
    public Term copy() {
        return new ImplTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        ImplTerm term = (ImplTerm) other;
        return Objects.equals(left, term.left) && Objects.equals(right, term.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), left, right);
    }
}
