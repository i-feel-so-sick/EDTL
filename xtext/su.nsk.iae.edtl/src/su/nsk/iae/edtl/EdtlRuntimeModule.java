package su.nsk.iae.edtl;

import org.eclipse.xtext.generator.IShouldGenerate;

public class EdtlRuntimeModule extends AbstractEdtlRuntimeModule {
    public Class<? extends IShouldGenerate> bindIShouldGenerate() {
        return IShouldGenerate.Always.class;
    }
}
