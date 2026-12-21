package su.nsk.iae.edtl.tests;

import com.google.inject.Inject;
import org.eclipse.xtext.testing.InjectWith;
import org.eclipse.xtext.testing.extensions.InjectionExtension;
import org.eclipse.xtext.testing.util.ParseHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import su.nsk.iae.edtl.edtl.Model;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(InjectionExtension.class)
@InjectWith(EdtlInjectorProvider.class)
public class EdtlParsingTest {
    @Inject
    ParseHelper<Model> parser;

    @Test
    void loadModel() throws Exception {
        var model = parser.parse("VAR_INPUT A : BOOL; END_VAR REQ R TRIGGER := A; END_REQ");
        assertNotNull(model);
        assertTrue(model.eResource().getErrors().isEmpty(), () -> model.eResource().getErrors().toString());
    }
}
