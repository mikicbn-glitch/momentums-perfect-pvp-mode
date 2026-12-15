package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.Locale;

/** "Antrenman" tab: practice dummy scenarios, display options and live click statistics. */
public final class TrainingScreen extends MenuScreen {
    public TrainingScreen() {
        super(Tab.TRAINING, null);
    }

    @Override
    protected void buildContent() {
        MomentumConfig c = cfg();
        if (!c.trainingToolsEnabled) {
            button(0, 0, 1, "Antrenman araçlarını aç", b -> {
                MomentumsPerfectPvpModeClient.setTrainingToolsEnabled(true);
                rebuildWidgets();
            });
            return;
        }

        button(0, 0, 1, "Senaryo: " + TrainingTools.SCENARIOS[c.scenario] + "  (değiştir)", b -> {
            c.scenario = (c.scenario + 1) % TrainingTools.SCENARIOS.length;
            c.save();
            rebuildWidgets();
        });
        stepper(1, "Kukla mesafesi: " + c.dummyDistance + " blok",
                () -> { c.dummyDistance--; c.save(); },
                () -> { c.dummyDistance++; c.save(); });
        button(2, 0, 2, "Tür: " + TrainingTools.DUMMY_TYPES[c.dummyType], b -> {
            c.dummyType = (c.dummyType + 1) % TrainingTools.DUMMY_TYPES.length;
            c.save();
            rebuildWidgets();
        });
        button(2, 1, 2, c.dummyInvulnerable ? "Hasar: almaz" : "Hasar: alır", b -> {
            c.dummyInvulnerable = !c.dummyInvulnerable;
            c.save();
            rebuildWidgets();
        });
        button(3, 0, 2, "Kukla oluştur", b -> {
            if (TrainingTools.spawn(minecraft)) {
                notice = "Komut gönderildi (izin gerekir)";
                minecraft.setScreen(null);
            } else {
                notice = "Önce bir dünyaya gir";
                rebuildWidgets();
            }
        });
        button(3, 1, 2, "Kuklaları temizle", b -> {
            notice = TrainingTools.clear(minecraft) ? "Temizleme komutu gönderildi" : "Önce bir dünyaya gir";
            rebuildWidgets();
        });
        button(4, 0, 2, "Bilgi çubuğu: " + onOff(c.trainingHud), b -> {
            c.trainingHud = !c.trainingHud;
            c.save();
            b.setMessage(Component.literal("Bilgi çubuğu: " + onOff(c.trainingHud)));
        });
        button(4, 1, 2, "İstatistiği sıfırla", b -> {
            TrainingTools.resetStats();
            notice = "İstatistik sıfırlandı";
        });
    }

    @Override
    protected void renderContent(GuiGraphics g) {
        if (!cfg().trainingToolsEnabled) {
            g.drawString(font, "Antrenman araçları kapalı.", cx, cy + 28, 0xFFB9C7D8);
            return;
        }
        int y = cy + 5 * ROW + 2;
        g.drawString(font, "Tıklama " + TrainingTools.totalClicks() + " | isabet %" + TrainingTools.accuracyPercent()
                + " | CPS " + TrainingTools.currentCps() + " (en yüksek " + TrainingTools.maxCps() + ")",
                cx, y, 0xFFFFFFFF);

        String line = "Menzilde hedef yok.";
        if (minecraft != null && minecraft.player != null) {
            Entity target = TrainingTools.nearest(minecraft, cfg().trainingRange);
            if (target != null) {
                double distance = Math.sqrt(target.distanceToSqr(minecraft.player));
                line = String.format(Locale.ROOT, "Hedef: %s - %.2f blok",
                        shorten(target.getName().getString(), 18), distance);
            }
        }
        g.drawString(font, line, cx, y + 11, 0xFFB9C7D8);
    }

    @Override
    protected String footerText() {
        return "Salt okunur araçlar; saldırı yapmaz.";
    }
}
