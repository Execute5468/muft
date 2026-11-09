package net.adequoir.muft.client.config;

import net.adequoir.muft.Muft;
import net.adequoir.muft.api.client.config.*;
import net.adequoir.muft.client.sound.PocketJukeboxManager;

public interface MuftConfig {
    ConfigLayout LAYOUT = new ConfigLayout(Muft.MOD_ID, "musical_feature", 0xFF07CCA8, true);
    OptionsFactory FACTORY = LAYOUT.factory();

    @Category(Categories.POCKET_JUKEBOX)
    BoolOption HIGHLIGHT_SELECTED_DISC = FACTORY.ofBool("highlight_selected_disc", false);

    @Category(Categories.POCKET_JUKEBOX)
    BoolOption BETTER_DISC_TOOLTIP = FACTORY.ofBool("better_disc_tooltip", false);

    @Category(Categories.POCKET_JUKEBOX)
    EnumOption<PocketJukeboxManager.SongOrder> SONG_ORDER = FACTORY.ofEnum("song_order", PocketJukeboxManager.SongOrder.RANDOM, true);

    interface Categories {
        String POCKET_JUKEBOX = "pocket_jukebox";
    }
}
