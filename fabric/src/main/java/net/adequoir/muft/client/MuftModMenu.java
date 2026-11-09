package net.adequoir.muft.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.adequoir.muft.api.client.gui.AutoConfigScreen;
import net.adequoir.muft.client.config.MuftConfig;

public class MuftModMenu implements ModMenuApi {
    public @Override ConfigScreenFactory<?> getModConfigScreenFactory() { return AutoConfigScreen.of(MuftConfig.LAYOUT)::apply; }
}