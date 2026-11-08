package net.adequoir.muft.api.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.adequoir.muft.Muft;
import net.adequoir.muft.api.client.util.RenderColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class ConfigElement extends AbstractWidget {
    private static final Font TEXT_RENDERER = Minecraft.getInstance().font;
    private static final ResourceLocation BULLET = Muft.id("config/options_bullet");

    private static final int BULLET_LENGTH = 18;
    private static final int HEIGHT = ConfigWidget.HEIGHT;
    private static final int MARGIN = 3;
    private static final int TOTAL_HEIGHT = HEIGHT + MARGIN;
    private static final int WIDTH = ConfigWidget.WIDTH;
    private static final int BG_COLOR = 0x7F000000;

    final Component title;
    final RenderColor color;

    public ConfigElement(Component title, RenderColor color, int x, int y) {
        super(x, y, WIDTH, TOTAL_HEIGHT, CommonComponents.EMPTY);
        this.color = color;
        this.title = title;
    }

    protected @Override void renderWidget(GuiGraphics context, int mouseX, int mouseY, float partialTick) {
        int minX = getX();
        int minY = getY();
        int maxX = minX + width;
        int maxY = minY + HEIGHT;

        context.fill(minX, minY, maxX, maxY, BG_COLOR);
        RenderSystem.setShaderColor(color.red(), color.green(), color.blue(), 1.0F);
        context.blitSprite(BULLET, minX, minY, BULLET_LENGTH, BULLET_LENGTH);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        int textX = minX + BULLET_LENGTH;
        int textY = minY + ((HEIGHT - TEXT_RENDERER.lineHeight + 1) >> 1);
        context.drawString(TEXT_RENDERER, title, textX, textY, color.value());
    }

    public @Override void playDownSound(SoundManager handler) {}
    protected @Override void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
}
