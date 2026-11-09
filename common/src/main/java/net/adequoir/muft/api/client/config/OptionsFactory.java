package net.adequoir.muft.api.client.config;

import net.minecraft.resources.ResourceLocation;

public final class OptionsFactory {
    private final String namespace;
    OptionsFactory(String modId) { this.namespace = modId; }

    public <E extends Enum<E>> EnumOption<E> ofEnum(String name, E defaultValue) {
        return ofEnum(name, defaultValue, false);
    }
    public <E extends Enum<E>> EnumOption<E> ofEnum(String name, E defaultValue, boolean valueBased) {
        return new EnumOption<>(idOf(name), defaultValue, valueBased);
    }

    public BoolOption ofBool(String name, boolean defaultValue) { return ofBool(name, defaultValue, false); }
    public BoolOption ofBool(String name, boolean defaultValue, boolean valueBased) {
        return new BoolOption(idOf(name), defaultValue, valueBased);
    }

    public IntOption ofInt(String name, int defaultValue, int min, int max) {
        return new IntOption(idOf(name), defaultValue, min, max);
    }

    private ResourceLocation idOf(String path) { return ResourceLocation.fromNamespaceAndPath(namespace, path); }
}
