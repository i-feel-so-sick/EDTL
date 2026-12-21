package su.nsk.iae.edtl.generator;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeIntervalParser {
    public static final String DEFAULT_INTERVAL = "10ms";
    private static final Pattern PART = Pattern.compile("([0-9]+)(ms|us|ns|d|h|m|s)");
    private static final List<String> ORDER = List.of("d", "h", "m", "s", "ms", "us", "ns");
    private static final Map<String, Long> NANOS = Map.of("d", 86_400_000_000_000L, "h", 3_600_000_000_000L, "m",
        60_000_000_000L, "s", 1_000_000_000L, "ms", 1_000_000L, "us", 1_000L, "ns", 1L);

    private TimeIntervalParser() {
    }

    public static long parseTimeIntervalToNanos(String text) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Empty time interval");
        }
        Matcher matcher = PART.matcher(text);
        int offset = 0, previous = -1;
        long total = 0;
        try {
            while (offset < text.length()) {
                matcher.region(offset, text.length());
                if (!matcher.lookingAt()) {
                    throw new IllegalArgumentException("Invalid time interval: " + text);
                }
                String unit = matcher.group(2);
                int order = ORDER.indexOf(unit);
                if (order <= previous) {
                    throw new IllegalArgumentException("Time units must be unique and in descending order: " + text);
                }
                previous = order;
                total = Math.addExact(total, Math.multiplyExact(Long.parseLong(matcher.group(1)), NANOS.get(unit)));
                offset = matcher.end();
                if (offset < text.length() && text.charAt(offset) == '_') {
                    if (++offset == text.length()) {
                        throw new IllegalArgumentException("Trailing separator in time interval: " + text);
                    }
                }
            }
        } catch (ArithmeticException | NumberFormatException ex) {
            throw new IllegalArgumentException("Time interval exceeds signed 64-bit nanoseconds: " + text, ex);
        }
        return total;
    }
    public static final String DEFAULT_RESOLUTION = "1ms";

    public enum Rounding {
        FLOOR, CEIL, EXACT
    }

    public record Discretization(long cycles, long remainderNanos) {
    }

    public static Rounding rounding() {
        try {
            return Rounding.valueOf(System.getProperty("edtl.time.rounding", "floor").toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("edtl.time.rounding must be floor, ceil or exact");
        }
    }

    public static Discretization discretize(long duration, long interval) {
        if (duration < 0 || interval <= 0) {
            throw new IllegalArgumentException("Invalid duration or INTERVAL");
        }
        return discretize(duration, interval, rounding());
    }

    public static Discretization discretize(long duration, long interval, Rounding mode) {
        if (duration < 0 || interval <= 0) {
            throw new IllegalArgumentException("Invalid duration or INTERVAL");
        }
        long cycles = duration / interval, remainder = duration % interval;
        if (remainder != 0) {
            if (mode == Rounding.EXACT) {
                throw new IllegalArgumentException("TAU must be an exact multiple of INTERVAL");
            }
            if (mode == Rounding.CEIL) {
                cycles = Math.addExact(cycles, 1);
            }
        }
        return new Discretization(cycles, remainder);
    }

    public static long resolution() {
        return positiveInterval(System.getProperty("edtl.time.resolution", DEFAULT_RESOLUTION));
    }

    public static long parseTimeIntervalToMillis(String text) {
        long n = parseTimeIntervalToNanos(text);
        if (n % 1_000_000L != 0) {
            throw new IllegalArgumentException("Interval is not an exact number of milliseconds: " + text);
        }
        return n / 1_000_000L;
    }

    public static long positiveInterval(String text) {
        long value = parseTimeIntervalToNanos(text);
        if (value == 0) {
            throw new IllegalArgumentException("INTERVAL must be greater than zero");
        }
        return value;
    }
}
