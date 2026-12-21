package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class VarTerm implements PrimaryTerm {
    public final String name;

    public VarTerm(String name) {
        this.name = name;
    }

    public VarTerm(VarTerm source) {
        this.name = source.name;
    }

    @Override
    public VarTerm copy() {
        return new VarTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        VarTerm term = (VarTerm) other;
        return Objects.equals(name, term.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), name);
    }
}
