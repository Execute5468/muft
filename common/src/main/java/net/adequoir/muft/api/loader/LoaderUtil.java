package net.adequoir.muft.api.loader;

import net.adequoir.muft.api.Bootstrapper;
import net.adequoir.muft.api.Platform;
import org.jetbrains.annotations.Nullable;

public abstract class LoaderUtil {
    private static final LoaderUtil INSTANCE = Bootstrapper.instance().loaderUtil();

    protected abstract boolean hasModId(String modId);
    protected abstract Platform getPlatform();
    protected abstract boolean isClientInstance();
    protected abstract @Nullable ModMetadata getMetadata(String modId);

    public static boolean isLoaded(String modId) { return INSTANCE.hasModId(modId); }
    public static boolean isClient() { return INSTANCE.isClientInstance(); }
    public static Platform platform() { return INSTANCE.getPlatform(); }
    public static @Nullable ModMetadata metadataOf(String modId) { return INSTANCE.getMetadata(modId); }

    public static ModMetadata metadataOrThrow(String modId) {
        var metadata = INSTANCE.getMetadata(modId);
        if (metadata != null) return metadata;
        throw new IllegalArgumentException("Unable to fetch metadata for mod with id:" + modId);
    }
}