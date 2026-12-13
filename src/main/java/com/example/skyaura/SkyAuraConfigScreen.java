package com.example.skyaura;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SkyAuraConfigScreen extends Screen {
    private static final int[] PALETTE = {
            0x78A7FF,
            0xFF8A5C,
            0x8A5CFF,
            0x101A3A,
            0x6FE7C8,
            0xFF6FAE,
            0xFFD166,
            0x4B5563
    };

    private static final String[] PALETTE_NAMES = {
            "skyaura.palette.day",
            "skyaura.palette.sunset",
            "skyaura.palette.violet",
            "skyaura.palette.night",
            "skyaura.palette.mint",
            "skyaura.palette.rose",
            "skyaura.palette.gold",
            "skyaura.palette.storm"
    };

    private static final int SWATCH_WIDTH = 26;
    private static final int SWATCH_HEIGHT = 20;
    private static final int SWATCH_GAP = 5;
    private static final int PALETTE_Y = 54;

    private static final int SLIDER_WIDTH = 220;
    private static final int HUE_Y = 102;
    private static final int SATURATION_Y = 132;
    private static final int BRIGHTNESS_Y = 162;

    private final Screen parent;

    private float hue;
    private float saturation;
    private float brightness;
    private int activeSlider = -1;

    public SkyAuraConfigScreen(Screen parent) {
        super(Text.translatable("skyaura.sky.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        SkyAuraConfig config = SkyAuraConfig.get();

        float[] hsb = rgbToHsb(config.getSkyRgb());
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("skyaura.menu.back"),
                button -> close()
        ).dimensions(this.width / 2 - 100, this.height - 28, 200, 20).build());
    }

    private int paletteStartX() {
        int total = PALETTE.length * SWATCH_WIDTH + (PALETTE.length - 1) * SWATCH_GAP;
        return (this.width - total) / 2;
    }

    private int swatchX(int index) {
        return paletteStartX() + index * (SWATCH_WIDTH + SWATCH_GAP);
    }

    private int sliderX() {
        return (this.width - SLIDER_WIDTH) / 2;
    }

    private int sliderY(int index) {
        if (index == 0) return HUE_Y;
        if (index == 1) return SATURATION_Y;
        return BRIGHTNESS_Y;
    }

    private int currentRgb() {
        return java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(1.0f, hue / 360.0f)),
                Math.max(0.0f, Math.min(1.0f, saturation)),
                Math.max(0.0f, Math.min(1.0f, brightness))
        ) & 0xFFFFFF;
    }

    private void applyCurrentColor(boolean save) {
        SkyAuraConfig config = SkyAuraConfig.get();
        config.skyRgb = currentRgb();
        config.skyEnabled = true;
        if (save) {
            SkyAuraConfig.save();
        }
    }

    private float[] rgbToHsb(int rgb) {
        int red = (rgb >> 16) & 0xFF;
        int green = (rgb >> 8) & 0xFF;
        int blue = rgb & 0xFF;
        return java.awt.Color.RGBtoHSB(red, green, blue, null);
    }

    private void setFromPreset(int rgb) {
        float[] hsb = rgbToHsb(rgb);
        this.hue = hsb[0] * 360.0f;
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        applyCurrentColor(true);
    }

    private int getPresetAt(double mouseX, double mouseY) {
        for (int i = 0; i < PALETTE.length; i++) {
            int x = swatchX(i);
            if (mouseX >= x && mouseX < x + SWATCH_WIDTH
                    && mouseY >= PALETTE_Y && mouseY < PALETTE_Y + SWATCH_HEIGHT) {
                return i;
            }
        }
        return -1;
    }

    private int getSliderAt(double mouseX, double mouseY) {
        int x = sliderX();

        for (int i = 0; i < 3; i++) {
            int y = sliderY(i);
            if (mouseX >= x - 4 && mouseX <= x + SLIDER_WIDTH + 4
                    && mouseY >= y - 2 && mouseY <= y + 20) {
                return i;
            }
        }

        return -1;
    }

    private void updateSlider(int slider, double mouseX) {
        double value = (mouseX - sliderX()) / (double) SLIDER_WIDTH;
        value = Math.max(0.0, Math.min(1.0, value));

        if (slider == 0) {
            this.hue = (float) (value * 360.0);
        } else if (slider == 1) {
            this.saturation = (float) value;
        } else {
            this.brightness = (float) value;
        }

        applyCurrentColor(false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int preset = getPresetAt(mouseX, mouseY);
            if (preset >= 0) {
                setFromPreset(PALETTE[preset]);
                return true;
            }

            int slider = getSliderAt(mouseX, mouseY);
            if (slider >= 0) {
                this.activeSlider = slider;
                updateSlider(slider, mouseX);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (this.activeSlider >= 0) {
            updateSlider(this.activeSlider, mouseX);
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.activeSlider >= 0) {
            this.activeSlider = -1;
            SkyAuraConfig.save();
            return true;
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int rgb = currentRgb();

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 14, 0xFFFFFF);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.translatable("skyaura.config.palette"),
                cx, 42, 0xFFFFFF
        );

        for (int i = 0; i < PALETTE.length; i++) {
            int x = swatchX(i);
            boolean selected = (SkyAuraConfig.get().getSkyRgb() & 0xFFFFFF) == PALETTE[i];
            boolean hovered = mouseX >= x && mouseX < x + SWATCH_WIDTH
                    && mouseY >= PALETTE_Y && mouseY < PALETTE_Y + SWATCH_HEIGHT;

            int border = selected ? 0xFFFFFFFF : (hovered ? 0xFFAAAAAA : 0xFF444444);
            context.fill(x - 1, PALETTE_Y - 1, x + SWATCH_WIDTH + 1, PALETTE_Y + SWATCH_HEIGHT + 1, border);
            context.fill(x, PALETTE_Y, x + SWATCH_WIDTH, PALETTE_Y + SWATCH_HEIGHT, 0xFF000000 | PALETTE[i]);
        }

        drawSlider(context, getHueTrackColor(), this.hue / 360.0f,
                Text.translatable("skyaura.config.hue", Math.round(this.hue)), HUE_Y);
        drawSlider(context, getSaturationTrackColor(), this.saturation,
                Text.translatable("skyaura.config.saturation", Math.round(this.saturation * 100.0f)), SATURATION_Y);
        drawSlider(context, getBrightnessTrackColor(), this.brightness,
                Text.translatable("skyaura.config.brightness", Math.round(this.brightness * 100.0f)), BRIGHTNESS_Y);

        int previewLeft = sliderX();
        int previewTop = 188;
        context.fill(previewLeft - 1, previewTop - 1, previewLeft + SLIDER_WIDTH + 1, previewTop + 13, 0xFFFFFFFF);
        context.fill(previewLeft, previewTop, previewLeft + SLIDER_WIDTH, previewTop + 12, 0xFF000000 | rgb);

        int hoveredPreset = getPresetAt(mouseX, mouseY);
        Text info = hoveredPreset >= 0
                ? Text.translatable(PALETTE_NAMES[hoveredPreset])
                : Text.translatable("skyaura.config.preview", String.format("#%06X", rgb));

        context.drawCenteredTextWithShadow(this.textRenderer, info, cx, 204, 0xFFFFFF);
    }

    private void drawSlider(DrawContext context, int trackColor, float progress, Text label, int y) {
        int x = sliderX();

        context.drawTextWithShadow(this.textRenderer, label, x, y - 12, 0xFFFFFF);
        context.fill(x, y + 5, x + SLIDER_WIDTH, y + 15, 0xFF333333);
        context.fill(x, y + 5, x + SLIDER_WIDTH, y + 15, trackColor);

        int knobX = x + Math.round(progress * SLIDER_WIDTH);
        context.fill(knobX - 3, y + 2, knobX + 3, y + 18, 0xFFFFFFFF);
        context.fill(knobX - 1, y + 4, knobX + 1, y + 16, 0xFF222222);
    }

    private int getHueTrackColor() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(0.999f, this.hue / 360.0f)), 1.0f, 1.0f
        );
    }

    private int getSaturationTrackColor() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(0.999f, this.hue / 360.0f)),
                this.saturation,
                this.brightness
        );
    }

    private int getBrightnessTrackColor() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(0.999f, this.hue / 360.0f)),
                this.saturation,
                this.brightness
        );
    }

    @Override
    public void close() {
        SkyAuraConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
