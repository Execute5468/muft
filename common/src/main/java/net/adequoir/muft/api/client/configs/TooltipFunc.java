package net.adequoir.muft.api.client.configs;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract sealed class TooltipFunc<T> {
    private static final int MAX_WIDTH = 200;
    public abstract List<FormattedCharSequence> get(T value);

    public static final class Constant<T> extends TooltipFunc<T> {
        final Component text;
        @Nullable List<FormattedCharSequence> tooltip;
        public Constant(String translationKey) { text = Component.translatable(translationKey); }

        public List<FormattedCharSequence> get(T value) { return tooltip != null ? tooltip : computeTooltip(); }

        private List<FormattedCharSequence> computeTooltip() {
            tooltip = textRenderer().split(text, MAX_WIDTH);
            return tooltip;
        }
    }

    public static final class Value<T> extends TooltipFunc<T> {
        final String translationKey;
        @Nullable T prev;
        List<FormattedCharSequence> tooltip = List.of();

        public Value(String translationKey) { this.translationKey = translationKey; }

        public @Override List<FormattedCharSequence> get(T value) {
            if (value != prev) {
                prev = value;
                updateTooltip();
            }
            return tooltip;
        }

        private void updateTooltip() {
            var text = Component.translatable(translationKey + "." + String.valueOf(prev).toLowerCase());
            tooltip = textRenderer().split(text, MAX_WIDTH);
        }
    }

    private static Font textRenderer() { return Minecraft.getInstance().font; }
}
