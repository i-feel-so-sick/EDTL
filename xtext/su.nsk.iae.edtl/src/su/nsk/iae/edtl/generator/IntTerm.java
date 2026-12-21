package su.nsk.iae.edtl.generator;

import java.math.BigInteger;
import java.util.Objects;

public final class IntTerm implements PrimaryTerm {
    public final BigInteger value;

    public IntTerm(String value) {
        this.value = IntegerMath.parse(value);
    }

    @Override
    public IntTerm copy() {
        return new IntTerm(value.toString());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof IntTerm && value.equals(((IntTerm) other).value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), value);
    }
}
