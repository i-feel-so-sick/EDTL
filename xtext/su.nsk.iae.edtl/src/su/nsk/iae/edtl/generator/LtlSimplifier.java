package su.nsk.iae.edtl.generator;

import java.util.ArrayList;
import java.util.List;

public final class LtlSimplifier {
    private LtlSimplifier() {
    }

    private static boolean is(Term t, boolean b) {
        return t instanceof BoolTerm x && x.value == b;
    }

    private static BoolTerm bool(boolean b) {
        return new BoolTerm(b);
    }

    private static boolean opposite(Term a, Term b) {
        return (a instanceof NotTerm x && x.term.equals(b)) || (b instanceof NotTerm y && y.term.equals(a)) || (a instanceof GTerm g
            && b instanceof FTerm f && opposite(g.term, f.term)) || (b instanceof GTerm g && a instanceof FTerm f
            && opposite(g.term, f.term));
    }

    private static List<Term> parts(Term t, boolean and) {
        List<Term> out = new ArrayList<>();
        collect(t, and, out);
        return out;
    }

    private static void collect(Term t, boolean and, List<Term> out) {
        if (and && t instanceof AndTerm x) {
            collect(x.left, true, out);
            collect(x.right, true, out);
        } else if (!and && t instanceof OrTerm x) {
            collect(x.left, false, out);
            collect(x.right, false, out);
        } else {
            out.add(t);
        }
    }

    private static Term join(List<Term> ts, boolean and) {
        Term result = bool(and);
        for (Term t : ts) {
            result = and ? conjunction(result, t) : disjunction(result, t);
        }
        return result;
    }

    public static Term conjunction(Term l, Term r) {
        if (is(l, false) || is(r, false) || opposite(l, r)) {
            return bool(false);
        }
        if (is(l, true) || l.equals(r)) {
            return r;
        }
        if (is(r, true)) {
            return l;
        }
        if (l instanceof WTerm w && r instanceof FTerm f && w.right.equals(f.term)) {
            return until(w.left, w.right);
        }
        if (r instanceof WTerm w && l instanceof FTerm f && w.right.equals(f.term)) {
            return until(w.left, w.right);
        }
        if (parts(l, false).contains(r)) {
            return r;
        }
        if (parts(r, false).contains(l)) {
            return l;
        }
        List<Term> left = parts(l, true), right = parts(r, true);
        for (Term a : left) {
            for (Term b : right) {
                if (opposite(a, b)) {
                    return bool(false);
                }
            }
        }
        if (left.containsAll(right)) {
            return l;
        }
        if (right.containsAll(left)) {
            return r;
        }
        return new AndTerm(l, r);
    }

    private static boolean impliesAtStart(Term a, Term eventual) {
        if (eventual instanceof FTerm f) {
            return parts(f.term, false).contains(a);
        }
        if (eventual instanceof UTerm u) {
            return parts(u.right, false).contains(a);
        }
        if (eventual instanceof WTerm w) {
            return parts(w.right, false).contains(a);
        }
        return false;
    }

    private static Term weakPair(Term l, Term r) {
        if (l instanceof GTerm g && r instanceof UTerm u && g.term.equals(u.left)) {
            return weakUntil(u.left, u.right);
        }
        return null;
    }

    public static Term disjunction(Term l, Term r) {
        if (is(l, true) || is(r, true) || opposite(l, r)) {
            return bool(true);
        }
        if (is(l, false) || l.equals(r)) {
            return r;
        }
        if (is(r, false)) {
            return l;
        }
        Term weak = weakPair(l, r);
        if (weak == null) {
            weak = weakPair(r, l);
        }
        if (weak != null) {
            return weak;
        }
        if (impliesAtStart(l, r)) {
            return r;
        }
        if (impliesAtStart(r, l)) {
            return l;
        }
        List<Term> left = parts(l, false), right = parts(r, false);
        for (Term a : left) {
            for (Term b : right) {
                if (opposite(a, b)) {
                    return bool(true);
                }
            }
        }
        if (left.containsAll(right)) {
            return l;
        }
        if (right.containsAll(left)) {
            return r;
        }
        if (parts(l, true).contains(r)) {
            return r;
        }
        if (parts(r, true).contains(l)) {
            return l;
        }
        Term absorbed = absorb(l, r);
        if (absorbed != null) {
            return absorbed;
        }
        absorbed = absorb(r, l);
        if (absorbed != null) {
            return absorbed;
        }
        List<Term> lf = parts(l, true), rf = parts(r, true), common = new ArrayList<>(lf);
        common.retainAll(rf);
        if (!common.isEmpty()) {
            lf.removeAll(common);
            rf.removeAll(common);
            return conjunction(join(common, true), disjunction(join(lf, true), join(rf, true)));
        }
        return new OrTerm(l, r);
    }

    private static Term absorb(Term a, Term b) {
        if (!(b instanceof AndTerm)) {
            return null;
        }
        List<Term> factors = parts(b, true);
        boolean changed = false;
        for (int i = 0; i < factors.size(); i++) {
            List<Term> alternatives = parts(factors.get(i), false);
            if (alternatives.size() > 1 && alternatives.removeIf(a::equals)) {
                factors.set(i, join(alternatives, false));
                changed = true;
            }
        }
        if (changed) {
            return disjunction(a, join(factors, true));
        }
        if (a instanceof NotTerm n && factors.removeIf(n.term::equals)) {
            return disjunction(a, join(factors, true));
        }
        if (factors.removeIf(x -> opposite(a, x))) {
            return disjunction(a, join(factors, true));
        }
        return null;
    }

    public static Term until(Term l, Term r) {
        if (is(r, true) || is(r, false) || is(l, false) || l.equals(r)) {
            return r;
        }
        if (is(l, true) || opposite(l, r)) {
            return eventually(r);
        }
        if (parts(l, true).contains(r)) {
            return r;
        }
        if (parts(r, false).contains(l)) {
            return disjunction(l, until(l, join(parts(r, false).stream().filter(x -> !x.equals(l)).toList(), false)));
        }
        if (l instanceof NotTerm n && parts(r, false).contains(n.term)) {
            List<Term> rest = parts(r, false);
            rest.removeIf(n.term::equals);
            return disjunction(eventually(n.term), until(l, join(rest, false)));
        }
        for (Term factor : parts(l, true)) {
            if (parts(r, false).size() > 1 && parts(r, false).contains(factor)) {
                List<Term> rest = parts(r, false);
                rest.removeIf(factor::equals);
                return disjunction(factor, until(l, join(rest, false)));
            }
        }
        List<Term> lf = parts(l, true), rf = parts(r, true);
        if (lf.size() == 2 && rf.size() == 2) {
            for (Term a : lf) {
                if (rf.contains(a)) {
                    Term other = lf.get(0).equals(a) ? lf.get(1) : lf.get(0);
                    Term target = rf.get(0).equals(a) ? rf.get(1) : rf.get(0);
                    if (opposite(other, target)) {
                        return new UTerm(a, r);
                    }
                }
            }
        }
        return new UTerm(l, r);
    }

    public static Term weakUntil(Term l, Term r) {
        if (is(r, true) || is(l, true) || opposite(l, r)) {
            return bool(true);
        }
        if (is(r, false)) {
            return globally(l);
        }
        if (is(l, false) || l.equals(r)) {
            return r;
        }
        return new WTerm(l, r);
    }

    public static Term implication(Term l, Term r) {
        if (is(l, false) || is(r, true) || l.equals(r)) {
            return bool(true);
        }
        if (is(l, true)) {
            return r;
        }
        if (is(r, false)) {
            return negation(l);
        }
        return new ImplTerm(l, r);
    }

    public static Term negation(Term t) {
        if (t instanceof BoolTerm b) {
            return bool(!b.value);
        }
        if (t instanceof NotTerm n) {
            return n.term;
        }
        return new NotTerm(t);
    }

    public static Term eventually(Term t) {
        return t instanceof BoolTerm || t instanceof FTerm ? t : new FTerm(t);
    }

    public static Term globally(Term t) {
        if (t instanceof BoolTerm || t instanceof GTerm) {
            return t;
        }
        if (t instanceof WTerm w) {
            return globally(disjunction(w.left, w.right));
        }
        if (t instanceof OrTerm o) {
            Term w = weakPair(o.left, o.right);
            if (w == null) {
                w = weakPair(o.right, o.left);
            }
            if (w != null) {
                return globally(w);
            }
            Term special = globalGuarded(o.left, o.right);
            if (special == null) {
                special = globalGuarded(o.right, o.left);
            }
            if (special != null) {
                return globally(special);
            }
            Term eventual = globalEventual(o.left, o.right);
            if (eventual == null) {
                eventual = globalEventual(o.right, o.left);
            }
            if (eventual != null) {
                return globally(eventual);
            }
        }
        return new GTerm(t);
    }

    private static Term globalGuarded(Term l, Term r) {
        if (!(l instanceof GTerm g) || !(r instanceof UTerm u)) {
            return null;
        }
        List<Term> p = parts(g.term, true), q = parts(u.right, true);
        if (p.size() == 2 && q.size() == 2 && p.contains(u.left) && q.contains(u.left)) {
            Term a = u.left, b = p.get(0).equals(a) ? p.get(1) : p.get(0), c = q.get(0).equals(a) ? q.get(1) : q.get(0);
            if (opposite(b, c)) {
                return a;
            }
        }
        return null;
    }

    private static Term globalEventual(Term l, Term r) {
        List<Term> p = parts(l, true), q = parts(r, true);
        if (p.size() != 2 || q.size() != 2) {
            return null;
        }
        for (Term guard : p) {
            if (guard instanceof NotTerm n && q.contains(n.term)) {
                Term a = p.get(0).equals(guard) ? p.get(1) : p.get(0);
                Term other = q.get(0).equals(n.term) ? q.get(1) : q.get(0);
                if (other instanceof UTerm u && u.left.equals(a)) {
                    List<Term> target = parts(u.right, true);
                    if (target.size() > 1 && target.removeIf(a::equals)) {
                        return conjunction(a, disjunction(guard, eventually(join(target, true))));
                    }
                }
            }
        }
        return null;
    }

    private static Term comparison(Term l, String op, Term r) {
        if (l instanceof IntTerm a && r instanceof IntTerm b) {
            int c = a.value.compareTo(b.value);
            return bool(switch (op) {
                case "=", "==" -> c == 0;
                case "<>" -> c != 0;
                case "<" -> c < 0;
                case ">" -> c > 0;
                case "<=" -> c <= 0;
                case ">=" -> c >= 0;
                default -> throw new IllegalArgumentException(op);
            });
        }
        if (l instanceof BoolTerm a && r instanceof BoolTerm b && (op.equals("=") || op.equals("==") || op.equals("<>"))) {
            return bool(op.equals("<>") ? a.value != b.value : a.value == b.value);
        }
        return new ComparisonTerm(l, op, r);
    }

    public static Term simplify(Term t) {
        if (t instanceof NestTerm x) {
            return simplify(x.term);
        }
        if (t instanceof AndTerm x) {
            return conjunction(simplify(x.left), simplify(x.right));
        }
        if (t instanceof OrTerm x) {
            return disjunction(simplify(x.left), simplify(x.right));
        }
        if (t instanceof ImplTerm x) {
            return implication(simplify(x.left), simplify(x.right));
        }
        if (t instanceof XorTerm x) {
            Term l = simplify(x.left), r = simplify(x.right);
            if (l.equals(r)) {
                return bool(false);
            }
            if (opposite(l, r)) {
                return bool(true);
            }
            if (is(l, false)) {
                return r;
            }
            if (is(r, false)) {
                return l;
            }
            if (is(l, true)) {
                return negation(r);
            }
            if (is(r, true)) {
                return negation(l);
            }
            return new XorTerm(l, r);
        }
        if (t instanceof UTerm x) {
            return until(simplify(x.left), simplify(x.right));
        }
        if (t instanceof WTerm x) {
            return weakUntil(simplify(x.left), simplify(x.right));
        }
        if (t instanceof GTerm x) {
            return globally(simplify(x.term));
        }
        if (t instanceof FTerm x) {
            return eventually(simplify(x.term));
        }
        if (t instanceof NotTerm x) {
            return negation(simplify(x.term));
        }
        if (t instanceof ArithmeticTerm x) {
            Term l = simplify(x.left), r = simplify(x.right);
            if (l instanceof IntTerm a && r instanceof IntTerm b) {
                return new IntTerm(IntegerMath.apply(x.operator, a.value, b.value).toString());
            }
            return new ArithmeticTerm(l, x.operator, r);
        }
        if (t instanceof NegateTerm x) {
            Term n = simplify(x.term);
            return n instanceof IntTerm a ? new IntTerm(IntegerMath.checked(a.value.negate()).toString()) : new NegateTerm(n);
        }
        if (t instanceof ComparisonTerm x) {
            return comparison(simplify(x.left), x.operator, simplify(x.right));
        }
        if (t instanceof FeTerm x) {
            return new FeTerm(simplify(x.term));
        }
        if (t instanceof ReTerm x) {
            return new ReTerm(simplify(x.term));
        }
        if (t instanceof HighTerm x) {
            return new HighTerm(simplify(x.term));
        }
        if (t instanceof LowTerm x) {
            return new LowTerm(simplify(x.term));
        }
        return t;
    }

    // Compatibility aliases for extensions built against the earlier API.
    public static Term con(Term left, Term right) {
        return conjunction(left, right);
    }

    public static Term dis(Term left, Term right) {
        return disjunction(left, right);
    }

    public static Term impl(Term left, Term right) {
        return implication(left, right);
    }

    public static Term no(Term term) {
        return negation(term);
    }

    public static Term weak(Term left, Term right) {
        return weakUntil(left, right);
    }

    public static Term future(Term term) {
        return eventually(term);
    }

    public static Term buildFormula(Term[] attributes) {
        Term trigger = attributes[Attribute.TRIGGER.ordinal()];
        Term invariant = attributes[Attribute.INVARIANT.ordinal()];
        Term finalCondition = attributes[Attribute.FINAL.ordinal()];
        Term delay = attributes[Attribute.DELAY.ordinal()];
        Term reaction = attributes[Attribute.REACTION.ordinal()];
        Term release = attributes[Attribute.RELEASE.ordinal()];

        Term activation = conjunction(trigger, negation(release));
        Term requiredReaction = conjunction(invariant, reaction);
        Term reactionOrRelease = disjunction(release, requiredReaction);
        Term waitingForReaction = conjunction(invariant, negation(delay));
        Term reactionPhase = until(waitingForReaction, reactionOrRelease);
        Term finalAndReaction = conjunction(finalCondition, reactionPhase);
        Term completion = disjunction(release, finalAndReaction);
        Term waitingForFinal = conjunction(invariant, negation(finalCondition));
        Term activePhase = until(waitingForFinal, completion);

        return simplify(globally(implication(activation, activePhase)));
    }
}
