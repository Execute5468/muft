package net.adequoir.muft.api.client.configs;

import com.google.gson.JsonObject;
import net.adequoir.muft.Muft;
import net.adequoir.muft.api.client.gui.ConfigWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class BoolOption extends ConfigOption {
    private static final ResourceLocation T_TOGGLE_ON = Muft.id("config/toggle_on");
    private static final ResourceLocation T_TOGGLE_OFF = Muft.id("config/toggle_off");
    private static final int TOGGLE_WIDTH = 23;
    private static final int TOGGLE_HEIGHT = 12;

    private final TooltipFunc<Boolean> tooltipFunc;
    private final boolean defaultValue;
    private boolean value;

    public @Override ConfigWidget createWidget(int x, int y) {
        return new ConfigWidget(x, y) {
            protected @Override List<FormattedCharSequence> getTooltipData() { return tooltipFunc.get(value); }
            protected @Override void onPress() { value = !value; }

            protected @Override void render(GuiGraphics context, int minX, int minY, int maxX, int maxY) {
                var sprite = value ? T_TOGGLE_ON : T_TOGGLE_OFF;

                int height = maxY - minY;

                int x = maxX - MARGIN - TOGGLE_WIDTH;
                int y = minY + ((height - TOGGLE_HEIGHT + 1) >> 1);

                context.blitSprite(sprite, x, y, TOGGLE_WIDTH, TOGGLE_HEIGHT);
                renderTitle(context, title(), minX, minY, maxY);
            }
        };
    }

    public BoolOption(ResourceLocation id, boolean defaultValue) { this(id, defaultValue, false); }
    public BoolOption(ResourceLocation id, boolean defaultValue, boolean valueBased) {
        super(id);
        this.defaultValue = defaultValue;
        this.tooltipFunc = tooltipOf(id, valueBased);
    }

    public boolean value() { return this.value; }

    protected @Override void save(JsonObject save) { save.addProperty(name(), value); }
    protected @Override void load(JsonObject save) {
        var element = save.get(name());
        value = element == null || !element.isJsonPrimitive() ? defaultValue : element.getAsBoolean();
    }
}
