package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class LowTerm implements UnaryTerm {
    public final Term term;

    public LowTerm(Term term) {
        this.term = term;
    }

    public LowTerm(LowTerm source) {
        this.term = source.term == null ? null : source.term.copy();
    }

    @Override
    public LowTerm copy() {
        return new LowTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        LowTerm value = (LowTerm) other;
        return Objects.equals(term, value.term);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), term);
    }
}
