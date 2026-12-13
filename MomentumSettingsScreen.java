package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class MomentumSettingsScreen extends Screen {
    private static final int PANEL_WIDTH = 330;

    private final String notice;
    public MomentumSettingsScreen() { this(""); }
    public MomentumSettingsScreen(String notice) {
        super(Component.literal("momentum's perfect pvp mode"));
        this.notice = notice == null ? "" : notice;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = this.height / 2 - 135;

        addRenderableWidget(Button.builder(smartKeysLabel(), button -> {
            MomentumsPerfectPvpModeClient.setSmartKeysEnabled(
                    !MomentumsPerfectPvpModeClient.isSmartKeysEnabled());
            button.setMessage(smartKeysLabel());
        }).bounds(left + 15, top + 28, PANEL_WIDTH - 30, 20).build());

        addRenderableWidget(Button.builder(trainingLabel(), button -> {
            MomentumsPerfectPvpModeClient.setTrainingToolsEnabled(
                    !MomentumsPerfectPvpModeClient.isTrainingToolsEnabled());
            button.setMessage(trainingLabel());
        }).bounds(left + 15, top + 54, PANEL_WIDTH - 30, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Örnek kombinasyon ekle (K + Sağ tık)"), button -> {
            boolean added = MomentumsPerfectPvpModeClient.addSmartBinding(new SmartKeyBinding(
                    "Hotbar 1", GLFW.GLFW_KEY_K, GLFW.GLFW_MOUSE_BUTTON_RIGHT,
                    SmartKeyBinding.Action.SELECT_HOTBAR_SLOT, 0));
            button.setMessage(Component.literal(added ? "Kombinasyon eklendi" : "Zaten kayıtlı / sınır dolu"));
        }).bounds(left + 15, top + 80, PANEL_WIDTH - 30, 20).build());

        addRenderableWidget(Button.builder(bindingCountLabel(), button -> {
            MomentumsPerfectPvpModeClient.removeLastSmartBinding();
            button.setMessage(bindingCountLabel());
        }).bounds(left + 15, top + 106, PANEL_WIDTH - 30, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Makro varsayılan gecikmesi: −"), button -> {
            MomentumsPerfectPvpModeClient.setDefaultStepTicks(
                    MomentumsPerfectPvpModeClient.getDefaultStepTicks() - 1);
            button.setMessage(tickLabel());
        }).bounds(left + 15, top + 132, 205, 20).build());

        addRenderableWidget(Button.builder(tickLabel(), button -> {
            MomentumsPerfectPvpModeClient.setDefaultStepTicks(
                    MomentumsPerfectPvpModeClient.getDefaultStepTicks() + 1);
            button.setMessage(tickLabel());
        }).bounds(left + 225, top + 132, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Antrenman mesafesi: −"), button -> {
            MomentumsPerfectPvpModeClient.setTrainingRange(
                    MomentumsPerfectPvpModeClient.getTrainingRange() - 1);
            button.setMessage(rangeLabel());
        }).bounds(left + 15, top + 158, 205, 20).build());

        addRenderableWidget(Button.builder(rangeLabel(), button -> {
            MomentumsPerfectPvpModeClient.setTrainingRange(
                    MomentumsPerfectPvpModeClient.getTrainingRange() + 1);
            button.setMessage(rangeLabel());
        }).bounds(left + 225, top + 158, 90, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Tuş yakala / kombinasyon ekle"), button ->
                minecraft.setScreen(new KeyCaptureScreen()))
                .bounds(left + 15, top + 184, PANEL_WIDTH - 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Makro düzenleyici"), button ->
                minecraft.setScreen(new MacroEditorScreen()))
                .bounds(left + 15, top + 210, PANEL_WIDTH - 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Antrenman hedef göstergesi"), button -> {
            if (MomentumsPerfectPvpModeClient.isTrainingToolsEnabled()) minecraft.setScreen(new TrainingScreen());
            else button.setMessage(Component.literal("Önce antrenman araçlarını aç"));
        }).bounds(left + 15, top + 236, PANEL_WIDTH - 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Kapat"), button -> onClose())
                .bounds(left + 15, top + 262, PANEL_WIDTH - 30, 20).build());
    }

    private static Component smartKeysLabel() {
        return Component.literal("Akıllı tuş sistemi: " +
                (MomentumsPerfectPvpModeClient.isSmartKeysEnabled() ? "Açık" : "Kapalı"));
    }

    private static Component bindingCountLabel() {
        return Component.literal("Kayıtlı kombinasyon: " +
                MomentumsPerfectPvpModeClient.getConfig().smartBindings.size() + " (sonuncuyu sil)");
    }

    private static Component trainingLabel() {
        return Component.literal("Antrenman araçları: " +
                (MomentumsPerfectPvpModeClient.isTrainingToolsEnabled() ? "Açık" : "Kapalı"));
    }

    private static Component tickLabel() {
        int ticks = MomentumsPerfectPvpModeClient.getDefaultStepTicks();
        return Component.literal(ticks + " tick");
    }

    private static Component rangeLabel() {
        return Component.literal(MomentumsPerfectPvpModeClient.getTrainingRange() + " blok");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = this.height / 2 - 135;
        graphics.fill(left, top, left + PANEL_WIDTH, top + 296, 0xE91A1D27);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, top + 9, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.literal("Ayarlar otomatik kaydedilir"),
                this.width / 2, top + 284, 0xFFB9C7D8);
        if (!notice.isBlank()) graphics.drawCenteredString(this.font, Component.literal(notice), this.width / 2, top + 24, 0xFFFFD080);
        super.render(graphics, mouseX, mouseY, delta);
    }
}
