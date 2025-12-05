package net.villagerzock;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ModContainer {
    @Getter
    private static List<ModContainer> loadedMods = new ArrayList<>();
    @Getter
    private final String name;
    @Getter
    private final String version;
    @Getter
    private final String author;
    @Getter
    private final String description;
    @Getter
    private final String modId;
    @Getter
    private final String mixinConfig;
    private final Map<String,String[]> entrypoints;

    public ModContainer(String name, String version, String author, String description, String modId, String mixinConfig, Map<String, String[]> entrypoints) {
        this.name = name;
        this.version = version;
        this.author = author;
        this.description = description;
        this.modId = modId;
        this.mixinConfig = mixinConfig;
        this.entrypoints = entrypoints;
    }

    public static ModContainer readFromJar(JarFile jarFile) {
        JarEntry entry = jarFile.getJarEntry("mod.json");
        if (entry != null) {
            try (InputStream is = jarFile.getInputStream(entry)){
                JsonObject jsonObject = new Gson().fromJson(new InputStreamReader(is),JsonObject.class);
                String name = jsonObject.get("name").getAsString();
                String version = jsonObject.get("version").getAsString();
                String author = jsonObject.get("author").getAsString();
                String description = jsonObject.get("description").getAsString();
                String modId = jsonObject.get("mod_id").getAsString();
                String mixinConfig = jsonObject.get("mixin_config").getAsString();
                Map<String, String[]> entrypoints = new HashMap<>();
                JsonObject entrypointsJson = jsonObject.getAsJsonObject("entrypoints");
                for (Map.Entry<String, JsonElement> e : entrypointsJson.entrySet()) {
                    String key = e.getKey();
                    JsonArray value = e.getValue().getAsJsonArray();
                    String[] entrypoint = new String[value.size()];
                    for (int i = 0; i < value.size(); i++) {
                        entrypoint[i] = value.get(i).getAsString();
                    }
                    entrypoints.put(key, entrypoint);
                }
                return new ModContainer(name, version, author, description, modId, mixinConfig, entrypoints);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }else {
            throw new IdiotException("A mod doth not haveth a mod.json");
        }
    }

    public <T> T[] getEntrypoints(String name, Function<Integer,T[]> constructor) {
        String[] classNames = entrypoints.get(name);
        T[] t = constructor.apply(classNames.length);
        for (int i = 0; i < classNames.length; i++) {
            try {
                Class<?> clazz = Class.forName(classNames[i]);
                Object instance = clazz.newInstance();
                t[i] = (T) instance;
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        return t;
    }
}
