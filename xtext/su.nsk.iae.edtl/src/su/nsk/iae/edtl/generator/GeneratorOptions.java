package su.nsk.iae.edtl.generator;

import java.util.*;

public record GeneratorOptions(Set<String> enabled, long timeoutMillis) {
    public GeneratorOptions {
        enabled = Set.copyOf(enabled);
        if (timeoutMillis < 100 || timeoutMillis > 300_000) {
            throw new IllegalArgumentException("edtl.generatorTimeoutMillis must be 100..300000");
        }
    }

    public static GeneratorOptions load() {
        String property = System.getProperty("edtl.generators", "");
        Set<String> names = new LinkedHashSet<>();
        for (String name : property.split(",")) {
            if (!name.isBlank()) {
                names.add(name.trim());
            }
        }
        return new GeneratorOptions(names, Long.parseLong(System.getProperty("edtl.generatorTimeoutMillis", "10000")));
    }

    public boolean permits(String name) {
        return enabled.contains("*") || enabled.contains(name);
    }
}
