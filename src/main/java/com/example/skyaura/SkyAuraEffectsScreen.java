package com.example.skyaura;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SkyAuraEffectsScreen extends Screen {
    private final Screen parent;

    public SkyAuraEffectsScreen(Screen parent) {
        super(Text.translatable("skyaura.effects.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        SkyAuraConfig config = SkyAuraConfig.get();
        int cx = this.width / 2;

        this.addDrawableChild(ButtonWidget.builder(killLabel(config.killEffectsEnabled), button -> {
            config.killEffectsEnabled = !config.killEffectsEnabled;
            button.setMessage(killLabel(config.killEffectsEnabled));
            SkyAuraConfig.save();
        }).dimensions(cx - 100, 56, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("-10"), button -> {
            config.particleCount = Math.max(5, config.particleCount - 10);
            SkyAuraConfig.save();
        }).dimensions(cx - 100, 92, 40, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("+10"), button -> {
            config.particleCount = Math.min(200, config.particleCount + 10);
            SkyAuraConfig.save();
        }).dimensions(cx + 60, 92, 40, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("skyaura.menu.back"),
                button -> close()
        ).dimensions(cx - 100, this.height - 28, 200, 20).build());
    }

    private Text killLabel(boolean enabled) {
        return Text.translatable("skyaura.config.kill", enabled ? "ON" : "OFF");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        SkyAuraConfig config = SkyAuraConfig.get();

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.translatable("skyaura.effects.info"),
                cx, 38, 0xAAAAAA
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.translatable("skyaura.effects.count", config.particleCount),
                cx, 98, 0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.translatable("skyaura.effects.hint"),
                cx, 132, 0xAAAAAA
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
