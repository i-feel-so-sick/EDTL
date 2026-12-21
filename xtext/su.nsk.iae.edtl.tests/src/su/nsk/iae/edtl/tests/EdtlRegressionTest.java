package su.nsk.iae.edtl.tests;

import org.junit.jupiter.api.Test;

public class EdtlRegressionTest {
    @Test
    public void backendRegression() {
        RegressionChecks.backend();
    }

    @Test
    public void ltlEquivalence() {
        LtlEquivalenceChecks.run();
    }

    @Test
    public void termContracts() {
        TermChecks.run();
    }

    @Test
    public void generatorIsolation() {
        su.nsk.iae.edtl.generator.GeneratorIsolationChecks.run();
    }

    @Test
    public void grammarRegression() {
        RegressionChecks.newGrammar();
    }
}
