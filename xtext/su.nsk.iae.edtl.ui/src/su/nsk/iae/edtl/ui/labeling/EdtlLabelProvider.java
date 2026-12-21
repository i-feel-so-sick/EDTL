package su.nsk.iae.edtl.ui.labeling;

import com.google.inject.Inject;
import org.eclipse.emf.edit.ui.provider.AdapterFactoryLabelProvider;
import org.eclipse.xtext.ui.label.DefaultEObjectLabelProvider;

public class EdtlLabelProvider extends DefaultEObjectLabelProvider {
    @Inject
    public EdtlLabelProvider(AdapterFactoryLabelProvider delegate) {
        super(delegate);
    }
}
