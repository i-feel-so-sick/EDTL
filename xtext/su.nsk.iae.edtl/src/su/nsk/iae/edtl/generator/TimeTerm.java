package su.nsk.iae.edtl.generator;

import java.util.Objects;

public class TimeTerm implements PrimaryTerm {
    public final String interval;
    public final Attribute attribute;

    public TimeTerm(String interval, Attribute attribute) {
        this.interval = interval;
        this.attribute = attribute;
    }

    public TimeTerm(TimeTerm source) {
        this.interval = source.interval;
        this.attribute = source.attribute;
    }

    @Override
    public TimeTerm copy() {
        return new TimeTerm(this);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        TimeTerm term = (TimeTerm) other;
        return Objects.equals(interval, term.interval) && Objects.equals(attribute, term.attribute);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), interval, attribute);
    }
}
