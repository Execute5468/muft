package net.adequoir.muft.api.client.configs;

import com.google.gson.JsonObject;
import net.adequoir.muft.api.client.gui.ConfigFactory;
import net.adequoir.muft.api.client.gui.ConfigButton;
import net.adequoir.muft.api.client.util.RenderColor;
import net.adequoir.muft.util.StringUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public abstract class ConfigOption implements ConfigFactory {
    private static final int MAX_TITLE_WIDTH = 160;
    protected final ResourceLocation id;
    private @Nullable Component title;

    protected ConfigOption(ResourceLocation id) { this.id = id; }

    public final String name() { return id.getPath(); }
    public final Component title() { return title != null ? title : computeTitle(); }

    private Component computeTitle() {
        var titleString = Component.translatable(id.toLanguageKey("options")).getString();
        title = Component.literal(StringUtil.truncateAndTrail(titleString, MAX_TITLE_WIDTH));
        return title;
    }

    public @Override abstract ConfigButton create(RenderColor color, int x, int y);

    protected abstract void save(JsonObject save);
    protected abstract void load(JsonObject save);

    protected static <T> TooltipFunc<T> tooltipOf(ResourceLocation id, boolean valueBased) {
        var baseTranslationKey = id.toLanguageKey("options", "tooltip");
        return valueBased
                ? new TooltipFunc.Value<>(baseTranslationKey)
                : new TooltipFunc.Constant<>(baseTranslationKey);
    }
}