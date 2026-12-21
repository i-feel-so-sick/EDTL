package su.nsk.iae.edtl.generator;

public enum Attribute {
    TRIGGER(true),
    INVARIANT(true),
    FINAL(false),
    DELAY(false),
    REACTION(true),
    RELEASE(false);

    private final boolean defaultValue;

    Attribute(boolean defaultValue) {
        this.defaultValue = defaultValue;
    }

    public boolean defaultValue() {
        return defaultValue;
    }
}
