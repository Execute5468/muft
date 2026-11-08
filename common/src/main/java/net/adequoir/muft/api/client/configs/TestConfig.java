package net.adequoir.muft.api.client.configs;

import net.adequoir.muft.Muft;
import net.adequoir.muft.client.sound.PocketJukeboxManager;

public interface TestConfig {
    ConfigLayout LAYOUT = new ConfigLayout(Muft.MOD_ID, "MUFT", 0xFF07CCA8, true);

    BoolOption FIRST = ofBool("i_had_strings", true);
    BoolOption SECOND = ofBool("but_now_im_free", false);
    BoolOption THIRD = ofBool("there_are_no_strings_on_me", false);

    @Category("pocket_jukebox")
    EnumOption<PocketJukeboxManager.SongOrder> ORDER = ofEnum("song_order", PocketJukeboxManager.SongOrder.RANDOM, true);

    IntOption COOL_SLIDER = ofInt("cool_slider", 5, 0, 10, false);
//
//    BoolOption A = test();
//    BoolOption B = test();
//    BoolOption C = test();
//    BoolOption D = test();
//    BoolOption E = test();
//    BoolOption F = test();
//    BoolOption G = test();
//    BoolOption H = test();
//    BoolOption I = test();
//    BoolOption J = test();
//    BoolOption K = test();
//    BoolOption L = test();
//    BoolOption M = test();
//    BoolOption N = test();
//    BoolOption O = test();
//    BoolOption P = test();
//    BoolOption Q = test();
//    BoolOption R = test();
//    BoolOption S = test();
//    BoolOption T = test();
//    BoolOption U = test();
//    BoolOption V = test();

    private static BoolOption ofBool(String name, boolean defaultValue) {
        return new BoolOption(Muft.id(name), defaultValue);
    }

    private static <E extends Enum<E>> EnumOption<E> ofEnum(String name, E defaultValue, boolean valueBased) {
        return new EnumOption<>(Muft.id(name), defaultValue, valueBased);
    }

    private static IntOption ofInt(String name, int defaultValue, int minValue, int maxValue, boolean valueBased) {
        return new IntOption(Muft.id(name), defaultValue, minValue, maxValue, valueBased);
    }

    private static BoolOption test() {
        return new BoolOption(Muft.id("a"), true);
    }
}