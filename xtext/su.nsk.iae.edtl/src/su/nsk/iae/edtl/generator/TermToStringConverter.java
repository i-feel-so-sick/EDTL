package su.nsk.iae.edtl.generator;

public final class TermToStringConverter {
    private final Term term;
    private final long intervalNanos;
    private final TimeRepresentation mode;

    public TermToStringConverter(Term term, String globalTimeInterval, TimeRepresentation mode) {
        this.term = term;
        this.intervalNanos = TimeIntervalParser.positiveInterval(globalTimeInterval == null ? TimeIntervalParser.DEFAULT_INTERVAL : globalTimeInterval);
        this.mode = mode;
    }

    public static String convert(Term term, String interval, TimeRepresentation mode) {
        return new TermToStringConverter(term, interval, mode).convert();
    }

    public String convert() {
        return render(term);
    }

    private String binary(Term left, String operator, Term right) {
        return "(" + render(left) + " " + operator + " " + render(right) + ")";
    }

    private String unary(String operator, Term operand) {
        return operator + "(" + render(operand) + ")";
    }

    private String render(Term t) {
        if (t instanceof AndTerm x) {
            return binary(x.left, "∧", x.right);
        }
        if (t instanceof OrTerm x) {
            return binary(x.left, "∨", x.right);
        }
        if (t instanceof XorTerm x) {
            return binary(x.left, "⊕", x.right);
        }
        if (t instanceof ComparisonTerm x) {
            return binary(x.left, x.operator, x.right);
        }
        if (t instanceof ImplTerm x) {
            return binary(x.left, "→", x.right);
        }
        if (t instanceof WTerm x) {
            return binary(x.left, "W", x.right);
        }
        if (t instanceof ArithmeticTerm x) {
            return binary(x.left, x.operator, x.right);
        }
        if (t instanceof NegateTerm x) {
            return unary("-", x.term);
        }
        if (t instanceof UTerm x) {
            return binary(x.left, "U", x.right);
        }
        if (t instanceof GTerm x) {
            return unary("G", x.term);
        }
        if (t instanceof FTerm x) {
            return unary("F", x.term);
        }
        if (t instanceof NotTerm x) {
            return unary("¬", x.term);
        }
        if (t instanceof FeTerm x) {
            return unary("FE", x.term);
        }
        if (t instanceof ReTerm x) {
            return unary("RE", x.term);
        }
        if (t instanceof HighTerm x) {
            return unary("HIGH", x.term);
        }
        if (t instanceof LowTerm x) {
            return unary("LOW", x.term);
        }
        if (t instanceof NestTerm x) {
            return unary("", x.term);
        }
        if (t instanceof BoolTerm x) {
            return Boolean.toString(x.value);
        }
        if (t instanceof IntTerm x) {
            return x.value.toString();
        }
        if (t instanceof VarTerm x) {
            return x.name;
        }
        if (t instanceof TimeTerm x) {
            long nanos = TimeIntervalParser.parseTimeIntervalToNanos(x.interval);
            if (mode == TimeRepresentation.PASSED) {
                return "passed(" + x.interval + ")";
            }
            String symbol;
            switch (x.attribute) {
                case TRIGGER:
                    symbol = "Tprog";
                    break;
                case DELAY:
                case REACTION:
                    symbol = "Tfin";
                    break;
                default:
                    symbol = "Ttrig";
            }
            return "(" + symbol + " >= " + TimeIntervalParser.discretize(nanos, intervalNanos).cycles() + ")";
        }
        throw new IllegalArgumentException("Unsupported term: " + t);
    }
}
