package net.adequoir.muft.api.client.gui;

import net.adequoir.muft.api.client.util.RenderColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public abstract class ConfigButton extends ConfigElement {
    protected static final int MAX_TEXT_WIDTH = 200;
    static final int WIDTH = AutoConfigScreen.MENU_WIDTH;
    static final int HEIGHT = 18;
    protected static final int MARGIN = 6;
    static final int BG_COLOR = 0x3F000000;
    static final int HOVERED_COLOR = 0x3FFFFFFF;

    protected final RenderColor color;

    public ConfigButton(RenderColor color, int x, int y) {
        super(x, y, WIDTH, HEIGHT, CommonComponents.EMPTY);
        this.color = color;
    }

    protected abstract void onPress();
    protected abstract void render(GuiGraphics context, int minX, int minY, int maxX, int maxY);
    protected abstract List<FormattedCharSequence> getTooltipData();

    protected void renderTitle(GuiGraphics context, Component title, int minX, int minY, int maxY) {
        int height = maxY - minY;
        int textMargin = (height - textRenderer().lineHeight + 1) >> 1;

        int renderX = minX + MARGIN;
        int renderY = minY + textMargin;
        context.drawString(textRenderer(), title, renderX, renderY, CommonColors.WHITE);
    }

    public @Override void onClick(double mouseX, double mouseY) { if (isHovered || isInUse()) onPress(); }

    public @Override void playDownSound(SoundManager handler) { if (isHovered || isInUse()) super.playDownSound(handler); }

    protected @Override void renderWidget(GuiGraphics context, int mouseX, int mouseY, float partialTick) {
        boolean inUse = isHovered || isInUse();
        int color = inUse ? HOVERED_COLOR : BG_COLOR;

        int minX = getX();
        int minY = getY();
        int maxX = minX + width;
        int maxY = minY + height;

        context.fill(minX, minY, maxX, maxY, color);
        render(context, minX, minY, maxX, maxY);
    }

    public @Override void drawTooltip(GuiGraphics context, int mouseX, int mouseY) {
        if (!isHovered && !isInUse()) return;
        int minX = getX();
        int minY = getY();
        int maxY = minY + height;

        context.fill(minX, minY, minX + 2, maxY, this.color.value());
        context.renderTooltip(textRenderer(), getTooltipData(), mouseX, mouseY);
    }

    protected abstract String valueString();

    protected List<FormattedCharSequence> computeTooltip(ResourceLocation id, boolean valueBased) {
        var baseTranslationKey = id.toLanguageKey("options", "tooltip");
        var text = !valueBased
                ? Component.translatable(baseTranslationKey)
                : Component.translatable(baseTranslationKey + "." + valueString());
        return textRenderer().split(text, MAX_TEXT_WIDTH);
    }

    protected boolean isInUse() { return false; }
    protected @Override void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
}