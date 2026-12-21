package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class GTerm implements Term {
    public final Term term;

    public GTerm(Term term) {
        this.term = term;
    }

    public GTerm(GTerm source) {
        this.term = source.term == null ? null : source.term.copy();
    }

    @Override
    public GTerm copy() {
        return new GTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        GTerm value = (GTerm) other;
        return Objects.equals(term, value.term);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), term);
    }
}
