package net.villagerzock;

import org.spongepowered.asm.service.IGlobalPropertyService;
import org.spongepowered.asm.service.IPropertyKey;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GlobalPropertyServiceImpl implements IGlobalPropertyService {

    private static final Map<IPropertyKey, Object> PROPS = new ConcurrentHashMap<>();

    @Override
    public IPropertyKey resolveKey(String s) {
        return new StringPropertyKey(s);
    }

    @Override
    public <T> T getProperty(IPropertyKey iPropertyKey) {
        return (T) PROPS.get(iPropertyKey);
    }

    @Override
    public void setProperty(IPropertyKey iPropertyKey, Object o) {
        PROPS.put(iPropertyKey, o);
    }

    @Override
    public <T> T getProperty(IPropertyKey iPropertyKey, T t) {
        return (T) PROPS.getOrDefault(iPropertyKey,t);
    }

    @Override
    public String getPropertyString(IPropertyKey iPropertyKey, String s) {
        return PROPS.getOrDefault(iPropertyKey,s).toString();
    }


    public record StringPropertyKey(String s) implements IPropertyKey {
    }
}
