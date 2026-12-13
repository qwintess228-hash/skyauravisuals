package com.example.skyaura;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class SkyAuraMainScreen extends Screen {
    private static final int ACCENT = 0xFF8B5CF6;
    private static final int ACCENT_SOFT = 0x558B5CF6;
    private static final int PANEL = 0xF0101018;
    private static final int PANEL_DARK = 0xFF0B0B11;
    private static final int BORDER = 0x33FFFFFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0xFF8B8B9A;

    private static final int[] PALETTE = {
            0x78A7FF, 0xFF8A5C, 0x8A5CFF, 0x101A3A,
            0x6FE7C8, 0xFF6FAE, 0xFFD166, 0x4B5563
    };

    private static final String[] PALETTE_NAMES = {
            "skyaura.palette.day", "skyaura.palette.sunset",
            "skyaura.palette.violet", "skyaura.palette.night",
            "skyaura.palette.mint", "skyaura.palette.rose",
            "skyaura.palette.gold", "skyaura.palette.storm"
    };

    private final Screen parent;
    private int tab = 0;
    private float hue;
    private float saturation;
    private float brightness;
    private int activeSlider = -1;

    public SkyAuraMainScreen(Screen parent) {
        super(Text.translatable("skyaura.menu.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        SkyAuraConfig config = SkyAuraConfig.get();
        float[] hsb = rgbToHsb(config.getSkyRgb());
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
    }

    private int panelX() {
        return Math.max(10, (this.width - 420) / 2);
    }

    private int panelY() {
        return Math.max(10, (this.height - 220) / 2);
    }

    private int panelW() {
        return Math.min(420, this.width - 20);
    }

    private int panelH() {
        return Math.min(220, this.height - 20);
    }

    private int contentX() {
        return panelX() + 98;
    }

    private int contentW() {
        return panelW() - 110;
    }

    private int currentRgb() {
        return java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(1.0f, hue / 360.0f)),
                Math.max(0.0f, Math.min(1.0f, saturation)),
                Math.max(0.0f, Math.min(1.0f, brightness))
        ) & 0xFFFFFF;
    }

    private float[] rgbToHsb(int rgb) {
        return java.awt.Color.RGBtoHSB(
                (rgb >> 16) & 0xFF,
                (rgb >> 8) & 0xFF,
                rgb & 0xFF,
                null
        );
    }

    private void applyColor(boolean save) {
        SkyAuraConfig config = SkyAuraConfig.get();
        config.skyRgb = currentRgb();
        config.skyEnabled = true;
        if (save) {
            SkyAuraConfig.save();
        }
    }

    private void selectPreset(int rgb) {
        float[] hsb = rgbToHsb(rgb);
        this.hue = hsb[0] * 360.0f;
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        applyColor(true);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int tabAt(double mx, double my) {
        int x = panelX() + 8;
        int y = panelY() + 52;

        for (int i = 0; i < 2; i++) {
            if (inside(mx, my, x, y + i * 34, 80, 28)) {
                return i;
            }
        }

        return -1;
    }

    private int swatchSize() {
        return Math.min(42, (contentW() - 15) / 4);
    }

    private int paletteX() {
        int total = 4 * swatchSize() + 15;
        return contentX() + (contentW() - total) / 2;
    }

    private int paletteY() {
        return panelY() + 68;
    }

    private int swatchX(int index) {
        return paletteX() + (index % 4) * (swatchSize() + 5);
    }

    private int swatchY(int index) {
        return paletteY() + (index / 4) * (swatchSize() + 5);
    }

    private int presetAt(double mx, double my) {
        if (tab != 0) return -1;

        for (int i = 0; i < PALETTE.length; i++) {
            if (inside(mx, my, swatchX(i), swatchY(i), swatchSize(), swatchSize())) {
                return i;
            }
        }

        return -1;
    }

    private int sliderY(int index) {
        return switch (index) {
            case 0 -> panelY() + 142;
            case 1 -> panelY() + 164;
            default -> panelY() + 186;
        };
    }

    private int sliderAt(double mx, double my) {
        if (tab != 0) return -1;

        for (int i = 0; i < 3; i++) {
            if (inside(mx, my, contentX() - 2, sliderY(i) - 4, contentW() + 4, 20)) {
                return i;
            }
        }

        return -1;
    }

    private void updateSlider(int slider, double mx) {
        double value = (mx - contentX()) / (double) contentW();
        value = Math.max(0.0, Math.min(1.0, value));

        if (slider == 0) {
            this.hue = (float) (value * 360.0);
        } else if (slider == 1) {
            this.saturation = (float) value;
        } else {
            this.brightness = (float) value;
        }

        applyColor(false);
    }

    private boolean effectsToggleAt(double mx, double my) {
        return tab == 1 && inside(mx, my, contentX(), panelY() + 86, 42, 20);
    }

    private boolean particleMinusAt(double mx, double my) {
        return tab == 1 && inside(mx, my, contentX(), panelY() + 138, 28, 18);
    }

    private boolean particlePlusAt(double mx, double my) {
        return tab == 1 && inside(mx, my, contentX() + 34, panelY() + 138, 28, 18);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) {
            return super.mouseClicked(mx, my, button);
        }

        if (inside(mx, my, panelX() + panelW() - 26, panelY() + 10, 16, 16)) {
            close();
            return true;
        }

        int clickedTab = tabAt(mx, my);
        if (clickedTab >= 0) {
            this.tab = clickedTab;
            this.activeSlider = -1;
            return true;
        }

        int preset = presetAt(mx, my);
        if (preset >= 0) {
            selectPreset(PALETTE[preset]);
            return true;
        }

        int slider = sliderAt(mx, my);
        if (slider >= 0) {
            this.activeSlider = slider;
            updateSlider(slider, mx);
            return true;
        }

        SkyAuraConfig config = SkyAuraConfig.get();

        if (effectsToggleAt(mx, my)) {
            config.killEffectsEnabled = !config.killEffectsEnabled;
            SkyAuraConfig.save();
            return true;
        }

        if (particleMinusAt(mx, my)) {
            config.particleCount = Math.max(5, config.particleCount - 10);
            SkyAuraConfig.save();
            return true;
        }

        if (particlePlusAt(mx, my)) {
            config.particleCount = Math.min(200, config.particleCount + 10);
            SkyAuraConfig.save();
            return true;
        }

        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (this.activeSlider >= 0) {
            updateSlider(this.activeSlider, mx);
            return true;
        }

        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (this.activeSlider >= 0) {
            this.activeSlider = -1;
            SkyAuraConfig.save();
            return true;
        }

        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x99000000);

        int px = panelX();
        int py = panelY();
        int pw = panelW();
        int ph = panelH();

        context.fill(px, py, px + pw, py + ph, PANEL);
        context.fill(px, py, px + pw, py + 2, ACCENT);
        context.fill(px, py, px + 1, py + ph, BORDER);
        context.fill(px + pw - 1, py, px + pw, py + ph, BORDER);
        context.fill(px, py + ph - 1, px + pw, py + ph, BORDER);

        drawHeader(context, mouseX, mouseY);
        drawSidebar(context, mouseX, mouseY);

        if (tab == 0) {
            drawSkyTab(context, mouseX, mouseY);
        } else {
            drawEffectsTab(context, mouseX, mouseY);
        }

        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("U  •  Sky Aura 1.4"),
                px + 12,
                py + ph - 12,
                TEXT_DIM
        );
    }

    private void drawHeader(DrawContext context, int mouseX, int mouseY) {
        int px = panelX();
        int py = panelY();

        context.drawTextWithShadow(this.textRenderer, Text.literal("SKY AURA"), px + 12, py + 10, TEXT);
        context.drawTextWithShadow(this.textRenderer, Text.literal("VISUALS"), px + 12, py + 22, ACCENT);

        int closeX = px + panelW() - 26;
        int closeY = py + 10;
        boolean hover = inside(mouseX, mouseY, closeX, closeY, 16, 16);
        context.fill(closeX, closeY, closeX + 16, closeY + 16, hover ? 0x33FFFFFF : 0x11FFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("×"),
                closeX + 8, closeY + 4, TEXT);
    }

    private void drawSidebar(DrawContext context, int mouseX, int mouseY) {
        int x = panelX() + 8;
        int y = panelY() + 52;

        for (int i = 0; i < 2; i++) {
            int ty = y + i * 34;
            boolean active = tab == i;
            boolean hover = inside(mouseX, mouseY, x, ty, 80, 28);

            if (active) {
                context.fill(x, ty, x + 80, ty + 28, ACCENT_SOFT);
                context.fill(x, ty, x + 2, ty + 28, ACCENT);
            } else if (hover) {
                context.fill(x, ty, x + 80, ty + 28, 0x18FFFFFF);
            }

            context.drawTextWithShadow(
                    this.textRenderer,
                    Text.translatable(i == 0 ? "skyaura.tab.sky" : "skyaura.tab.effects"),
                    x + 12, ty + 10,
                    active ? TEXT : TEXT_DIM
            );
        }

        context.fill(x, y + 76, x + 80, y + 77, BORDER);
        context.drawTextWithShadow(this.textRenderer, Text.literal("PRESETS"), x + 4, y + 88, TEXT_DIM);
        context.drawTextWithShadow(this.textRenderer, Text.literal("8 COLORS"), x + 4, y + 100, ACCENT);
    }

    private void drawSkyTab(DrawContext context, int mouseX, int mouseY) {
        int cx = contentX();
        int cy = panelY();

        context.drawTextWithShadow(this.textRenderer,
                Text.translatable("skyaura.sky.headline"), cx, cy + 42, TEXT);
        context.drawTextWithShadow(this.textRenderer,
                Text.translatable("skyaura.sky.subtitle"), cx, cy + 54, TEXT_DIM);

        for (int i = 0; i < PALETTE.length; i++) {
            int x = swatchX(i);
            int y = swatchY(i);
            int size = swatchSize();
            boolean selected = (SkyAuraConfig.get().getSkyRgb() & 0xFFFFFF) == PALETTE[i];
            boolean hover = inside(mouseX, mouseY, x, y, size, size);
            int border = selected ? TEXT : (hover ? 0xFFAAAAAA : 0xFF33333D);

            context.fill(x - 1, y - 1, x + size + 1, y + size + 1, border);
            context.fill(x, y, x + size, y + size, 0xFF000000 | PALETTE[i]);
        }

        drawSlider(context, 0, getHueTrack(), hue / 360.0f,
                Text.translatable("skyaura.config.hue", Math.round(hue)));
        drawSlider(context, 1, getSaturationTrack(), saturation,
                Text.translatable("skyaura.config.saturation", Math.round(saturation * 100)));
        drawSlider(context, 2, getBrightnessTrack(), brightness,
                Text.translatable("skyaura.config.brightness", Math.round(brightness * 100)));

        int hovered = presetAt(mouseX, mouseY);
        Text name = hovered >= 0
                ? Text.translatable(PALETTE_NAMES[hovered])
                : Text.translatable("skyaura.config.preview", String.format("#%06X", currentRgb()));

        context.drawTextWithShadow(this.textRenderer, name, cx, panelY() + panelH() - 30, TEXT_DIM);
    }

    private void drawSlider(DrawContext context, int index, int trackColor,
                            float progress, Text label) {
        int x = contentX();
        int y = sliderY(index);
        int w = contentW();

        context.drawTextWithShadow(this.textRenderer, label, x, y - 2, TEXT_DIM);
        context.fill(x, y + 11, x + w, y + 15, 0xFF25252F);
        context.fill(x, y + 11, x + w, y + 15, trackColor);

        int knob = x + Math.round(progress * w);
        context.fill(knob - 2, y + 8, knob + 2, y + 18, 0xFFFFFFFF);
    }

    private int getHueTrack() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(0.999f, hue / 360.0f)), 1.0f, 1.0f);
    }

    private int getSaturationTrack() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(0.999f, hue / 360.0f)), saturation, brightness);
    }

    private int getBrightnessTrack() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB(
                Math.max(0.0f, Math.min(0.999f, hue / 360.0f)), saturation, brightness);
    }

    private void drawEffectsTab(DrawContext context, int mouseX, int mouseY) {
        int cx = contentX();
        int cy = panelY();

        context.drawTextWithShadow(this.textRenderer,
                Text.translatable("skyaura.effects.headline"), cx, cy + 42, TEXT);
        context.drawTextWithShadow(this.textRenderer,
                Text.translatable("skyaura.effects.subtitle"), cx, cy + 54, TEXT_DIM);

        SkyAuraConfig config = SkyAuraConfig.get();

        context.drawTextWithShadow(this.textRenderer,
                Text.translatable("skyaura.config.killShort"), cx, cy + 82, TEXT);

        int tx = cx;
        int ty = cy + 86;
        context.fill(tx, ty + 12, tx + 42, ty + 24, config.killEffectsEnabled ? ACCENT : 0xFF30303A);
        int knob = config.killEffectsEnabled ? tx + 32 : tx + 12;
        context.fill(knob - 8, ty + 10, knob + 6, ty + 26, 0xFFFFFFFF);

        context.drawTextWithShadow(this.textRenderer,
                Text.translatable("skyaura.effects.amount"), cx, cy + 124, TEXT);

        int minusX = cx;
        int plusX = cx + 34;
        int by = cy + 138;
        int hoverMinus = inside(mouseX, mouseY, minusX, by, 28, 18) ? 0x33FFFFFF : 0x18FFFFFF;
        int hoverPlus = inside(mouseX, mouseY, plusX, by, 28, 18) ? 0x33FFFFFF : 0x18FFFFFF;

        context.fill(minusX, by, minusX + 28, by + 18, hoverMinus);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("-"), minusX + 14, by + 5, TEXT);

        context.fill(plusX, by, plusX + 28, by + 18, hoverPlus);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("+"), plusX + 14, by + 5, TEXT);

        context.drawTextWithShadow(this.textRenderer,
                Text.literal(String.valueOf(config.particleCount)), plusX + 40, by + 5, ACCENT);

        context.drawTextWithShadow(this.textRenderer,
                Text.translatable("skyaura.effects.note"), cx, cy + 170, TEXT_DIM);
    }

    @Override
    public void close() {
        SkyAuraConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
