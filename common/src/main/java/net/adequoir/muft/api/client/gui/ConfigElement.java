package net.adequoir.muft.api.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public abstract class ConfigElement extends AbstractWidget {
    public ConfigElement(int x, int y, int width, int height, Component message) { super(x, y, width, height, message); }

    public void drawTooltip(GuiGraphics context, int mouseX, int mouseY) {}

    protected static Font textRenderer() { return Minecraft.getInstance().font; }
}
