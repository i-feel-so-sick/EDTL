package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class BoolTerm implements PrimaryTerm {
    public final boolean value;

    public BoolTerm(boolean value) {
        this.value = value;
    }

    public BoolTerm(BoolTerm source) {
        this.value = source.value;
    }

    @Override
    public BoolTerm copy() {
        return new BoolTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        BoolTerm term = (BoolTerm) other;
        return value == term.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), value);
    }
}
