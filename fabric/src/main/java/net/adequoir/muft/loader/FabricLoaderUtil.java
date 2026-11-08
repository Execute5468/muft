package net.adequoir.muft.loader;

import net.adequoir.muft.api.loader.LoaderUtil;
import net.adequoir.muft.api.Platform;
import net.adequoir.muft.api.loader.ModMetadata;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public class FabricLoaderUtil extends LoaderUtil {
    protected @Override boolean hasModId(String modId) { return FabricLoader.getInstance().isModLoaded(modId); }
    protected @Override boolean isClientInstance() { return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT; }

    protected @Override @Nullable ModMetadata getMetadata(String modId) {
        var container = FabricLoader.getInstance().getModContainer(modId);
        if (container.isEmpty()) return null;
        var modMetadata = container.get().getMetadata();
        return new ModMetadata(modMetadata.getId(), modMetadata.getName(), modMetadata.getDescription(), modMetadata.getVersion().getFriendlyString());
    }

    protected @Override Platform getPlatform() { return Platform.FABRIC; }
}
