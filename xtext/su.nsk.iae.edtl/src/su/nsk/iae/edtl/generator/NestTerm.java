package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class NestTerm implements PrimaryTerm {
    public final Term term;

    public NestTerm(Term term) {
        this.term = term;
    }

    public NestTerm(NestTerm source) {
        this.term = source.term == null ? null : source.term.copy();
    }

    @Override
    public NestTerm copy() {
        return new NestTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        NestTerm value = (NestTerm) other;
        return Objects.equals(term, value.term);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), term);
    }
}
