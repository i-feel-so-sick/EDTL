package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class HighTerm implements UnaryTerm {
    public final Term term;

    public HighTerm(Term term) {
        this.term = term;
    }

    public HighTerm(HighTerm source) {
        this.term = source.term == null ? null : source.term.copy();
    }

    @Override
    public HighTerm copy() {
        return new HighTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        HighTerm value = (HighTerm) other;
        return Objects.equals(term, value.term);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), term);
    }
}
