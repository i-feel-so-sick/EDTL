package su.nsk.iae.edtl.validation;

/** Stable diagnostic identifiers shared by validation and generation. */
public final class EdtlIssueCodes {
    private EdtlIssueCodes() {
    }

    public static final String TYPE_MISMATCH = "EDTL-E002";
    public static final String MACRO_ARITY = "EDTL-E003";
    public static final String RECURSIVE_DEFINITION = "EDTL-E004";
    public static final String INVALID_TIME = "EDTL-E005";
    public static final String INVALID_CONSTANT = "EDTL-E006";
    public static final String EXPANSION_LIMIT = "EDTL-E007";
    public static final String GENERATION_FAILURE = "EDTL-E008";
    public static final String EXTENSION_FAILURE = "EDTL-E009";
    public static final String DUPLICATE_NAME = "EDTL-E010";
    public static final String DEFAULT_ATTRIBUTES = "EDTL-W001";
    public static final String TIME_ROUNDING = "EDTL-W002";
    public static final String POSSIBLE_ZERO_DIVISOR = "EDTL-W003";
    public static final String TIME_RESOLUTION = "EDTL-W004";
    public static final String UNUSED_VARIABLE = "EDTL-W005";
    public static final String EMPTY_INITIALIZATION = "EDTL-W006";
    public static final String DEFAULT_INTERVAL = "EDTL-W007";
    public static final String MIXED_OPERATOR_STYLE = "EDTL-W008";
}
