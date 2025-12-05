package net.villagerzock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;

public class MixinClassLoader extends AccessModifyingClassLoader {

    private MixinProxy proxy = null;

    public MixinClassLoader(URL[] urls, ClassLoader parent) {
        super(urls, parent);
    }

    @Override
    public String getName() {
        return "LaunchInjector";
    }

    /**
     * Nach MixinBootstrap.init() + Mixins.addConfiguration(...)
     * aufrufen, damit der Proxy seinen internen Transformer holen kann.
     */
    public void postInit() {
        this.proxy = new MixinProxy();
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        // 1. Wenn wir sie schon haben, nichts neu machen
        Class<?> loadedClass = findLoadedClass(name);
        if (loadedClass != null) {
            return loadedClass;
        }

        // 2. Klassen, die wir NICHT anfassen wollen (Sponge, ASM, JDK, usw.)
        // -> an den normalen Mechanismus / Parent delegieren
        if (!shouldTransform(name)) {
            return super.findClass(name);
        }

        try {
            // 3. Rohes Byte-Array für die Klasse besorgen (nur aus unseren URLs)
            byte[] baseClassBytes = loadRawClassBytes(name);
            if (baseClassBytes == null) {
                // Nicht in unseren URLs -> Parent / Standard
                throw new ClassNotFoundException(name);
            }

            byte[] classBytes = baseClassBytes;

            // 4. Mixin-Transform ausführen, wenn Proxy bereit ist
            if (proxy != null) {
                String internalName = name.replace('.', '/');
                byte[] transformed = proxy.transformClassBytes(internalName, internalName, baseClassBytes);

                // Laut LaunchWrapper-Konvention: null = "nicht verändert"
                if (transformed != null) {
                    classBytes = transformed;
                }
            }

            // 5. Klasse definieren
            return defineClass(name, classBytes, 0, classBytes.length);
        } catch (IOException e) {
            throw new ClassNotFoundException(name, e);
        }
    }

    /**
     * Entscheidet, ob diese Klasse überhaupt durch unseren Mixin-Pfad laufen soll.
     * Hier kannst du ggf. Mod-Packages ergänzen.
     */
    private boolean shouldTransform(String name) {
        // Dein Spiel + APIs
        if (name.startsWith("net.villagerzock")) return true;

        // Sponge/Mixin/ASM etc. müssen in Ruhe gelassen werden
        if (name.startsWith("org.spongepowered.")) return false;
        if (name.startsWith("org.objectweb.asm.")) return false;

        // Standardmäßig alles andere nicht anfassen
        return false;
    }

    /**
     * Rohes Class-Bytearray aus den URLs dieses Loaders laden.
     * (NICHT den Parent-ClassLoader scannen!)
     */
    @Override
    protected byte[] loadRawClassBytes(String name) throws IOException {
        String path = name.replace('.', '/').concat(".class");
        URL resource = findResource(path);
        if (resource == null) {
            return null;
        }

        try (InputStream in = resource.openStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
            return out.toByteArray();
        }
    }
}
