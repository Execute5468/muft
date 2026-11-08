package net.adequoir.muft.api.client.gui;

import net.adequoir.muft.api.client.configs.ConfigLayout;
import net.adequoir.muft.api.client.configs.TestConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AutoConfigScreen extends Screen {
    private static final Component OPTIONS = Component.literal("Options");
    private static final Font TEXT_RENDERER = Minecraft.getInstance().font;

    private static final int BG_COLOR = 0x7F000000;

    static final int MENU_WIDTH = 256;
    private static final int MARGIN = 6;
    private static final int HEADER_HEIGHT = 32;
    private static final int HEADER_Y_SPACE = HEADER_HEIGHT + MARGIN * 2;
    private static final int FOOTER_HEIGHT = 20;
    private static final int FOOTER_Y_SPACE = FOOTER_HEIGHT + MARGIN * 2;

    private static final int ICON_LENGTH = HEADER_HEIGHT;

    private static final int DONE_BUTTON_WIDTH = 150;
    private static final int DONE_BUTTON_X_OFFSET = (MENU_WIDTH - DONE_BUTTON_WIDTH) / 2;

    private final @Nullable Screen parent;
    private final ConfigLayout layout;
    private final List<AbstractWidget> options;
    private int xOffset;

    public AutoConfigScreen(@Nullable Screen parent) {
        this(parent, TestConfig.LAYOUT);
    }

    public AutoConfigScreen(@Nullable Screen parent, ConfigLayout layout) {
        super(OPTIONS);
        this.parent = parent;
        this.layout = layout;
        this.options = layout.options()
                             .stream()
                             .map(factory -> factory.create(layout.color(), 0, 0))
                             .toList();
    }

    protected void init() {
        xOffset = (width - MENU_WIDTH) >>> 1;

        initOptions();
        int footerYOffset = height - FOOTER_Y_SPACE + MARGIN;
        addRenderableWidget(new DoneButton(xOffset + DONE_BUTTON_X_OFFSET, footerYOffset));
    }

    private void initOptions() {
        var y = HEADER_Y_SPACE;
        for (int i = 0; i < options.size();i++) {
            var widget = options.get(i);
            widget.setX(xOffset);
            widget.setY(y);
            addRenderableWidget(widget);

            y += widget.getHeight();
        }
    }

    public @Override void renderBackground(GuiGraphics ctx, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(ctx, mouseX, mouseY, partialTick);
        renderHeader(ctx);
    }

    private void renderHeader(GuiGraphics ctx) {
        var minX = xOffset;
        var maxX = minX + MENU_WIDTH;
        var minY = MARGIN;
        var maxY = minY + HEADER_HEIGHT;

        ctx.fill(minX, minY, maxX, maxY, BG_COLOR);

        int renderX = minX;
        var icon = layout.icon();

        if (icon != null) {
            ctx.blitSprite(icon, minX, minY, ICON_LENGTH, ICON_LENGTH);
            renderX += ICON_LENGTH + MARGIN;
        } else renderX += MARGIN;

        int lineHeight = TEXT_RENDERER.lineHeight;
        int lineSpace = HEADER_HEIGHT - (lineHeight << 1);
        int lineSpacing = lineSpace / 3;
        int midLineSpacing = (lineSpace + 2) / 3;

        int renderY = minY + lineSpacing;

        ctx.drawString(TEXT_RENDERER, layout.metadata().name(), renderX, renderY, layout.color().value());
        ctx.drawString(TEXT_RENDERER, layout.metadata().version(), renderX, renderY + lineHeight + midLineSpacing, layout.color().value());
    }

    public @Override void onClose() { if (minecraft != null) minecraft.setScreen(parent); }

    private class DoneButton extends AbstractButton {
        private static final int COLOR = BG_COLOR;
        private static final int HOVERED_COLOR = 0x3FFFFFFF;

        private static final Component DONE = Component.translatable("gui.done");

        private DoneButton(int x, int y) { super(x, y, DONE_BUTTON_WIDTH, FOOTER_HEIGHT, DONE); }

        protected @Override void renderWidget(GuiGraphics context, int mouseX, int mouseY, float partialTick) {
            var bgColor = isHovered ? HOVERED_COLOR : COLOR;

            var maxX = getX() + width;
            var maxY = getY() + height;

            context.fill(getX(), getY(), maxX, maxY, bgColor);
            renderString(context, Minecraft.getInstance().font, CommonColors.WHITE);
        }

        public @Override void onPress() { onClose(); }
        protected @Override void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {}
    }
}