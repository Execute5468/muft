package net.adequoir.muft.api.client.configs;

import net.adequoir.muft.Muft;
import net.adequoir.muft.client.sound.PocketJukeboxManager;

public interface TestConfig {
    ConfigLayout LAYOUT = new ConfigLayout(Muft.MOD_ID, 0xFF07CCA8, true);

    BoolOption FIRST = ofBool("i_had_strings", true);
    BoolOption SECOND = ofBool("but_now_im_free", false);
    BoolOption THIRD = ofBool("there_are_no_strings_on_me", false);

    @Category("pocket_jukebox")
    EnumOption<PocketJukeboxManager.SongOrder> ORDER = ofEnum("song_order", PocketJukeboxManager.SongOrder.RANDOM, true);

    IntOption COOL_SLIDER = ofInt("cool_slider", 5, 0, 10, false);

    private static BoolOption ofBool(String name, boolean defaultValue) {
        return new BoolOption(Muft.id(name), defaultValue);
    }

    private static <E extends Enum<E>> EnumOption<E> ofEnum(String name, E defaultValue, boolean valueBased) {
        return new EnumOption<>(Muft.id(name), defaultValue, valueBased);
    }

    private static IntOption ofInt(String name, int defaultValue, int minValue, int maxValue, boolean valueBased) {
        return new IntOption(Muft.id(name), defaultValue, minValue, maxValue, valueBased);
    }
}