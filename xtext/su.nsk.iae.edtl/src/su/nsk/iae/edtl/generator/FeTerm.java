package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class FeTerm implements UnaryTerm {
    public final Term term;

    public FeTerm(Term term) {
        this.term = term;
    }

    public FeTerm(FeTerm source) {
        this.term = source.term == null ? null : source.term.copy();
    }

    @Override
    public FeTerm copy() {
        return new FeTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        FeTerm value = (FeTerm) other;
        return Objects.equals(term, value.term);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), term);
    }
}
