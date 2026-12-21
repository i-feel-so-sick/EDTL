package su.nsk.iae.edtl.generator;

import java.util.*;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.xtext.generator.*;
import org.eclipse.xtext.util.CancelIndicator;

import su.nsk.iae.edtl.edtl.*;

public final class GeneratorIsolationChecks {
    private static void require(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }

    private static final class TestPlugin extends AbstractGenerator implements IEdtlGenerator {
        final int behavior;

        TestPlugin(int behavior) {
            this.behavior = behavior;
        }

        public void setModel(Model m) {
        }

        public void doGenerate(Resource r, IFileSystemAccess2 fsa, IGeneratorContext ctx) {
            fsa.generateFile("result.txt", "test");
            if (behavior == 1) {
                throw new IllegalStateException("test failure");
            }
            if (behavior == 2) {
                while (!ctx.getCancelIndicator().isCanceled()) {
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }

    public static void run() {
        StagedFileSystemAccess a = new StagedFileSystemAccess();
        for (String path : List.of("../x", "a/../../b", "/etc/passwd", "a\\b", "%2e%2e/x", "C:/x")) {
            try {
                a.generateFile(path, "bad");
                throw new AssertionError("accepted path " + path);
            } catch (IllegalArgumentException expected) {
            }
        }
        a.generateFile("output.txt", "hello");
        InMemoryFileSystemAccess destination = new InMemoryFileSystemAccess();
        require(destination.getTextFiles().isEmpty(), "premature publication");
        require(a.commit(destination, "plugins/test/").equals(List.of("plugins/test/output.txt")), "namespace commit");
        require(destination.readTextFile("plugins/test/output.txt").toString().equals("hello"), "wrong output");
        Model model = EdtlFactory.eINSTANCE.createModel();
        Resource resource = new ResourceImpl(URI.createURI("memory:/test.edtl"));
        resource.getContents().add(model);
        SemanticModel ir = new SemanticModel("10ms", Map.of(), List.of());
        GeneratorContext context = new GeneratorContext();
        context.setCancelIndicator(CancelIndicator.NullImpl);
        for (int mode = 0; mode < 3; mode++) {
            int behavior = mode;
            StagedFileSystemAccess stage = new StagedFileSystemAccess();
            boolean ok = EdtlGenerator.runPlugin("test" + mode, () -> new TestPlugin(behavior), model, resource, ir,
                stage, context, mode == 2 ? 100 : 1000);
            require(ok == (mode == 0), "plugin execution outcome " + mode);
            if (ok) {
                require(stage.isFile("result.txt"), "missing staged result");
            } else {
                require(!stage.isFile("result.txt"), "failed plugin retained output");
            }
        }
        System.out.println("PASS generator output namespace, traversal rejection, staging, exception and cooperative timeout");
    }

    public static void main(String[] args) {
        run();
    }
}
