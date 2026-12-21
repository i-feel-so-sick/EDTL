package su.nsk.iae.edtl.generator;

import java.util.*;

public final class LtlEncoding {
    public record Result(String formula, String constraints, String atoms) {
    }
    private final String interval;
    private final Map<String, String> types;
    private final Map<Term, String> atoms = new LinkedHashMap<>();
    private final List<String> mapping = new ArrayList<>(), constraints = new ArrayList<>();

    private LtlEncoding(String interval, Map<String, String> types) {
        this.interval = interval;
        this.types = types;
    }

    public static Result encode(Term t, String interval, Map<String, String> types) {
        LtlEncoding encoder = new LtlEncoding(interval, types);
        String formula = encoder.render(t);
        return new Result(formula, encoder.constraints.isEmpty() ? "true" : String.join(" & ", encoder.constraints),
            String.join("; ", encoder.mapping));
    }

    private static String bin(String l, String op, String r) {
        return "(" + l + " " + op + " " + r + ")";
    }

    private static String neg(String x) {
        return "!(" + x + ")";
    }

    private static String unary(String op, String x) {
        return op + "(" + x + ")";
    }

    private boolean integer(Term t) {
        return t instanceof IntTerm || t instanceof ArithmeticTerm || t instanceof NegateTerm || (t instanceof VarTerm v
            && "INT".equals(types.get(v.name)));
    }

    private String atom(Term t) {
        String existing = atoms.get(t);
        if (existing != null) {
            return existing;
        }
        String id = "p" + (atoms.size() + 1);
        atoms.put(t, id);
        mapping.add(id + " := " + TermToStringConverter.convert(t, interval, TimeRepresentation.INTERVAL));
        return id;
    }

    private String event(Term t, Term operand, String op) {
        String existing = atoms.get(t);
        if (existing != null) {
            return existing;
        }
        String p = render(operand), id = atom(t), next = unary("X", p);
        String relation = switch (op) {
            case "FE" -> bin(neg(p), "&", next);
            case "RE" -> bin(p, "&", neg(next));
            case "HIGH" -> bin(p, "&", next);
            case "LOW" -> bin(neg(p), "&", neg(next));
            default -> throw new IllegalArgumentException(op);
        };
        constraints.add(unary("G", bin(unary("X", id), "<->", relation)));
        constraints.add(switch (op) {
            case "FE", "RE" -> neg(id);
            case "HIGH" -> bin(id, "<->", p);
            case "LOW" -> bin(id, "<->", neg(p));
            default -> throw new IllegalArgumentException(op);
        });
        return id;
    }

    private String render(Term t) {
        if (t instanceof BoolTerm b) {
            return Boolean.toString(b.value);
        }
        if (t instanceof VarTerm || t instanceof TimeTerm) {
            return atom(t);
        }
        if (t instanceof NestTerm n) {
            return render(n.term);
        }
        if (t instanceof ComparisonTerm c) {
            if (integer(c.left) || integer(c.right)) {
                return atom(t);
            }
            String eq = bin(render(c.left), "<->", render(c.right));
            return "<>".equals(c.operator) ? neg(eq) : eq;
        }
        if (t instanceof AndTerm x) {
            return bin(render(x.left), "&", render(x.right));
        }
        if (t instanceof OrTerm x) {
            return bin(render(x.left), "|", render(x.right));
        }
        if (t instanceof XorTerm x) {
            return neg(bin(render(x.left), "<->", render(x.right)));
        }
        if (t instanceof ImplTerm x) {
            return bin(render(x.left), "->", render(x.right));
        }
        if (t instanceof UTerm x) {
            return bin(render(x.left), "U", render(x.right));
        }
        if (t instanceof WTerm x) {
            String l = render(x.left), r = render(x.right);
            return bin(bin(l, "U", r), "|", unary("G", l));
        }
        if (t instanceof NotTerm x) {
            return neg(render(x.term));
        }
        if (t instanceof GTerm x) {
            return unary("G", render(x.term));
        }
        if (t instanceof FTerm x) {
            return unary("F", render(x.term));
        }
        if (t instanceof FeTerm x) {
            return event(t, x.term, "FE");
        }
        if (t instanceof ReTerm x) {
            return event(t, x.term, "RE");
        }
        if (t instanceof HighTerm x) {
            return event(t, x.term, "HIGH");
        }
        if (t instanceof LowTerm x) {
            return event(t, x.term, "LOW");
        }
        throw new IllegalArgumentException("Not a Boolean LTL expression: " + t.getClass().getSimpleName());
    }
}
