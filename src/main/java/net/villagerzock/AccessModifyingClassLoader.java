package net.villagerzock;

import org.objectweb.asm.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.*;

public class AccessModifyingClassLoader extends URLClassLoader {
    public AccessModifyingClassLoader(URL[] urls, ClassLoader parent) {
        super(urls, parent);
    }
    /**
     * Lädt die rohen Class-Bytes für eine Klasse nur aus den URLs dieses
     * ClassLoaders (nicht aus dem Parent).
     */
    protected byte[] loadRawClassBytes(String name) throws IOException {
        // "net.villagerzock.GameMain" -> "net/villagerzock/GameMain.class"
        String path = name.replace('.', '/').concat(".class");
        // findResource(...) sucht NUR in den URLs dieses Loaders
        URL resource = findResource(path);
        if (resource == null) {
            if (shouldTransform(name)){
                try (InputStream in = getResourceAsStream(path)) {
                    if (in == null) {
                        return null;
                    }
                    return in.readAllBytes();
                }
            }else {
                return null;
            }
        }

        try (InputStream in = resource.openStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            byte[] buf = new byte[4096];
            int read;
            while ((read = in.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return out.toByteArray();
        }
    }
    /**
     * Macht die Klasse selbst + alle Methoden/Felder public.
     * Kannst du anpassen, wenn du z.B. nur die Klasse public machen willst.
     */
    protected byte[] makeEverythingPublic(byte[] classBytes) {
        ClassReader cr = new ClassReader(classBytes);
        ClassWriter cw = new ClassWriter(cr, 0);

        ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
            @Override
            public void visit(int version, int access, String name,
                              String signature, String superName, String[] interfaces) {
                int newAccess = access;

                // Klasse auf public setzen
                newAccess &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
                newAccess |= Opcodes.ACC_PUBLIC;

                super.visit(version, newAccess, name, signature, superName, interfaces);
            }

            @Override
            public FieldVisitor visitField(int access, String name, String descriptor,
                                           String signature, Object value) {
                int newAccess = access;
                newAccess &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
                newAccess |= Opcodes.ACC_PUBLIC;
                return super.visitField(newAccess, name, descriptor, signature, value);
            }

            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                int newAccess = access;
                newAccess &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
                newAccess |= Opcodes.ACC_PUBLIC;
                return super.visitMethod(newAccess, name, descriptor, signature, exceptions);
            }
        };

        cr.accept(cv, 0);
        return cw.toByteArray();
    }
    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        try {
            byte[] classBytes = loadRawClassBytes(name);
            if (classBytes == null) {
                throw new ClassNotFoundException(name);
            }

            byte[] transformed = makeEverythingPublic(classBytes);
            return defineClass(name, transformed, 0, transformed.length);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean shouldTransform(String name) {
        // Nur dein Game/Mods
        if (name.startsWith("net.villagerzock")) return true;
        // ggf. andere Mod-Packages

        return false;
    }
}
