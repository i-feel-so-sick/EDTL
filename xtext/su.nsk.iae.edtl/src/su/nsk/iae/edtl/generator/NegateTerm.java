package su.nsk.iae.edtl.generator;

import java.util.Objects;

public final class NegateTerm implements UnaryTerm {
    public final Term term;

    public NegateTerm(Term term) {
        this.term = Objects.requireNonNull(term);
    }

    @Override
    public NegateTerm copy() {
        return new NegateTerm(term.copy());
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof NegateTerm t && term.equals(t.term);
    }

    @Override
    public int hashCode() {
        return Objects.hash(NegateTerm.class, term);
    }
}
