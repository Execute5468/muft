package net.adequoir.muft;

import net.adequoir.muft.api.client.configs.TestConfig;
import net.adequoir.muft.client.config.MuftConfigManager;
import net.adequoir.muft.client.registry.MuftScreens;
import net.fabricmc.api.ClientModInitializer;

public class MusicalFeatureClient implements ClientModInitializer  {

    public @Override void onInitializeClient() {
        TestConfig.LAYOUT.load();
//        MuftConfigManager.init();
        MuftScreens.init();
    }
}
