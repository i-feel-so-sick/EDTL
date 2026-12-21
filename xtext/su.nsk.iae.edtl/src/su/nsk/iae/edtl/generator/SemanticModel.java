package su.nsk.iae.edtl.generator;

import java.util.*;

import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import su.nsk.iae.edtl.edtl.*;

public record SemanticModel(String interval, Map<String, String> variableTypes, List<RequirementIR> requirements) {
    public SemanticModel {
        variableTypes = Map.copyOf(variableTypes);
        requirements = List.copyOf(requirements);
    }

    public record SourceSpan(int offset, int length, int line) {
    }

    public record Section(Attribute attribute, Term original, Term normalized, SourceSpan source, boolean defaulted) {
    }

    public record RequirementIR(String name, List<Section> sections, Term formula) {
        public RequirementIR {
            sections = List.copyOf(sections);
        }
    }

    public static SemanticModel fromExpanded(Model original, Model expanded) {
        String interval = LtlGenerator.interval(expanded);
        TimeIntervalParser.positiveInterval(interval);
        Map<String, String> types = new LinkedHashMap<>();
        expanded.getDeclVarInput().forEach(b -> b.getVarDecls().forEach(d -> types.put(d.getV().getName(), d.getType())));
        expanded.getDeclVarOutput().forEach(b -> b.getVarDecls().forEach(d -> types.put(d.getV().getName(), d.getType())));
        List<RequirementIR> reqs = new ArrayList<>();
        for (int j = 0; j < expanded.getReqs().size(); j++) {
            Requirement req = expanded.getReqs().get(j);
            Expression[] expressions = LtlGenerator.expressions(req), sources = LtlGenerator.expressions(original.getReqs().get(j));
            Term[] terms = new Term[Attribute.values().length];
            List<Section> sections = new ArrayList<>();
            for (Attribute attribute : Attribute.values()) {
                int i = attribute.ordinal();
                Term raw = ExprToTermConverter.convertOrDefault(expressions[i], attribute, new BoolTerm(attribute.defaultValue()));
                terms[i] = LtlSimplifier.simplify(raw);
                var node = sources[i] == null ? null : NodeModelUtils.getNode(sources[i]);
                sections.add(new Section(attribute, raw, terms[i], node == null ? null : new SourceSpan(node.getOffset(),
                    node.getLength(), node.getStartLine()), expressions[i] == null));
            }
            reqs.add(new RequirementIR(req.getName(), sections, LtlGenerator.buildFormula(terms)));
        }
        return new SemanticModel(interval, types, reqs);
    }
}
