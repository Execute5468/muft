package net.adequoir.muft.api.client.gui;

import net.adequoir.muft.api.client.util.RenderColor;

@FunctionalInterface
public interface ConfigFactory {
    ConfigElement create(RenderColor accentColor, int x, int y);
}
