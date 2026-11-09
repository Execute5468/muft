package net.adequoir.muft.api.client.gui;

import net.adequoir.muft.api.client.util.RenderColor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;

public abstract class ConfigSlider extends ConfigButton {
    private static final int SLIDER_WIDTH = 90;
    private static final int SLIDER_HEIGHT = 2;
    private static final int SLIDER_HANDLE_WIDTH = 4;
    private static final int SLIDER_HANDLE_HALF_WIDTH = 4 / 2;
    private static final int SLIDER_HANDLE_HEIGHT = 12;
    private static final int SLIDER_SPACE = SLIDER_WIDTH + MARGIN * 2;

    protected double sliderValue;
    final int steps;
    boolean isDraggingSlider;

    public ConfigSlider(RenderColor color, int x, int y, int steps) {
        super(color, x, y);
        this.steps = steps;
    }

    protected final @Override void onPress() {}

    protected @Override void render(GuiGraphics context, int minX, int minY, int maxX, int maxY) {
        int height = maxY - minY;

        if (isHovered || isDraggingSlider) {
            renderSliderAndValue(context, minY, maxX, height);
        } else {
            int textMargin = (height - textRenderer().lineHeight + 1) >> 1;
            int titleX = minX + MARGIN;
            int titleY = minY + textMargin;

            context.drawString(textRenderer(), getTitle(), titleX, titleY, CommonColors.WHITE);
            renderValue(context, minY, maxX - MARGIN, height);
        }
    }

    private void renderSliderAndValue(GuiGraphics context, int minY, int maxX, int height) {
        int sliderMaxX = maxX - MARGIN;
        int sliderMinX = sliderMaxX - SLIDER_WIDTH;

        int sliderMinY = minY + ((height - SLIDER_HEIGHT + 1) >> 1);
        int sliderMaxY = sliderMinY + SLIDER_HEIGHT;

        context.fill(sliderMinX, sliderMinY, sliderMaxX, sliderMaxY, color.value());

        int step = (int) (steps * sliderValue);
        int sliderHandleX = sliderMinX + (step * (SLIDER_WIDTH - SLIDER_HANDLE_WIDTH) / steps);
        int sliderHandleY = minY + ((height - SLIDER_HANDLE_HEIGHT + 1) >> 1);

        context.fill(
            sliderHandleX,
            sliderHandleY,
            sliderHandleX + SLIDER_HANDLE_WIDTH,
            sliderHandleY + SLIDER_HANDLE_HEIGHT,
            CommonColors.WHITE
        );
        renderValue(context, minY, maxX - SLIDER_SPACE, height);
    }

    protected abstract void renderValue(GuiGraphics context, int minY, int maxX, int height);
    protected abstract Component getTitle();
    public @Override void onClick(double mouseX, double mouseY) {
        if ((isHovered || isInUse()) && isInSliderSpace(mouseX)) setValueFromMouse(mouseX);
    }

    protected @Override void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
        if (isInSliderSpace(mouseX)) {
            setValueFromMouse(mouseX);
            isDraggingSlider = true;
        }
        super.onDrag(mouseX, mouseY, dragX, dragY);
    }

    public @Override void playDownSound(SoundManager handler) {}
    public @Override void onRelease(double mouseX, double mouseY) {
        if (isDraggingSlider) {
            super.playDownSound(Minecraft.getInstance().getSoundManager());
            isDraggingSlider = false;
        }
    }
    private void setValueFromMouse(double mouseX) {
        double handleOffsetX = getX() + width - MARGIN - SLIDER_WIDTH + SLIDER_HANDLE_HALF_WIDTH;
        setSliderValue((mouseX - handleOffsetX) / (double) (SLIDER_WIDTH - SLIDER_HANDLE_WIDTH));
    }

    protected void setSliderValue(double sliderValue) {
        this.sliderValue = Mth.clamp(sliderValue, 0.0, 1.0);
        applyValue();
    }

    protected abstract void applyValue();

    protected @Override boolean isInUse() { return isDraggingSlider; }
    private boolean isInSliderSpace(double mouseX) { return mouseX >= getX() + width - SLIDER_SPACE; }
}
