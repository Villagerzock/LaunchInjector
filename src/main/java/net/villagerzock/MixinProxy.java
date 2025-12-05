package net.villagerzock;

import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.Proxy;
import org.spongepowered.asm.service.MixinService;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MixinProxy {
    private static List<MixinProxy> proxies = new ArrayList();
    private static IMixinTransformer transformer;

    public static void init(){
        try {
            Class<?> transformerClass = Class.forName("org.spongepowered.asm.mixin.transformer.MixinTransformer");
            Constructor<IMixinTransformer> constructor = (Constructor<IMixinTransformer>) transformerClass.getDeclaredConstructor();
            constructor.setAccessible(true);
            transformer = constructor.newInstance();
        } catch (ClassNotFoundException | NoSuchMethodException | InstantiationException | IllegalAccessException |
                 InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean isActive = true;

    public MixinProxy() {
        for(MixinProxy proxy : proxies) {
            proxy.isActive = false;
        }

        proxies.add(this);
        MixinService.getService().getLogger("mixin").debug("Adding new mixin transformer proxy #{}", new Object[]{proxies.size()});
    }

    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        return this.isActive ? transformer.transformClassBytes(name, transformedName, basicClass) : basicClass;
    }

    public String getName() {
        return this.getClass().getName();
    }

    public boolean isDelegationExcluded() {
        return true;
    }

    public byte[] transformClassBytes(String name, String transformedName, byte[] basicClass) {
        return this.isActive ? transformer.transformClassBytes(name, transformedName, basicClass) : basicClass;
    }
}
