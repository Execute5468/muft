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
    private final List<ConfigElement> options;
    private int xOffset;
    private int bodyMaxY;
    private int optionsMaxY;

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
        bodyMaxY = height - FOOTER_Y_SPACE;

        int footerYOffset = height - FOOTER_Y_SPACE + MARGIN;
        addRenderableWidget(new DoneButton(xOffset + DONE_BUTTON_X_OFFSET, footerYOffset));

        initOptions();
    }

    private void initOptions() {
        var y = HEADER_Y_SPACE;
        for (int i = 0; i < options.size();i++) {
            var widget = options.get(i);
            widget.setX(xOffset);
            widget.setY(y);
            addWidget(widget);

            y += widget.getHeight();
        }
        optionsMaxY = y;
    }

    public @Override boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (options.isEmpty() || optionsMaxY <= bodyMaxY) return false;
        int offset = ConfigButton.HEIGHT * (int) scrollY;

        if (scrollY > 0.0) {
            var first = options.getFirst();
            var newY = first.getY() + offset;
            if (newY > HEADER_Y_SPACE) offset = HEADER_Y_SPACE - first.getY();
        } else {
            var last = options.getLast();
            var bottom = last.getBottom();
            var newY = bottom + offset;
            if (newY < bodyMaxY) offset = bodyMaxY - bottom;
        }
        if (offset == 0) return false;

        for (int i = 0; i < options.size(); i++) {
            var option = options.get(i);
            option.setY(option.getY() + offset);
        }
        return true;
    }

    public @Override void renderBackground(GuiGraphics ctx, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(ctx, mouseX, mouseY, partialTick);
        renderHeader(ctx);
        renderWidgets(ctx, mouseX, mouseY, partialTick);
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

        int lineHeight = textRenderer().lineHeight;
        int lineSpace = HEADER_HEIGHT - (lineHeight << 1);
        int lineSpacing = lineSpace / 3;
        int midLineSpacing = (lineSpace + 2) / 3;

        int renderY = minY + lineSpacing;

        ctx.drawString(textRenderer(), layout.metadata().name(), renderX, renderY, layout.color().value());
        ctx.drawString(textRenderer(), layout.metadata().version(), renderX, renderY + lineHeight + midLineSpacing, layout.color().value());
    }

    private void renderWidgets(GuiGraphics ctx, int mouseX, int mouseY, float tickDelta) {
        ConfigElement hoveredElement = null;
        ctx.enableScissor(xOffset, HEADER_Y_SPACE, xOffset + MENU_WIDTH, bodyMaxY);
        for (int i = 0; i < options.size();i++) {
            var option = options.get(i);
            if (option.getY() < HEADER_Y_SPACE) continue;
            if (option.getY() > bodyMaxY) break;
            option.render(ctx, mouseX, mouseY, tickDelta);
            if (option.isHovered()) hoveredElement = option;
        }
        ctx.disableScissor();
        if (hoveredElement != null) hoveredElement.drawTooltip(ctx, mouseX, mouseY);
    }

    public @Override void onClose() {
        if (minecraft != null) minecraft.setScreen(parent);
        layout.save();
    }

    private static Font textRenderer() { return Minecraft.getInstance().font; }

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