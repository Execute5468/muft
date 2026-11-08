package net.adequoir.muft.api.client.configs;

import net.adequoir.muft.Muft;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public final class ConfigHelper {
    private static final Class<?> OPTIONS_CLASS = ConfigOption.class;

    public static List<ConfigOption> getOptions(Class<?> config) {
        var managers = new ArrayList<ConfigOption>();

        var fields = config.getDeclaredFields();

        for (var field: fields) {
            var modifiers = field.getModifiers();
            var isConstant = Modifier.isPublic(modifiers)
                    && Modifier.isStatic(modifiers)
                    && Modifier.isFinal(modifiers);
            if (!isConstant) continue;
            if (!OPTIONS_CLASS.isAssignableFrom(field.getType())) continue;
            ConfigOption option = getField(field);
            managers.add(option);
        }
        return managers;
    }

    @SuppressWarnings("unchecked")
    private static <T> T getField(Field field) {
        field.setAccessible(true);
        try {
            return (T) field.get(null);
        } catch (IllegalAccessException e) {
            Muft.LOGGER.warn("Unable to load config option '{}'", field.getName());
            throw new IllegalStateException(e);
        }
    }

    private ConfigHelper() {}
}
