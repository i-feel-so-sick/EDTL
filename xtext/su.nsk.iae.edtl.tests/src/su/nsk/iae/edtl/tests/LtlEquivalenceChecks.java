package su.nsk.iae.edtl.tests;

import java.util.*;

import su.nsk.iae.edtl.generator.*;

public final class LtlEquivalenceChecks {
    private static final Term A = new VarTerm("A"), B = new VarTerm("B"), C = new VarTerm("C"), T = new BoolTerm(true),
        F = new BoolTerm(false);

    private record Trace(int[] state, int loop) {
        int next(int i) {
            return i + 1 == state.length ? loop : i + 1;
        }
    }

    private record Rule(String name, Term left, Term right) {
    }

    private static Term and(Term a, Term b) {
        return new AndTerm(a, b);
    }

    private static Term or(Term a, Term b) {
        return new OrTerm(a, b);
    }

    private static Term not(Term a) {
        return new NotTerm(a);
    }

    private static Term u(Term a, Term b) {
        return new UTerm(a, b);
    }

    private static Term w(Term a, Term b) {
        return new WTerm(a, b);
    }

    private static Term g(Term a) {
        return new GTerm(a);
    }

    private static Term f(Term a) {
        return new FTerm(a);
    }

    private static boolean evaluate(Term t, Trace trace, int i, Map<Term, boolean[]> cache) {
        boolean[] result = cache.get(t);
        if (result != null) {
            return result[i];
        }
        int n = trace.state.length;
        result = new boolean[n];
        for (int p = 0; p < n; p++) {
            result[p] = eval(t, trace, p, cache);
        }
        cache.put(t, result);
        return result[i];
    }

    private static boolean eval(Term t, Trace trace, int i, Map<Term, boolean[]> cache) {
        if (t instanceof BoolTerm b) {
            return b.value;
        }
        if (t instanceof VarTerm v) {
            return (trace.state[i] & (1 << (v.name.charAt(0) - 'A'))) != 0;
        }
        if (t instanceof NotTerm x) {
            return !evaluate(x.term, trace, i, cache);
        }
        if (t instanceof AndTerm x) {
            return evaluate(x.left, trace, i, cache) && evaluate(x.right, trace, i, cache);
        }
        if (t instanceof OrTerm x) {
            return evaluate(x.left, trace, i, cache) || evaluate(x.right, trace, i, cache);
        }
        if (t instanceof XorTerm x) {
            return evaluate(x.left, trace, i, cache) != evaluate(x.right, trace, i, cache);
        }
        if (t instanceof ImplTerm x) {
            return !evaluate(x.left, trace, i, cache) || evaluate(x.right, trace, i, cache);
        }
        if (t instanceof GTerm x) {
            return temporal(x.term, null, trace, i, cache, true);
        }
        if (t instanceof FTerm x) {
            return temporal(T, x.term, trace, i, cache, false);
        }
        if (t instanceof UTerm x) {
            return temporal(x.left, x.right, trace, i, cache, false);
        }
        if (t instanceof WTerm x) {
            return temporal(x.left, x.right, trace, i, cache, true);
        }
        throw new AssertionError(t.getClass());
    }

    private static boolean temporal(Term left, Term right, Trace trace, int i, Map<Term, boolean[]> cache, boolean weak) {
        boolean[] seen = new boolean[trace.state.length];
        for (int p = i; !seen[p]; p = trace.next(p)) {
            seen[p] = true;
            if (right != null && evaluate(right, trace, p, cache)) {
                return true;
            }
            if (!evaluate(left, trace, p, cache)) {
                return false;
            }
        }
        return weak;
    }

    private static void equivalent(Rule rule, Trace trace) {
        Map<Term, boolean[]> cache = new HashMap<>();
        for (int i = 0; i < trace.state.length; i++) {
            if (evaluate(rule.left, trace, i, cache) != evaluate(rule.right, trace, i, cache)) {
                throw new AssertionError(rule.name + " counterexample " + Arrays.toString(trace.state) + " loop="
                    + trace.loop + " position=" + i);
            }
        }
    }

    private static Term randomTerm(Random random, int depth) {
        if (depth == 0) {
            return List.of(A, B, C, T, F).get(random.nextInt(5));
        }
        Term a = randomTerm(random, depth - 1), b = randomTerm(random, depth - 1);
        return switch (random.nextInt(11)) {
            case 0 -> and(a, b);
            case 1 -> or(a, b);
            case 2 -> not(a);
            case 3 -> u(a, b);
            case 4 -> w(a, b);
            case 5 -> g(a);
            case 6 -> f(a);
            case 7 -> new XorTerm(a, b);
            case 8 -> new ImplTerm(a, b);
            case 9 -> or(g(a), u(a, b));
            default -> g(w(a, b));
        };
    }

    public static void run() {
        Term p = and(A, not(B)), q = and(B, and(A, C));
        List<Rule> rules = new ArrayList<>(List.of(new Rule("corrected rule 1", or(g(not(A)), or(f(A), C)), T), new Rule("corrected rule 2",
            g(or(g(A), u(A, B))), g(or(A, B))), new Rule("corrected rule 3", g(or(g(p), u(p, q))), g(and(A, or(not(B),
            C)))), new Rule("W definition", w(A, B), or(u(A, B), g(A))), new Rule("W with eventuality", and(w(A, B),
            f(B)), u(A, B)), new Rule("W with false", w(A, F), g(A)), new Rule("W with true", w(A, T), T), new Rule("true W A",
            w(T, A), T), new Rule("false W A", w(F, A), A), new Rule("W idempotence", w(A, A), A), new Rule("W complement",
            w(A, not(A)), T), new Rule("G W", g(w(A, B)), g(or(A, B))), new Rule("OR absorption", or(A, and(B, or(A,
            C))), or(A, and(B, C))), new Rule("OR F", or(A, f(or(A, B))), f(or(A, B))), new Rule("OR U", or(A, u(B,
            A)), u(B, A)), new Rule("OR G/F", or(g(not(A)), f(A)), T), new Rule("OR F atom", or(A, f(A)), f(A)), new Rule("OR nested",
            or(A, or(A, B)), or(A, B)), new Rule("OR U target", or(A, u(B, or(A, C))), u(B, or(A, C))), new Rule("U idempotence",
            u(A, A), A), new Rule("U complement", u(not(A), A), f(A)), new Rule("U complementary target", u(not(A),
            or(B, A)), or(f(A), u(not(A), B))), new Rule("U conjunction target", u(and(A, B), or(C, A)), or(A, u(and(A,
            B), C))), new Rule("U absorption", u(and(A, B), A), A), new Rule("U disjunction target", u(A, or(B, A)),
            or(A, u(A, B))), new Rule("U guard", u(p, and(B, A)), u(A, and(B, A))), new Rule("G idempotence", g(g(A)),
            g(A)), new Rule("G guarded original", g(or(g(p), u(A, and(B, A)))), g(A)), new Rule("G nested U", g(or(g(p),
            u(p, and(B, u(A, and(A, C)))))), g(and(A, or(not(B), f(C)))))));
        List<Rule> all = new ArrayList<>(rules);
        for (Rule r : rules) {
            all.add(new Rule("simplifier: " + r.name, r.left, LtlSimplifier.simplify(r.left)));
        }
        Random random = new Random(2401);
        for (int i = 0; i < 200; i++) {
            Term x = randomTerm(random, 4);
            all.add(new Rule("random simplifier " + i, x, LtlSimplifier.simplify(x)));
        }
        int traces = 0;
        for (int n = 1; n <= 3; n++) {
            for (int bits = 0; bits < (1 << (3 * n)); bits++) {
                for (int loop = 0; loop < n; loop++) {
                    int[] states = new int[n];
                    for (int i = 0; i < n; i++) {
                        states[i] = (bits >> (3 * i)) & 7;
                    }
                    Trace trace = new Trace(states, loop);
                    for (Rule rule : all) {
                        equivalent(rule, trace);
                    }
                    traces++;
                }
            }
        }
        Term[] attributes = {
            A, B, C, new VarTerm("D"), new VarTerm("E"), new VarTerm("F")
        };
        Term trigger = attributes[0], invariant = attributes[1], fin = attributes[2], delay = attributes[3], reaction = attributes[4],
            release = attributes[5];
        Term raw = g(new ImplTerm(and(trigger, not(release)), u(and(invariant, not(fin)), or(release, and(fin, u(and(invariant,
            not(delay)), or(release, and(invariant, reaction))))))));
        Rule requirement = new Rule("unchanged six-section LTL", raw, LtlSimplifier.buildFormula(attributes));
        int requirementTraces = 0;
        for (int n = 1; n <= 2; n++) {
            for (int bits = 0; bits < (1 << (6 * n)); bits++) {
                for (int loop = 0; loop < n; loop++) {
                    int[] states = new int[n];
                    for (int i = 0; i < n; i++) {
                        states[i] = (bits >> (6 * i)) & 63;
                    }
                    equivalent(requirement, new Trace(states, loop));
                    requirementTraces++;
                }
            }
        }
        System.out.println("Six-section formula: " + requirementTraces + " lassos");
        System.out.println("LTL: " + all.size() + " pairs, " + traces + " lassos, " + ((long) all.size() * traces)
            + " pair/trace checks");
    }

    public static void main(String[] args) {
        run();
    }
}
