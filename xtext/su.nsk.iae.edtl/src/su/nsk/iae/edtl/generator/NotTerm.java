package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class NotTerm implements UnaryTerm {
    public final Term term;

    public NotTerm(Term term) {
        this.term = term;
    }

    public NotTerm(NotTerm source) {
        this.term = source.term == null ? null : source.term.copy();
    }

    @Override
    public NotTerm copy() {
        return new NotTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        NotTerm value = (NotTerm) other;
        return Objects.equals(term, value.term);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), term);
    }
}
