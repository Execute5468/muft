package net.adequoir.muft.api.client.configs;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.adequoir.muft.api.client.gui.ConfigButton;
import net.adequoir.muft.api.client.util.RenderColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;

import java.util.Arrays;
import java.util.List;

public final class EnumOption<E extends Enum<E>> extends ConfigOption {
    private final List<E> values;
    private final E defaultValue;
    private final boolean valueBased;
    private E selected;

    public EnumOption(ResourceLocation id, E defaultValue) { this(id, defaultValue, false); }
    public EnumOption(ResourceLocation id, E defaultValue, boolean valueBased) {
        super(id);
        var clazz = defaultValue.getDeclaringClass();
        this.values = Arrays.asList(clazz.getEnumConstants());
        this.defaultValue = defaultValue;
        this.selected = defaultValue;
        this.valueBased = valueBased;
    }

    public @Override ConfigButton create(RenderColor color, int x, int y) { return new Button(color, x, y); }

    public E value() { return selected; }

    protected @Override void save(JsonObject save) { save.addProperty(name(), selected.ordinal()); }
    protected @Override void load(JsonObject save) {
        var element = save.get(name());
        if (!(element instanceof JsonPrimitive primitive) || !primitive.isNumber()) { selected = defaultValue; return; }
        var index = primitive.getAsInt();
        selected = index < 0 || index > values.size() ? defaultValue : values.get(index);
    }

    private class Button extends ConfigButton {
        final Component title = computeTitle();
        Component nameText;
        List<FormattedCharSequence> tooltip = computeTooltip(id, valueBased);
        E prev = selected;

        public Button(RenderColor color, int x, int y) {
            super(color, x, y);
            nameText = computeNameText();
        }

        protected @Override String valueString() { return selected.toString().toLowerCase(); }

        protected @Override List<FormattedCharSequence> getTooltipData() { return tooltip; }
        protected @Override void onPress() {
            int nextOrd = (selected.ordinal() + 1) % values.size();
            selected = values.get(nextOrd);
        }

        private void update() {
            if (prev == selected) return;
            nameText = computeNameText();
            if (valueBased) tooltip = computeTooltip(id, true);
            prev = selected;
        }

        private Component computeNameText() { return Component.translatable(id.toLanguageKey("options", selected.name().toLowerCase())); }

        protected @Override void render(GuiGraphics context, int minX, int minY, int maxX, int maxY) {
            update();

            int height = maxY - minY;
            int textMargin = (height - textRenderer().lineHeight + 1) >> 1;

            int renderX = minX + MARGIN;
            int renderY = minY + textMargin;

            int valueX = maxX - MARGIN - textRenderer().width(nameText);

            context.drawString(textRenderer(), title, renderX, renderY, CommonColors.WHITE);
            context.drawString(textRenderer(), nameText, valueX, renderY, CommonColors.WHITE);
        }
    }
}
