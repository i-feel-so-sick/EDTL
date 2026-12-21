package su.nsk.iae.edtl.tests;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import com.google.inject.Injector;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.diagnostics.Severity;
import org.eclipse.xtext.generator.*;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.eclipse.xtext.util.CancelIndicator;
import org.eclipse.xtext.validation.*;

import su.nsk.iae.edtl.EdtlStandaloneSetup;
import su.nsk.iae.edtl.edtl.*;
import su.nsk.iae.edtl.generator.*;

public final class RegressionChecks {
    private static final Injector INJECTOR = new EdtlStandaloneSetup().createInjectorAndDoEMFRegistration();
    private static int passed;

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void check(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("PASS " + name);
    }

    private static Resource parse(String source) {
        return parse(source, "memory:/regression.edtl");
    }

    private static Resource parse(String source, String uri) {
        try {
            XtextResourceSet rs = INJECTOR.getInstance(XtextResourceSet.class);
            Resource r = rs.createResource(URI.createURI(uri));
            r.load(new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8)), null);
            return r;
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    private static List<Issue> issues(Resource r) {
        return INJECTOR.getInstance(IResourceValidator.class).validate(r, CheckMode.ALL, CancelIndicator.NullImpl);
    }

    private static Model valid(Resource r) {
        List<Issue> errors = issues(r).stream().filter(i -> i.getSeverity() == Severity.ERROR).collect(Collectors.toList());
        require(errors.isEmpty(), "Unexpected validation errors: " + errors);
        return (Model) r.getContents().get(0);
    }

    private static String csv(Resource r) {
        InMemoryFileSystemAccess fsa = new InMemoryFileSystemAccess();
        GeneratorContext ctx = new GeneratorContext();
        ctx.setCancelIndicator(CancelIndicator.NullImpl);
        INJECTOR.getInstance(EdtlGenerator.class).doGenerate(r, fsa, ctx);
        return fsa.getTextFiles().values().stream().findFirst().orElseThrow(() -> new AssertionError("No CSV generated")).toString();
    }

    private static void invalid(String source, String message) {
        Resource r = parse(source);
        require(issues(r).stream().anyMatch(i -> i.getSeverity() == Severity.ERROR && i.getMessage().contains(message)),
            "Expected error: " + message + "; actual " + issues(r));
    }

    private static void timeInvalid(String text, boolean global) {
        try {
            if (global) {
                TimeIntervalParser.positiveInterval(text);
            } else {
                TimeIntervalParser.parseTimeIntervalToNanos(text);
            }
        } catch (IllegalArgumentException ex) {
            return;
        }
        throw new AssertionError("Accepted invalid time: " + text);
    }
    private static final String VARS = "VAR_INPUT A : BOOL; B : BOOL; C : BOOL; N : INT; END_VAR\n";

    public static void backend() {
        passed = 0;
        check("time exact units and separators", () -> require(TimeIntervalParser.parseTimeIntervalToNanos("3d_2h_10ms_2us_3ns") == 266400010002003L,
            "wrong time"));
        check("time empty, zero, order and overflow", () -> {
            timeInvalid("", false);
            timeInvalid("0ms", true);
            timeInvalid("9223372036854775807d", false);
            timeInvalid("10ms_", false);
            timeInvalid("1ms1s", false);
        });
        check("floor and all time symbols", () -> {
            for (Attribute a : Attribute.values()) {
                String symbol = a == Attribute.TRIGGER ? "Tprog" : (a == Attribute.DELAY || a == Attribute.REACTION
                    ? "Tfin" : "Ttrig");
                require(TermToStringConverter.convert(new TimeTerm("26ms", a), null, TimeRepresentation.INTERVAL).equals("("
                    + symbol + " >= 2)"), "bad cycle rounding");
            }
        });
        check("XOR and comparison preserve operators and INT", () -> {
            Resource r = parse(VARS + "REQ R TRIGGER := A XOR B; INVARIANT := N < 5; FINAL := N == 5; END_REQ");
            valid(r);
            String s = csv(r);
            require(s.contains("⊕") && s.contains("N < 5") && (s.contains("N == 5") || s.contains("N = 5")), s);
        });
        check("no global INTERVAL; defaults and generation", () -> {
            Resource r = parse(VARS + "REQ R TRIGGER := A; FINAL := TRUE; DELAY := TAU(T#26ms); REACTION := B; END_REQ");
            valid(r);
            require(issues(r).stream().anyMatch(i -> i.getSeverity() == Severity.WARNING && i.getMessage().contains("default 10ms")),
                "missing default warning");
            require(issues(r).stream().anyMatch(i -> i.getMessage().contains("rounded down to 2")), "missing rounding warning");
            require(csv(r).contains("Tfin >= 2"), "missing default time conversion");
        });
        check("recursive ABBR, nested MACROS, literals, TAU, parentheses; no editor AST mutation", () -> {
            String source = "INTERVAL := T#10ms;\n" + VARS + "ABBR BASE A AND B END_ABBR\nABBR ALIAS BASE END_ABBR\n"
                + "MACROS INNER(X) X AND TRUE AND ALIAS END_MACROS\nMACROS OUTER(Y) INNER(Y) AND TAU(T#25ms) END_MACROS\n"
                + "REQ R TRIGGER := (ALIAS) AND OUTER(C); FINAL := TRUE; REACTION := A; END_REQ";
            Resource r = parse(source);
            Model m = valid(r);
            Expression original = m.getReqs().get(0).getTrigExpr();
            String s = csv(r);
            require(s.contains("C") && s.contains("A ∧ B") && s.contains("passed(25ms)") && !s.contains("ALIAS")
                && !s.contains("OUTER"), s);
            require(m.getReqs().get(0).getTrigExpr() == original, "editor AST mutated");
            require(s.equals(csv(r)), "generation is not repeatable");
        });
        check("macro arity too few, empty, excess and zero parameters", () -> {
            String declarations = VARS + "MACROS CHECK(X,Y) X AND Y END_MACROS\n";
            invalid(declarations + "REQ R TRIGGER := CHECK(A); END_REQ", "expects 2 arguments, got 1");
            invalid(declarations + "REQ R TRIGGER := CHECK(); END_REQ", "expects 2 arguments, got 0");
            invalid(declarations + "REQ R TRIGGER := CHECK(A,B,C); END_REQ", "expects 2 arguments, got 3");
            Resource r = parse(VARS + "MACROS ZERO() TRUE END_MACROS REQ R TRIGGER := ZERO(); END_REQ");
            valid(r);
            require(csv(r).contains("true"), "zero parameter macro");
        });
        check("cycle diagnostics ABBR and MACROS", () -> {
            invalid(VARS + "ABBR AA BB END_ABBR ABBR BB AA END_ABBR REQ R TRIGGER := AA; END_REQ", "Recursive ABBR/MACROS cycle");
            invalid(VARS + "MACROS AA(X) BB(X) END_MACROS MACROS BB(Y) AA(Y) END_MACROS REQ R TRIGGER := AA(A); END_REQ",
                "Recursive ABBR/MACROS cycle");
        });
        check("term hash and copy", () -> {
            Term a = new AndTerm(new VarTerm("A"), new VarTerm("B"));
            require(a.equals(a.copy()) && a.hashCode() == a.copy().hashCode(), "hash contract");
            require(a.hashCode() != new OrTerm(new VarTerm("A"), new VarTerm("B")).hashCode(), "constant hash");
        });
        check("corrected LTL rewrites", () -> {
            Term a = new VarTerm("A"), b = new VarTerm("B"), c = new VarTerm("C");
            Term first = LtlSimplifier.simplify(new OrTerm(new GTerm(new NotTerm(a)), new OrTerm(new FTerm(a), c)));
            require(first.equals(new BoolTerm(true)), "first LTL rule");
            Term second = new GTerm(new OrTerm(new GTerm(a), new UTerm(a, b)));
            require(LtlSimplifier.simplify(second).equals(new GTerm(new OrTerm(a, b))), "second LTL rule");
            Term left = new AndTerm(a, new NotTerm(b));
            Term third = new GTerm(new OrTerm(new GTerm(left), new UTerm(left, new AndTerm(b, new AndTerm(a, c)))));
            require(LtlSimplifier.simplify(third).equals(new GTerm(new AndTerm(a, new OrTerm(new NotTerm(b), c)))),
                "third LTL rule");
        });
        check("strict BOOL/INT typing and unresolved reference diagnostic", () -> {
            invalid(VARS + "REQ R TRIGGER := N; END_REQ", "expects BOOL");
            invalid(VARS + "REQ R TRIGGER := N AND A; END_REQ", "expects BOOL");
            invalid(VARS + "REQ R TRIGGER := A < 1; END_REQ", "expects INT");
            invalid(VARS + "REQ R TRIGGER := A == N; END_REQ", "same type");
            Resource unresolved = parse(VARS + "REQ R TRIGGER := UnknownVariable; END_REQ");
            long errors = issues(unresolved).stream().filter(i -> i.getSeverity() == Severity.ERROR).count();
            require(errors == 1, "Expected one unresolved-reference error, got " + issues(unresolved));
        });
        check("macro parameter types", () -> {
            invalid(VARS + "MACROS CHECK(X) X AND A END_MACROS REQ R TRIGGER := CHECK(N); END_REQ", "expects BOOL");
            valid(parse(VARS + "MACROS CHECK(X) X == X END_MACROS REQ R TRIGGER := CHECK(N) AND CHECK(A); END_REQ"));
        });
        check("unique output paths and invalidation", () -> {
            Resource a = parse(VARS + "REQ R TRIGGER := A; END_REQ"), b = parse(VARS + "REQ S TRIGGER := B; END_REQ",
                "memory:/nested/regression.edtl");
            InMemoryFileSystemAccess fsa = new InMemoryFileSystemAccess();
            GeneratorContext ctx = new GeneratorContext();
            ctx.setCancelIndicator(CancelIndicator.NullImpl);
            EdtlGenerator gen = INJECTOR.getInstance(EdtlGenerator.class);
            gen.doGenerate(a, fsa, ctx);
            gen.doGenerate(b, fsa, ctx);
            require(fsa.getTextFiles().size() == 2, "output collision");
            Resource invalid = parse(VARS + "REQ R TRIGGER := 5; END_REQ");
            gen.doGenerate(invalid, fsa, ctx);
            require(fsa.getTextFiles().get("DEFAULT_OUTPUT" + SourceIdentity.of(a).csv()).toString().contains("\"INVALID\""),
                "stale valid CSV");
            require(fsa.getTextFiles().get("DEFAULT_OUTPUT" + SourceIdentity.of(b).csv()).toString().contains("\"VALID\""),
                "other source overwritten");
        });
        System.out.println("Backend: " + passed + " groups passed");
    }

    public static void newGrammar() {
        passed = 0;
        check("interleaved declarations, empty VAR_INIT, arbitrary REQ order, = and new time syntax", () -> {
            Resource r = parse("VAR_INPUT A : BOOL; END_VAR\nREQ R REACTION := B; TRIGGER := N = 5; DELAY := TAU(T#1ms_500us); FINAL := A; END_REQ\nVAR_INPUT B : BOOL; N : INT; END_VAR\nVAR_INIT END_VAR\nINTERVAL := T#1ms;");
            Model m = valid(r);
            require(m.getDeclVarInput().size() == 2, "lost declaration");
            require(issues(r).stream().anyMatch(i -> i.getMessage().contains("VAR_INIT is empty")), "no warning");
            require(csv(r).contains("N = 5") && csv(r).contains("Tfin >= 1"), "wrong generated CSV");
        });
        check("legacy == still accepted", () -> valid(parse(VARS + "REQ R TRIGGER := N == 5; END_REQ")));
        check("duplicate interval rejected", () -> require(issues(parse("INTERVAL := T#10ms; REQ R TRIGGER := TRUE; END_REQ INTERVAL := T#5ms;")).stream().anyMatch(i -> i.getSeverity() == Severity.ERROR),
            "duplicate interval accepted"));
        check("zero interval rejected", () -> invalid("INTERVAL := T#0ms; REQ R TRIGGER := TRUE; END_REQ", "greater than zero"));
        check("empty time rejected by grammar", () -> require(!parse("INTERVAL := T#;").getErrors().isEmpty(), "empty time accepted"));
        check("arithmetic precedence and associativity", () -> {
            Resource r = parse(VARS + "REQ R TRIGGER := N + 2 * 3 >= 7 AND -5 MOD 3 = -2; INVARIANT := 10 - 3 - 2 = 5; FINAL := 8 / 2 / 2 = 2; END_REQ");
            valid(r);
            String result = csv(r);
            require(result.contains("(N + (2 * 3))") && result.contains("MOD") && result.contains("((10 - 3) - 2)"),
                result);
        });
        check("signed initialization and chained unary operators", () -> valid(parse(VARS + "VAR_INIT N := -5; END_VAR REQ R TRIGGER := NOT NOT A AND -(-N) = N; END_REQ")));
        check("arithmetic type and zero diagnostics", () -> {
            invalid(VARS + "REQ R TRIGGER := A + 1 = 2; END_REQ", "expects INT");
            invalid(VARS + "REQ R TRIGGER := N / (2 - 2) = 1; END_REQ", "Division or MOD by zero");
            invalid(VARS + "REQ R TRIGGER := N MOD 0 = 1; END_REQ", "Division or MOD by zero");
            invalid(VARS + "REQ R TRIGGER := N + 1; END_REQ", "expects BOOL");
            valid(parse(VARS + "REQ R TRIGGER := N / N = 1; END_REQ"));
        });
        check("expression macro arguments, nested calls and lexical scoping", () -> {
            Resource r = parse(VARS + "ABBR BASE A AND B END_ABBR MACROS CMP(X,Y) X >= Y END_MACROS MACROS BOTH(X) X AND BASE END_MACROS REQ R TRIGGER := BOTH(CMP(N + 2, 5) AND NOT C); FINAL := TRUE; END_REQ");
            valid(r);
            String result = csv(r);
            require(result.contains("N + 2") && result.contains("A ∧ B") && !result.contains("CMP(") && !result.contains("BOTH("),
                result);
            invalid(VARS + "MACROS CMP(X) X > 0 END_MACROS REQ R TRIGGER := CMP(A AND B); END_REQ", "expects INT");
            invalid(VARS + "MACROS DIV(X,Y) X / Y = 1 END_MACROS REQ R TRIGGER := DIV(N,1-1); END_REQ", "Division or MOD by zero");
        });
        check("weak until, time and event encoding", () -> {
            Resource r = parse(VARS + "INTERVAL := T#10ms; REQ R TRIGGER := FE A; INVARIANT := HIGH B; FINAL := RE C; DELAY := TAU(T#5ms); REACTION := LOW A; RELEASE := FALSE; END_REQ");
            valid(r);
            require(issues(r).stream().anyMatch(i -> i.getMessage().contains("nonzero delay becomes zero cycles")),
                "zero-cycle warning missing");
            String result = csv(r);
            require(result.contains("Event constraints") && result.contains("X(") && result.contains("Tfin >= 0"),
                result);
        });
        System.out.println("New grammar: " + passed + " groups passed");
    }

    public static void main(String[] args) {
        backend();
        if (args.length > 0 && args[0].equals("--new-grammar")) {
            newGrammar();
        }
    }
}
