package net.adequoir.muft.api.client.configs;

import net.adequoir.muft.Muft;
import net.adequoir.muft.api.loader.LoaderUtil;
import net.adequoir.muft.api.loader.ModMetadata;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public final class ConfigLayout {
    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private static final Class<?> OPTIONS_CLASS = ConfigOption.class;
    private static final int DEFAULT_ACCENT_COLOR = 0xFF52A535;

    private final ModMetadata metadata;
    private final Class<?> clazz;
    private final int accentColor;
    private final @Nullable ResourceLocation icon;
    private @Nullable List<ConfigOption> options;

    public ConfigLayout(String modId) {
        this(STACK_WALKER.getCallerClass(), modId, DEFAULT_ACCENT_COLOR, false);
    }
    public ConfigLayout(String modId, int accentColor) {
        this(STACK_WALKER.getCallerClass(), modId, accentColor, false);
    }
    public ConfigLayout(String modId, boolean icon) {
        this(STACK_WALKER.getCallerClass(), modId, DEFAULT_ACCENT_COLOR, icon);
    }
    public ConfigLayout(String modId, int accentColor, boolean icon) {
        this(STACK_WALKER.getCallerClass(), modId, accentColor, icon);
    }

    private ConfigLayout(Class<?> callerClass, String modId, int accentColor, boolean hasIcon) {
        this.metadata = LoaderUtil.metadataOrThrow(modId);
        this.clazz = callerClass;
        this.accentColor = accentColor;
        this.icon = hasIcon ? ResourceLocation.fromNamespaceAndPath(modId, "config/icon") : null;
    }

    public ModMetadata metadata() { return this.metadata; }
    public int accentColor() { return this.accentColor; }
    public @Nullable ResourceLocation icon() { return this.icon; }
    public List<ConfigOption> options() { return getOrCreateOptions(); }

    private List<ConfigOption> getOrCreateOptions() {
        if (options == null) options = getOptions(clazz);
        return options;
    }

    private static List<ConfigOption> getOptions(Class<?> clazz) {
        Muft.LOGGER.info("Fetching Config fields from class {}", clazz);
        var options = new ArrayList<ConfigOption>();

        var fields = clazz.getDeclaredFields();
        for (var field: fields) {
            var modifiers = field.getModifiers();
            var isConstant = Modifier.isPublic(modifiers)
                    && Modifier.isStatic(modifiers)
                    && Modifier.isFinal(modifiers);
            if (!isConstant) continue;
            if (!OPTIONS_CLASS.isAssignableFrom(field.getType())) continue;
            ConfigOption option = getField(field);
            options.add(option);
        }
        return List.copyOf(options);
    }

    @SuppressWarnings("unchecked")
    private static <T> T getField(Field field) {
        try {
            return (T) field.get(null);
        } catch (IllegalAccessException e) {
            Muft.LOGGER.warn("Unable to load config option '{}'", field.getName());
            throw new IllegalStateException(e);
        }
    }
}
