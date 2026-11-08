package net.adequoir.muft.loader;

import net.adequoir.muft.api.loader.LoaderUtil;
import net.adequoir.muft.api.Platform;
import net.adequoir.muft.api.loader.ModMetadata;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public final class NeoForgeLoaderUtil extends LoaderUtil {
    protected @Override boolean hasModId(String modId) { return ModList.get().isLoaded(modId); }
    protected @Override Platform getPlatform() { return Platform.NEOFORGE; }
    protected @Override boolean isClientInstance() { return FMLEnvironment.dist == Dist.CLIENT; }

    protected @Override @Nullable ModMetadata getMetadata(String modId) {
        var container = ModList.get().getModContainerById(modId);
        if (container.isEmpty()) return null;
        var info = container.get().getModInfo();
        return new ModMetadata(info.getModId(), info.getDisplayName(), info.getDescription(), info.getVersion().toString());
    }
}