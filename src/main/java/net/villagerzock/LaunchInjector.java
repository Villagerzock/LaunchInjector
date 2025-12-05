package net.villagerzock;

import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.launch.MixinLaunchPlugin;
import org.spongepowered.asm.launch.MixinTweaker;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.transformer.Proxy;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.service.MixinServiceAbstract;
import org.spongepowered.asm.service.mojang.MixinServiceLaunchWrapperBootstrap;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ServiceLoader;
import java.util.jar.JarFile;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class LaunchInjector {

    public <T extends IMain> void inject(String[] args, T main, String modsFolder) {
        System.out.println("\u001B[0;32mStarting Launch Injector!\u001B[0m");
        try {
            File modsFile = new File(modsFolder);
            if (!modsFile.exists()) {
                modsFile.mkdirs();
                return;
            }
            int length = modsFile.listFiles().length;
            URL[] mods = new URL[length];
            for (int i = 0; i < length; i++) {
                File file = modsFile.listFiles()[i];
                mods[0] = file.toURI().toURL();
            }
            MixinClassLoader loader = new MixinClassLoader(mods, LaunchInjector.class.getClassLoader());
            for (File file : modsFile.listFiles()) {
                if (file.getName().endsWith(".jar")) {
                    JarFile jarFile = new JarFile(file);
                    ModContainer modContainer = ModContainer.readFromJar(jarFile);
                    ModContainer.getLoadedMods().add(modContainer);
                }
            }

            System.setProperty("mixin.env.disableRefMap","true");
            MixinServiceImpl.init(loader);
            System.setProperty("mixin.service","MixinServiceImpl");

            MixinBootstrap.init();
            MixinProxy.init();

            loader.postInit();


            for (ModContainer modContainer : ModContainer.getLoadedMods()) {
                if (modContainer.getMixinConfig() != null && modContainer.getMixinConfig().isEmpty()) {
                    Mixins.addConfiguration(modContainer.getMixinConfig());
                }
            }


            main.run(args);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}