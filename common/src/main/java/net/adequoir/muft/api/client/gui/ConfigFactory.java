package net.adequoir.muft.api.client.gui;

import net.adequoir.muft.api.client.util.RenderColor;
import net.minecraft.client.gui.components.AbstractWidget;

@FunctionalInterface
public interface ConfigFactory {
    AbstractWidget create(RenderColor accentColor, int x, int y);
}
