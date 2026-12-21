package su.nsk.iae.edtl;

public class EdtlStandaloneSetup extends EdtlStandaloneSetupGenerated {
    public static void doSetup() {
        new EdtlStandaloneSetup().createInjectorAndDoEMFRegistration();
    }
}
