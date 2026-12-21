package su.nsk.iae.edtl.generator;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;
import java.util.logging.Logger;

import com.google.inject.Inject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.diagnostics.Severity;
import org.eclipse.xtext.generator.*;
import org.eclipse.xtext.validation.*;

import su.nsk.iae.edtl.edtl.*;
import su.nsk.iae.edtl.validation.EdtlIssueCodes;

public class EdtlGenerator extends AbstractGenerator implements IEdtlGenerator {
    private static final Logger LOG = Logger.getLogger(EdtlGenerator.class.getName());
    public static final String EXTENSION_ID = "su.nsk.iae.edtl.edtl_extension";
    private static final Set<String> QUARANTINE = ConcurrentHashMap.newKeySet();
    @Inject
    private IResourceValidator validator;

    @Override
    public void setModel(Model model) {
        for (Requirement r : model.getReqs()) {
            r.setTrigExpr(MacroExpander.expand(r.getTrigExpr()));
            r.setInvExpr(MacroExpander.expand(r.getInvExpr()));
            r.setFinalExpr(MacroExpander.expand(r.getFinalExpr()));
            r.setDelayExpr(MacroExpander.expand(r.getDelayExpr()));
            r.setReacExpr(MacroExpander.expand(r.getReacExpr()));
            r.setRelExpr(MacroExpander.expand(r.getRelExpr()));
        }
    }

    private static void clearPluginOutputs(SourceIdentity source, IFileSystemAccess2 fsa) {
        if (!fsa.isFile(source.manifest())) {
            return;
        }
        String prefix = source.pluginPrefix();
        String manifest = fsa.readTextFile(source.manifest()).toString();
        for (String name : manifest.split("\\R")) {
            if (name.startsWith(prefix)) {
                String suffix = name.substring(prefix.length());
                try {
                    StagedFileSystemAccess.safePath(suffix, 1024);
                    fsa.deleteFile(name);
                } catch (RuntimeException ex) {
                    LOG.warning(EdtlIssueCodes.EXTENSION_FAILURE + ": cannot remove previous plugin output: " + ex);
                }
            }
        }
        fsa.deleteFile(source.manifest());
    }

    @Override
    public void doGenerate(Resource resource, IFileSystemAccess2 fsa, IGeneratorContext context) {
        if (context.getCancelIndicator().isCanceled()) {
            return;
        }
        SourceIdentity source = SourceIdentity.of(resource);
        try {
            clearPluginOutputs(source, fsa);
        } catch (RuntimeException ex) {
            LOG.warning(EdtlIssueCodes.EXTENSION_FAILURE + ": cannot read old plugin manifest: " + ex);
        }
        if (resource.getContents().isEmpty() || !(resource.getContents().get(0) instanceof Model original) || !resource.getErrors().isEmpty()) {
            fsa.generateFile(source.csv(), LtlGenerator.statusCsv(source.sha256(), "INVALID", "Syntax or linking error"));
            return;
        }
        if (validator != null) {
            List<Issue> errors = validator.validate(resource, CheckMode.ALL, context.getCancelIndicator()).stream().filter(i -> i.getSeverity() == Severity.ERROR).toList();
            if (context.getCancelIndicator().isCanceled()) {
                return;
            }
            if (!errors.isEmpty()) {
                fsa.generateFile(source.csv(), LtlGenerator.statusCsv(source.sha256(), "INVALID", errors.get(0).getMessage()));
                return;
            }
        }
        Model expanded;
        SemanticModel semantic;
        try {
            expanded = EcoreUtil.copy(original);
            setModel(expanded);
            semantic = SemanticModel.fromExpanded(original, expanded);
            String csv = new LtlGenerator().generateCsv(semantic, source.sha256());
            if (context.getCancelIndicator().isCanceled()) {
                return;
            }
            fsa.generateFile(source.csv(), csv);
        } catch (RuntimeException ex) {
            if (context.getCancelIndicator().isCanceled()) {
                return;
            }
            fsa.generateFile(source.csv(), LtlGenerator.statusCsv(source.sha256(), "GENERATION_ERROR", String.valueOf(ex.getMessage())));
            LOG.warning(EdtlIssueCodes.GENERATION_FAILURE + ": " + ex);
            return;
        }
        GeneratorOptions options;
        try {
            options = GeneratorOptions.load();
        } catch (IllegalArgumentException ex) {
            LOG.warning(EdtlIssueCodes.EXTENSION_FAILURE + ": " + ex);
            return;
        }
        if (options.enabled().isEmpty()) {
            return;
        }
        List<String> generated = new ArrayList<>();
        for (var plugin : discoverPlugins(options).entrySet()) {
            if (context.getCancelIndicator().isCanceled()) {
                break;
            }
            String name = plugin.getKey();
            if (QUARANTINE.contains(name)) {
                continue;
            }
            Model privateModel = EcoreUtil.copy(expanded);
            Resource isolated = new ResourceImpl(resource.getURI());
            isolated.getContents().add(privateModel);
            StagedFileSystemAccess stage = new StagedFileSystemAccess();
            if (runPlugin(name, plugin.getValue(), privateModel, isolated, semantic, stage, context, options.timeoutMillis())) {
                try {
                    generated.addAll(stage.commit(fsa, source.pluginPrefix() + name + "/"));
                    fsa.generateFile(source.manifest(), String.join("\n", generated) + "\n");
                } catch (RuntimeException failure) {
                    LOG.warning(EdtlIssueCodes.EXTENSION_FAILURE + ": " + name + ": " + failure);
                }
            }
        }
    }

    static boolean runPlugin(String name, Supplier<IEdtlGenerator> supplier, Model model, Resource resource, SemanticModel semantic,
        StagedFileSystemAccess stage, IGeneratorContext context, long timeout) {
        var executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "edtl-generator-" + name);
            t.setDaemon(true);
            return t;
        });
        GeneratorContext pluginContext = new GeneratorContext();
        pluginContext.setCancelIndicator(() -> Thread.currentThread().isInterrupted() || context.getCancelIndicator().isCanceled());
        Future<?> task = executor.submit(() -> {
            IEdtlGenerator plugin = supplier.get();
            plugin.setModel(model);
            if (plugin instanceof ISemanticGenerator typed) {
                typed.setSemanticModel(semantic);
            }
            try {
                plugin.beforeGenerate(resource, stage, pluginContext);
                plugin.doGenerate(resource, stage, pluginContext);
            } finally {
                plugin.afterGenerate(resource, stage, pluginContext);
            }
        });
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeout);
        try {
            while (!context.getCancelIndicator().isCanceled()) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    QUARANTINE.add(name);
                    LOG.warning(EdtlIssueCodes.EXTENSION_FAILURE + ": generator timeout: " + name);
                    break;
                }
                try {
                    task.get(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(100)), TimeUnit.NANOSECONDS);
                    if (!context.getCancelIndicator().isCanceled()) {
                        return true;
                    }
                    break;
                } catch (TimeoutException ex) {
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException ex) {
            LOG.warning(EdtlIssueCodes.EXTENSION_FAILURE + ": generator failed: " + name + ": " + ex.getCause());
        } finally {
            if (!task.isDone()) {
                task.cancel(true);
            }
            executor.shutdownNow();
        }
        stage.discard();
        return false;
    }

    private Map<String, Supplier<IEdtlGenerator>> discoverPlugins(GeneratorOptions options) {
        Map<String, Supplier<IEdtlGenerator>> plugins = new LinkedHashMap<>();
        try {
            ServiceLoader.load(IEdtlGenerator.class, EdtlGenerator.class.getClassLoader()).stream().forEach(provider -> {
                Class<? extends IEdtlGenerator> type = provider.type();
                String name = type.getName();
                if (!EdtlGenerator.class.isAssignableFrom(type) && type != LtlGenerator.class && options.permits(name)) {
                    plugins.putIfAbsent(name, provider::get);
                }
            });
        } catch (ServiceConfigurationError | LinkageError | RuntimeException ex) {
            LOG.warning("Generator discovery failed: " + ex);
        }
        try {
            Class<?> platform = Class.forName("org.eclipse.core.runtime.Platform");
            Object registry = platform.getMethod("getExtensionRegistry").invoke(null);
            if (registry != null) {
                Class<?> registryType = Class.forName("org.eclipse.core.runtime.IExtensionRegistry"), elementType = Class.forName("org.eclipse.core.runtime.IConfigurationElement");
                Method create = elementType.getMethod("createExecutableExtension", String.class), attribute = elementType.getMethod("getAttribute",
                    String.class);
                Object[] elements = (Object[]) registryType.getMethod("getConfigurationElementsFor", String.class).invoke(registry,
                    EXTENSION_ID);
                for (Object el : elements) {
                    String name = (String) attribute.invoke(el, "class");
                    if (name != null && name.matches("[A-Za-z_$][A-Za-z0-9_$.]*") && options.permits(name) && !name.equals(EdtlGenerator.class.getName())
                        && !name.equals(LtlGenerator.class.getName())) {
                        plugins.putIfAbsent(name, () -> {
                            try {
                                return (IEdtlGenerator) create.invoke(el, "class");
                            } catch (ReflectiveOperationException ex) {
                                throw new IllegalStateException(ex);
                            }
                        });
                    }
                }
            }
        } catch (ClassNotFoundException ignored) {
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LOG.warning("Extension registry unavailable: " + ex);
        }
        return plugins;
    }
}
