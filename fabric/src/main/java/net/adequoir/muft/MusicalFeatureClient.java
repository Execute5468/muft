package net.adequoir.muft;

import net.adequoir.muft.client.config.MuftConfig;
import net.adequoir.muft.client.registry.MuftScreens;
import net.fabricmc.api.ClientModInitializer;

public class MusicalFeatureClient implements ClientModInitializer  {

    public @Override void onInitializeClient() {
        MuftConfig.LAYOUT.load();
        MuftScreens.init();
    }
}
