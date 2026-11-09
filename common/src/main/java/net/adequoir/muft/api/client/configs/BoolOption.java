package net.adequoir.muft.api.client.configs;

import com.google.gson.JsonObject;
import net.adequoir.muft.Muft;
import net.adequoir.muft.api.client.gui.ConfigButton;
import net.adequoir.muft.api.client.util.RenderColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class BoolOption extends ConfigOption {
    private static final ResourceLocation T_TOGGLE_ON = Muft.id("config/toggle_on");
    private static final ResourceLocation T_TOGGLE_OFF = Muft.id("config/toggle_off");
    private static final RenderColor DISABLED_TOGGLE_COLOR = new RenderColor(0xFF3F3F3F);
    private static final int TOGGLE_WIDTH = 23;
    private static final int TOGGLE_HEIGHT = 12;

    private final boolean valueBased;
    private final boolean defaultValue;
    private boolean value;

    public @Override ConfigButton create(RenderColor color, int x, int y) { return new Button(color, x, y); }

    public BoolOption(ResourceLocation id, boolean defaultValue) { this(id, defaultValue, false); }
    public BoolOption(ResourceLocation id, boolean defaultValue, boolean valueBased) {
        super(id);
        this.defaultValue = defaultValue;
        this.valueBased = valueBased;
    }

    public boolean value() { return this.value; }

    protected @Override void save(JsonObject save) { save.addProperty(name(), value); }
    protected @Override void load(JsonObject save) {
        var element = save.get(name());
        value = element == null || !element.isJsonPrimitive() ? defaultValue : element.getAsBoolean();
    }

    private class Button extends ConfigButton {
        final Component title = computeTitle();
        List<FormattedCharSequence> tooltip = computeTooltip(id, valueBased);
        boolean prev;

        public Button(RenderColor color, int x, int y) {
            super(color, x, y);
        }

        protected @Override List<FormattedCharSequence> getTooltipData() {
            if (valueBased && prev != value) {
                tooltip = computeTooltip(id, true);
                prev = value;
            }
            return tooltip;
        }

        protected @Override void onPress() { value = !value; }

        protected @Override void render(GuiGraphics context, int minX, int minY, int maxX, int maxY) {
            var sprite = value ? T_TOGGLE_ON : T_TOGGLE_OFF;
            var color = value ? this.color : DISABLED_TOGGLE_COLOR;

            int height = maxY - minY;

            int x = maxX - MARGIN - TOGGLE_WIDTH;
            int y = minY + ((height - TOGGLE_HEIGHT + 1) >> 1);

            context.fill(x, y + 1, x + TOGGLE_WIDTH, y + TOGGLE_HEIGHT - 1, color.value());

            context.blitSprite(sprite, x, y, TOGGLE_WIDTH, TOGGLE_HEIGHT);
            renderTitle(context, title, minX, minY, maxY);
        }


        protected @Override String valueString() { return String.valueOf(value); }
    }
}
