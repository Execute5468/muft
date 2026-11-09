package net.adequoir.muft.api.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.adequoir.muft.Muft;
import net.adequoir.muft.api.client.gui.ConfigTitleWidget;
import net.adequoir.muft.api.client.gui.ConfigFactory;
import net.adequoir.muft.api.client.util.RenderColor;
import net.adequoir.muft.api.loader.LoaderUtil;
import net.adequoir.muft.api.loader.ModMetadata;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

public final class ConfigLayout {
    private static final StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Component GENERAL_TEXT = Component.translatable("options.muft.category.general");
    private static final Class<?> OPTIONS_CLASS = ConfigOption.class;
    private static final int DEFAULT_ACCENT_COLOR = 0xFF52A535;

    private final ModMetadata metadata;
    private final Class<?> clazz;
    private final RenderColor color;
    private final @Nullable ResourceLocation icon;
    private final File file;
    private final OptionsFactory factory;
    private @Nullable List<ConfigFactory> options;

    public ConfigLayout(String modId, String filename) {
        this(STACK_WALKER.getCallerClass(), modId, filename, DEFAULT_ACCENT_COLOR, false);
    }
    public ConfigLayout(String modId, String filename, int color) {
        this(STACK_WALKER.getCallerClass(), modId, filename, color, false);
    }
    public ConfigLayout(String modId, String filename, boolean icon) {
        this(STACK_WALKER.getCallerClass(), modId, filename, DEFAULT_ACCENT_COLOR, icon);
    }
    public ConfigLayout(String modId, String filename, int color, boolean icon) {
        this(STACK_WALKER.getCallerClass(), modId, filename, color, icon);
    }

    private ConfigLayout(Class<?> callerClass, String modId, String filename, int color, boolean hasIcon) {
        this.metadata = LoaderUtil.metadataOrThrow(modId);
        
        this.clazz = callerClass;
        this.file = new File("config/" + filename + ".json");
        this.color = new RenderColor(color);
        this.icon = hasIcon ? ResourceLocation.fromNamespaceAndPath(modId, "config/icon") : null;
        this.factory = new OptionsFactory(metadata.id());
    }

    public ModMetadata metadata() { return this.metadata; }
    public RenderColor color() { return this.color; }
    public @Nullable ResourceLocation icon() { return this.icon; }
    public List<ConfigFactory> options() { return getOrCreateOptions(); }
    public OptionsFactory factory() { return this.factory; }
    
    public void load() {
        if (!file.exists()) {
            Muft.LOGGER.info("Config for mod '{}' not detected, creating config", metadata.name());
            save();
        } else Muft.LOGGER.info("Loading existing config for mod '{}'", metadata.name());

        try (var reader = new FileReader(file)) {
            var json = JsonParser.parseReader(reader).getAsJsonObject();
            var options = options();
            for (int i = 0; i < options.size(); i++) {
                var factory = options.get(i);
                if (!(factory instanceof ConfigOption option)) continue;
                option.load(json);
            }
        } catch (IOException e) {
            Muft.LOGGER.warn("Failed to load config for mod '{}'", metadata.name());
        }
    }
    
    @SuppressWarnings("ResultOfMethodCallIgnored")
    public void save() {
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) parentDir.mkdirs();

        try (var writer = new FileWriter(file)) {
            var json = new JsonObject();
            var options = options();
            for (int i = 0; i < options.size();i++) {
                var factory = options.get(i);
                if (!(factory instanceof ConfigOption option)) continue;
                option.save(json);
            }
            GSON.toJson(json, writer);
        } catch (IOException e) {
            Muft.LOGGER.warn("Failed to save config for mod '{}'", metadata.name());
        }
    }

    private List<ConfigFactory> getOrCreateOptions() {
        if (options == null) options = computeOptions(metadata, clazz);
        return options;
    }

    private static List<ConfigFactory> computeOptions(ModMetadata metadata, Class<?> clazz) {
        Muft.LOGGER.info("Initializing config elements for class {}", clazz.getSimpleName());
        var optionsMap = new LinkedHashMap<String, ArrayList<ConfigOption>>();

        var fields = clazz.getDeclaredFields();
        for (var field: fields) {
            var modifiers = field.getModifiers();
            var isConstant = Modifier.isPublic(modifiers)
                    && Modifier.isStatic(modifiers)
                    && Modifier.isFinal(modifiers);
            if (!isConstant || !OPTIONS_CLASS.isAssignableFrom(field.getType())) continue;
            var optionAnnot = field.getAnnotation(Category.class);
            var category = optionAnnot != null ? optionAnnot.value() : "general";
            var list = optionsMap.computeIfAbsent(category, c -> new ArrayList<>());
            list.add(getField(field));
        }

        var flatList = new ArrayList<ConfigFactory>();
        for (var entry: optionsMap.entrySet()) flattenEntry(metadata, flatList, entry);
        return List.copyOf(flatList);
    }

    private static void flattenEntry(ModMetadata metadata, ArrayList<ConfigFactory> flatList, Map.Entry<String, ArrayList<ConfigOption>> entry) {
        var category = entry.getKey();
        var options = entry.getValue();
        if (options.isEmpty()) return;

        var text = !category.equals("general")
                ? Component.translatable("options." + metadata.id() + ".category." + category)
                : GENERAL_TEXT;
        flatList.add((color, x, y) -> new ConfigTitleWidget(text, color, x, y));
        flatList.addAll(options);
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
