package net.adequoir.muft.api.client.configs;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.adequoir.muft.api.client.gui.ConfigSlider;
import net.adequoir.muft.api.client.gui.ConfigButton;
import net.adequoir.muft.api.client.util.RenderColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class IntOption extends ConfigOption {
    final String selectedNameTemplate;
    final TooltipFunc<Integer> tooltipFunc;
    final int maxValue;
    final int minValue;
    final int defaultValue;
    Integer value;
    private Component selectedName = CommonComponents.EMPTY;

    protected IntOption(ResourceLocation id, int defaultValue, int minValue, int maxValue, boolean valueBased) {
        super(id);
        if (minValue > maxValue) {
            throw new IllegalArgumentException("minValue(" + minValue + ") cannot be than maxValue(" + maxValue + ")");
        }
        this.maxValue = maxValue;
        this.minValue = minValue;
        this.defaultValue = Math.clamp(defaultValue, minValue, maxValue);
        setValue(defaultValue);
        this.tooltipFunc = tooltipOf(id, valueBased);
        selectedNameTemplate = id.toLanguageKey("options", "value");
    }

    private void setValue(int value) {
        this.value = Math.clamp(value, minValue, maxValue);
        applySelectedName();
    }

    private void applySelectedName() { selectedName = Component.translatable(selectedNameTemplate, value); }

    public @Override ConfigButton create(RenderColor color, int x, int y) {
        return new ConfigSlider(color, x, y) {
            {
                double sliderStep = (double) (value - minValue) / (maxValue - minValue);
                setSliderValue(sliderStep);
            }

            protected @Override void applyValue() {
                int delta = maxValue - minValue;
                int step = (int) (sliderValue * (double) delta);
                setValue(minValue + step);
            }

            protected @Override Component getTitle() { return title(); }
            protected @Override List<FormattedCharSequence> getTooltipData() { return tooltipFunc.get(value); }

            protected @Override void renderValue(GuiGraphics context, int minY, int maxX, int height) {
                int textMargin = (height - textRenderer().lineHeight + 1) >> 1;

                int valueX = maxX - textRenderer().width(selectedName);
                int valueY = minY + textMargin;

                context.drawString(textRenderer(), selectedName, valueX, valueY, CommonColors.WHITE);
            }
        };
    }

    protected @Override void save(JsonObject save) { save.addProperty(name(), value); }
    protected @Override void load(JsonObject save) {
        var element = save.get(name());
        if (!(element instanceof JsonPrimitive primitive) || !primitive.isNumber()) { setValue(defaultValue); return; }
        setValue(primitive.getAsNumber().intValue());
    }
}
