package net.villagerzock;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.launch.platform.container.IContainerHandle;
import org.spongepowered.asm.logging.ILogger;
import org.spongepowered.asm.logging.LoggerAdapterJava;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.service.*;
import org.spongepowered.asm.util.ReEntranceLock;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collection;
import java.util.List;

public class MixinServiceImpl implements IMixinService {
    private static MixinClassLoader mixinClassLoader;
    private final ReEntranceLock reEntranceLock = new ReEntranceLock(1);

    public static void init(MixinClassLoader mixinClassLoader) {
        MixinServiceImpl.mixinClassLoader = mixinClassLoader;
    }

    public MixinServiceImpl() {

    }

    @Override
    public String getName() {
        return "MixinServiceImpl";
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public void prepare() { }

    @Override
    public MixinEnvironment.Phase getInitialPhase() {
        return MixinEnvironment.Phase.PREINIT;
    }

    @Override
    public void offer(IMixinInternal iMixinInternal) { }

    @Override
    public void init() { }

    @Override
    public void beginPhase() { }

    @Override
    public void checkEnv(Object o) { }

    @Override
    public ReEntranceLock getReEntranceLock() {
        return reEntranceLock;
    }

    @Override
    public IClassProvider getClassProvider() {
        return new IClassProvider() {
            @Override
            public URL[] getClassPath() {
                return mixinClassLoader.getURLs();
            }

            @Override
            public Class<?> findClass(String name) throws ClassNotFoundException {
                return Class.forName(name, false, mixinClassLoader);
            }

            @Override
            public Class<?> findClass(String name, boolean initialize) throws ClassNotFoundException {
                return Class.forName(name, initialize, mixinClassLoader);
            }

            @Override
            public Class<?> findAgentClass(String name, boolean initialize) throws ClassNotFoundException {
                return Class.forName(name, initialize, mixinClassLoader);
            }
        };
    }

    @Override
    public IClassBytecodeProvider getBytecodeProvider() {
        return new IClassBytecodeProvider() {

            private ClassNode readNode(String name) throws IOException, ClassNotFoundException {
                String path = name.replace('.', '/').concat(".class");
                InputStream in = mixinClassLoader.getResourceAsStream(path);
                if (in == null) {
                    throw new ClassNotFoundException(name);
                }
                try (in) {
                    ClassReader cr = new ClassReader(in);
                    ClassNode node = new ClassNode();
                    cr.accept(node, 0);
                    return node;
                }
            }

            @Override
            public ClassNode getClassNode(String name) throws ClassNotFoundException, IOException {
                return readNode(name);
            }

            @Override
            public ClassNode getClassNode(String name, boolean runTransformers) throws ClassNotFoundException, IOException {
                return readNode(name);
            }

            @Override
            public ClassNode getClassNode(String name, boolean runTransformers, int flags) throws ClassNotFoundException, IOException {
                return readNode(name);
            }
        };
    }

    @Override
    public ITransformerProvider getTransformerProvider() {
        return new ITransformerProvider() {
            @Override
            public Collection<ITransformer> getTransformers() {
                return List.of();
            }

            @Override
            public Collection<ITransformer> getDelegatedTransformers() {
                return List.of();
            }

            @Override
            public void addTransformerExclusion(String s) { }
        };
    }

    @Override
    public IClassTracker getClassTracker() {
        return new IClassTracker() {
            @Override
            public void registerInvalidClass(String s) { }

            @Override
            public boolean isClassLoaded(String s) {
                return false;
            }

            @Override
            public String getClassRestrictions(String s) {
                return "";
            }
        };
    }

    @Override
    public IMixinAuditTrail getAuditTrail() {
        return new IMixinAuditTrail() {
            @Override
            public void onApply(String s, String s1) { }

            @Override
            public void onPostProcess(String s) { }

            @Override
            public void onGenerate(String s, String s1) { }
        };
    }

    @Override
    public Collection<String> getPlatformAgents() {
        return List.of();
    }

    @Override
    public IContainerHandle getPrimaryContainer() {
        return new IContainerHandle() {
            @Override
            public String getAttribute(String s) {
                return "";
            }

            @Override
            public Collection<IContainerHandle> getNestedContainers() {
                return List.of();
            }

            @Override
            public String getId() {
                return "main";
            }

            @Override
            public String getDescription() {
                return "Main Game Container";
            }
        };
    }

    @Override
    public Collection<IContainerHandle> getMixinContainers() {
        return List.of();
    }

    @Override
    public InputStream getResourceAsStream(String s) {
        return mixinClassLoader.getResourceAsStream(s);
    }

    @Override
    public String getSideName() {
        return "CLIENT";
    }

    @Override
    public MixinEnvironment.CompatibilityLevel getMinCompatibilityLevel() {
        return MixinEnvironment.CompatibilityLevel.JAVA_17;
    }

    @Override
    public MixinEnvironment.CompatibilityLevel getMaxCompatibilityLevel() {
        return MixinEnvironment.CompatibilityLevel.JAVA_21;
    }

    @Override
    public ILogger getLogger(String name) {
        return new LoggerAdapterJava(name);
    }
}
