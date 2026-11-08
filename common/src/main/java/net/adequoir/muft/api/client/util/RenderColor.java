package net.adequoir.muft.api.client.util;

public final class RenderColor {
    private final int value;
    private final float r;
    private final float g;
    private final float b;

    public RenderColor(int value) {
        this.value = value | 0xFF000000;

        int r = (value >> 16) & 0xFF;
        int g = (value >> 8) & 0xFF;
        int b = value & 0xFF;

        this.r = ((float) r) / 255.0F;
        this.g = ((float) g) / 255.0F;
        this.b = ((float) b) / 255.0F;
    }

    public int value() { return value; }
    public float red() { return r; }
    public float green() { return g; }
    public float blue() { return b; }

    public @Override int hashCode() { return value; }
    public @Override boolean equals(Object other) {
        return this == other || other instanceof RenderColor color && color.value == value;
    }
    public @Override String toString() { return "#" + String.format("%X", value); }
}
