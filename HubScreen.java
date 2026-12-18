package com.salo.visuals.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HubScreen extends Screen {
    private static final String[] TABS = {"Visuals", "Combat", "Movement"};
    private static final String[] EFFECTS = {"Blue Angel", "Salo"};

    private int tab = 0;
    private int centerX;

    public HubScreen() {
        super(Text.literal("Salo Visuals"));
    }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        centerX = this.width / 2;
        ModConfig cfg = ModConfig.get();

        for (int i = 0; i < TABS.length; i++) {
            final int t = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(TABS[i]), b -> {
                tab = t;
                rebuild();
            }).dimensions(centerX - 155 + i * 105, 38, 100, 20).build());
        }

        if (tab == 0) {
            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Kill effects: " + (cfg.killEffects ? "ON" : "OFF")), b -> {
                cfg.killEffects = !cfg.killEffects;
                ModConfig.save();
                ModConfig.sendKillEffects();
                rebuild();
            }).dimensions(centerX - 90, 96, 180, 20).build());

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Effect: " + EFFECTS[cfg.killEffect]), b -> {
                cfg.killEffect = (cfg.killEffect + 1) % EFFECTS.length;
                ModConfig.save();
                ModConfig.sendKillEffects();
                rebuild();
            }).dimensions(centerX - 90, 124, 180, 20).build());

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Bike visual: " + (cfg.bike ? "ON" : "OFF")), b -> {
                cfg.bike = !cfg.bike;
                ModConfig.save();
                rebuild();
            }).dimensions(centerX - 90, 152, 180, 20).build());
        } else {
            addDrawableChild(ButtonWidget.builder(Text.literal("Coming soon"), b -> {})
                .dimensions(centerX - 90, 124, 180, 20).build());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xC0101010);
        context.fill(0, 30, this.width, 64, 0x601A1A1A);
        context.fill(centerX - 155 + tab * 105, 60, centerX - 55 + tab * 105, 63, 0xFF3DA0F0);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("SALO VISUALS"), centerX, 14, 0xFF9AD1FF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
