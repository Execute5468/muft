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
    private final TooltipFunc<E> tooltipFunc;
    private E selected;
    private Component selectedName = CommonComponents.EMPTY;

    private void applySelectedName() {
        selectedName = Component.translatable(id.toLanguageKey("options", selected.name().toLowerCase()));
    }

    public EnumOption(ResourceLocation id, E defaultValue) { this(id, defaultValue, false); }
    public EnumOption(ResourceLocation id, E defaultValue, boolean valueBased) {
        super(id);
        var clazz = defaultValue.getDeclaringClass();
        this.values = Arrays.asList(clazz.getEnumConstants());
        this.defaultValue = defaultValue;
        this.selected = defaultValue;
        applySelectedName();
        tooltipFunc = tooltipOf(id, valueBased);
    }

    public @Override ConfigButton create(RenderColor color, int x, int y) {
        return new ConfigButton(color, x, y) {
            protected @Override List<FormattedCharSequence> getTooltipData() { return tooltipFunc.get(selected); }
            protected @Override void onPress() {
                int nextOrd = (selected.ordinal() + 1) % values.size();
                selected = values.get(nextOrd);
                applySelectedName();
            }

            protected @Override void render(GuiGraphics context, int minX, int minY, int maxX, int maxY) {
                int height = maxY - minY;
                int textMargin = (height - textRenderer().lineHeight + 1) >> 1;

                int renderX = minX + MARGIN;
                int renderY = minY + textMargin;

                int valueX = maxX - MARGIN - textRenderer().width(selectedName);

                context.drawString(textRenderer(), title(), renderX, renderY, CommonColors.WHITE);
                context.drawString(textRenderer(), selectedName, valueX, renderY, CommonColors.WHITE);
            }
        };
    }

    public E value() { return selected; }

    protected @Override void save(JsonObject save) { save.addProperty(name(), selected.ordinal()); }
    protected @Override void load(JsonObject save) {
        var element = save.get(name());
        if (!(element instanceof JsonPrimitive primitive) || !primitive.isNumber()) {
            selected = defaultValue;
            applySelectedName();
            return;
        }
        var index = primitive.getAsInt();
        selected = index < 0 || index > values.size() ? defaultValue : values.get(index);
        applySelectedName();
    }
}
