package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** "Genel" tab: master switches, defaults and resets. Opened with the menu key (Right Shift). */
public final class MomentumSettingsScreen extends MenuScreen {
    public MomentumSettingsScreen() {
        super(Tab.GENERAL, null);
    }

    @Override
    protected void buildContent() {
        MomentumConfig c = cfg();

        button(0, 0, 2, "Akıllı tuşlar: " + onOff(c.smartKeysEnabled), b -> {
            MomentumsPerfectPvpModeClient.setSmartKeysEnabled(!MomentumsPerfectPvpModeClient.isSmartKeysEnabled());
            b.setMessage(Component.literal("Akıllı tuşlar: " + onOff(cfg().smartKeysEnabled)));
        });
        button(0, 1, 2, "Antrenman: " + onOff(c.trainingToolsEnabled), b -> {
            MomentumsPerfectPvpModeClient.setTrainingToolsEnabled(!MomentumsPerfectPvpModeClient.isTrainingToolsEnabled());
            b.setMessage(Component.literal("Antrenman: " + onOff(cfg().trainingToolsEnabled)));
        });

        stepper(1, "Makro adım gecikmesi: " + c.defaultStepTicks + " tick",
                () -> MomentumsPerfectPvpModeClient.setDefaultStepTicks(cfg().defaultStepTicks - 1),
                () -> MomentumsPerfectPvpModeClient.setDefaultStepTicks(cfg().defaultStepTicks + 1));
        stepper(2, "Antrenman menzili: " + c.trainingRange + " blok",
                () -> MomentumsPerfectPvpModeClient.setTrainingRange(cfg().trainingRange - 1),
                () -> MomentumsPerfectPvpModeClient.setTrainingRange(cfg().trainingRange + 1));

        button(3, 0, 2, "Tuşları sıfırla", b -> {
            if (confirm("keys")) {
                cfg().resetKeys();
                notice = "Tüm tuş kombinasyonları silindi";
                rebuildWidgets();
            } else {
                b.setMessage(Component.literal("Emin misin? Tekrar bas"));
            }
        });
        button(3, 1, 2, "Makroları sıfırla", b -> {
            if (confirm("macros")) {
                MacroEngine.getInstance().cancel();
                cfg().resetMacros();
                notice = "Tüm makrolar silindi";
                rebuildWidgets();
            } else {
                b.setMessage(Component.literal("Emin misin? Tekrar bas"));
            }
        });
        button(4, 0, 1, "Her şeyi sıfırla", b -> {
            if (confirm("all")) {
                MacroEngine.getInstance().cancel();
                cfg().resetAll();
                notice = "Tüm ayarlar sıfırlandı";
                rebuildWidgets();
            } else {
                b.setMessage(Component.literal("Emin misin? Tekrar bas"));
            }
        });
    }

    @Override
    protected void renderContent(GuiGraphics g) {
        int y = cy + 5 * ROW + 2;
        g.drawString(font, "Menü tuşu: Sağ Shift (Kontroller'den değişir)", cx, y, 0xFFB9C7D8);
        g.drawString(font, "Ayarlar otomatik kaydedilir.", cx, y + 11, 0xFFB9C7D8);
    }
}
