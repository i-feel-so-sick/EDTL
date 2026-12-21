package su.nsk.iae.edtl.generator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.generator.*;

import su.nsk.iae.edtl.edtl.*;

public final class LtlGenerator extends AbstractGenerator implements IEdtlGenerator {
    // Retained for compatibility with existing generator extensions.
    public static final String[] SECTION_NAMES = Arrays.stream(Attribute.values()).map(Attribute::name).toArray(String[]::new);
    public static final boolean[] DEFAULTS = defaultValues();

    private static boolean[] defaultValues() {
        Attribute[] attributes = Attribute.values();
        boolean[] defaults = new boolean[attributes.length];
        for (Attribute attribute : attributes) {
            defaults[attribute.ordinal()] = attribute.defaultValue();
        }
        return defaults;
    }

    public static Expression[] expressions(Requirement requirement) {
        return Arrays.stream(Attribute.values())
            .map(attribute -> expression(requirement, attribute))
            .toArray(Expression[]::new);
    }

    private static Expression expression(Requirement requirement, Attribute attribute) {
        return switch (attribute) {
            case TRIGGER -> requirement.getTrigExpr();
            case INVARIANT -> requirement.getInvExpr();
            case FINAL -> requirement.getFinalExpr();
            case DELAY -> requirement.getDelayExpr();
            case REACTION -> requirement.getReacExpr();
            case RELEASE -> requirement.getRelExpr();
        };
    }

    public static String interval(Model model) {
        return model.getGlobInterval() == null ? TimeIntervalParser.DEFAULT_INTERVAL : model.getGlobInterval().getGlobInterval().getInterval();
    }

    @Override
    public void setModel(Model model) {
    }
    private static final String[] HEADER = {
        " ", "req name", "trigger", "invariant", "final", "delay", "reaction", "release", "LTL formula", "Substituted LTL formula",
            "Propositional LTL", "Event constraints", "Atomic predicates", "source SHA-256", "status", "diagnostic"
    };

    @Override
    public void doGenerate(Resource resource, IFileSystemAccess2 fsa, IGeneratorContext context) {
        Model model = (Model) resource.getContents().get(0);
        SourceIdentity source = SourceIdentity.of(resource);
        fsa.generateFile(source.csv(), generateCsv(SemanticModel.fromExpanded(model, model), source.sha256()));
    }

    public String generateCsv(Model model) {
        return generateCsv(SemanticModel.fromExpanded(model, model), "");
    }

    public String generateCsv(SemanticModel model, String sha) {
        StringBuilder writer = new StringBuilder();
        writeRow(writer, HEADER);
        int number = 1;
        for (SemanticModel.RequirementIR req : model.requirements()) {
            List<String> row = new ArrayList<>();
            row.add(Integer.toString(number++));
            row.add(req.name());
            for (var section : req.sections()) {
                row.add(TermToStringConverter.convert(section.original(), model.interval(), TimeRepresentation.PASSED));
            }
            row.add(TermToStringConverter.convert(req.formula(), model.interval(), TimeRepresentation.PASSED));
            row.add(TermToStringConverter.convert(req.formula(), model.interval(), TimeRepresentation.INTERVAL));
            LtlEncoding.Result ltl = LtlEncoding.encode(req.formula(), model.interval(), model.variableTypes());
            row.add(ltl.formula());
            row.add(ltl.constraints());
            row.add(ltl.atoms());
            row.add(sha);
            row.add("VALID");
            row.add("");
            writeRow(writer, row.toArray(String[]::new));
        }
        if (model.requirements().isEmpty()) {
            writeStatus(writer, sha, "EMPTY", "No requirements");
        }
        return writer.toString();
    }

    public static String statusCsv(String sha, String status, String message) {
        StringBuilder writer = new StringBuilder();
        writeRow(writer, HEADER);
        writeStatus(writer, sha, status, message);
        return writer.toString();
    }

    private static void writeStatus(StringBuilder writer, String sha, String status, String message) {
        String[] row = new String[HEADER.length];
        Arrays.fill(row, "");
        row[13] = sha;
        row[14] = status;
        row[15] = message;
        writeRow(writer, row);
    }

    static void writeRow(StringBuilder out, String[] fields) {
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                out.append(',');
            }
            if (fields[i] != null) {
                out.append('"').append(fields[i].replace("\"", "\"\"")).append('"');
            }
        }
        out.append('\n');
    }

    public static Term buildFormula(Term[] attributes) {
        return LtlSimplifier.buildFormula(attributes);
    }
}
