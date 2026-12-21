package su.nsk.iae.edtl.tests;

import java.math.BigInteger;
import java.util.*;

import su.nsk.iae.edtl.generator.*;

public final class TermChecks {
    private static void require(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }

    private static IntTerm n(long value) {
        return new IntTerm(Long.toString(value));
    }

    private static Term op(Term a, String op, Term b) {
        return new ArithmeticTerm(a, op, b);
    }

    private static void invalid(Runnable r) {
        try {
            r.run();
        } catch (IllegalArgumentException ex) {
            return;
        }
        throw new AssertionError("Expected invalid arithmetic");
    }

    public static void run() {
        require(LtlSimplifier.simplify(op(n(2), "+", op(n(3), "*", n(4)))).equals(n(14)), "precedence tree evaluation");
        require(LtlSimplifier.simplify(op(op(n(10), "-", n(3)), "-", n(2))).equals(n(5)), "left associative subtraction");
        require(LtlSimplifier.simplify(op(n(-5), "/", n(3))).equals(n(-1)), "truncation toward zero");
        require(LtlSimplifier.simplify(op(n(-5), "MOD", n(3))).equals(n(-2)), "remainder sign");
        require(LtlSimplifier.simplify(new NegateTerm(n(-5))).equals(n(5)), "negation");
        invalid(() -> IntegerMath.apply("/", BigInteger.ONE, BigInteger.ZERO));
        invalid(() -> IntegerMath.apply("MOD", BigInteger.ONE, BigInteger.ZERO));
        invalid(() -> IntegerMath.checked(BigInteger.ONE.shiftLeft(4096)));
        require(Arrays.equals(Attribute.values(), new Attribute[] {
            Attribute.TRIGGER, Attribute.INVARIANT, Attribute.FINAL, Attribute.DELAY, Attribute.REACTION, Attribute.RELEASE
        }), "six-attribute order");
        List<Boolean> defaults = Arrays.stream(Attribute.values()).map(Attribute::defaultValue).toList();
        require(defaults.equals(List.of(true, true, false, false, true, false)), "attribute defaults");
        Term a = new VarTerm("A"), b = new VarTerm("B"), num = new VarTerm("N");
        require(LtlSimplifier.con(a, b).equals(LtlSimplifier.conjunction(a, b)), "con alias");
        require(LtlSimplifier.dis(a, b).equals(LtlSimplifier.disjunction(a, b)), "dis alias");
        require(LtlSimplifier.impl(a, b).equals(LtlSimplifier.implication(a, b)), "impl alias");
        require(LtlSimplifier.no(a).equals(LtlSimplifier.negation(a)), "no alias");
        require(LtlSimplifier.weak(a, b).equals(LtlSimplifier.weakUntil(a, b)), "weak alias");
        require(LtlSimplifier.future(a).equals(LtlSimplifier.eventually(a)), "future alias");
        Term nullable = new AndTerm(null, a);
        require(nullable.equals(nullable.copy()), "legacy nullable copy contract");
        require(new FTerm((Term) null).equals(new FTerm((Term) null).copy()), "legacy unary nullable copy contract");
        Term[] all = {
            a, n(1), new BoolTerm(true), new TimeTerm("1ms", Attribute.DELAY), new AndTerm(a, b), new OrTerm(a, b),
                new XorTerm(a, b), new ImplTerm(a, b), new UTerm(a, b), new WTerm(a, b), new GTerm(a), new FTerm(a),
                new NotTerm(a), new FeTerm(a), new ReTerm(a), new HighTerm(a), new LowTerm(a), new NestTerm(a), new ComparisonTerm(num,
                ">", n(1)), op(num, "+", n(1)), new NegateTerm(num)
        };
        for (Term t : all) {
            require(t.equals(t.copy()) && t.hashCode() == t.copy().hashCode(), "copy/hash: " + t.getClass());
        }
        require(TermToStringConverter.convert(new WTerm(a, b), null, TimeRepresentation.PASSED).equals("(A W B)"),
            "W renderer");
        Term events = new AndTerm(new FeTerm(a), new AndTerm(new ReTerm(a), new AndTerm(new HighTerm(b), new LowTerm(b))));
        var encoding = LtlEncoding.encode(new GTerm(new OrTerm(events, new ComparisonTerm(op(num, "+", n(1)), ">",
            n(3)))), "10ms", Map.of("A", "BOOL", "B", "BOOL", "N", "INT"));
        require(encoding.constraints().contains("G((X(") && encoding.constraints().contains("<->") && encoding.atoms().contains("N + 1"),
            "event or numeric abstraction");
        var disc = TimeIntervalParser.discretize(5_000_000L, 10_000_000L);
        require(disc.cycles() == 0 && disc.remainderNanos() == 5_000_000L, "zero-cycle discretization");
        require(TimeIntervalParser.discretize(5, 10, TimeIntervalParser.Rounding.CEIL).cycles() == 1, "ceiling discretization");
        invalid(() -> TimeIntervalParser.discretize(5, 10, TimeIntervalParser.Rounding.EXACT));
        require(TimeIntervalParser.discretize(20, 10, TimeIntervalParser.Rounding.EXACT).cycles() == 2, "exact discretization");
        invalid(() -> TimeIntervalParser.parseTimeIntervalToMillis("500us"));
        require(TimeIntervalParser.parseTimeIntervalToNanos("9223372036854775807ns") == Long.MAX_VALUE, "time maximum");
        invalid(() -> TimeIntervalParser.parseTimeIntervalToNanos("9223372036854775808ns"));
        System.out.println("PASS arithmetic, all 21 term copy/hash contracts, W output, symbolic events, time boundaries, attribute defaults and compatibility aliases");
    }

    public static void main(String[] args) {
        run();
    }
}
