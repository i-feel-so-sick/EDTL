package su.nsk.iae.edtl.generator;

import java.math.BigInteger;

public final class IntegerMath {
    private IntegerMath() {
    }
    public static final int MAX_CONSTANT_BITS = 4096;

    public static BigInteger checked(BigInteger n) {
        if (n.bitLength() > MAX_CONSTANT_BITS) {
            throw new IllegalArgumentException("Integer constant exceeds computation limit (4096 bits)");
        }
        return n;
    }

    public static BigInteger parse(String s) {
        String value = s.replaceAll("\\s+", "");
        if (value.length() > 1300) {
            throw new IllegalArgumentException("Integer literal exceeds computation limit");
        }
        return checked(new BigInteger(value));
    }

    public static BigInteger apply(String op, BigInteger a, BigInteger b) {
        if ((op.equals("/") || op.equals("MOD")) && b.signum() == 0) {
            throw new IllegalArgumentException("Division or MOD by zero");
        }
        return checked(switch (op) {
            case "+" -> a.add(b);
            case "-" -> a.subtract(b);
            case "*" -> a.multiply(b);
            case "/" -> a.divide(b);
            case "MOD" -> a.remainder(b);
            default -> throw new IllegalArgumentException("Unknown arithmetic operator: " + op);
        });
    }
}
