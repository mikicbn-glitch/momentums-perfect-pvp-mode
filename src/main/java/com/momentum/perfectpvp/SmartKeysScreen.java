package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;

/** "Tuşlar" tab: paged list of chords. Click a row to edit it, use the right button to toggle it. */
public final class SmartKeysScreen extends MenuScreen {
    private static int page;
    private int pages = 1;

    public SmartKeysScreen() {
        super(Tab.KEYS, null);
    }

    @Override
    protected void buildContent() {
        MomentumConfig c = cfg();
        List<SmartKeyBinding> list = c.smartBindings;
        int perPage = Math.max(2, contentRows() - 1);
        pages = Math.max(1, (list.size() + perPage - 1) / perPage);
        page = Math.max(0, Math.min(page, pages - 1));

        int first = page * perPage;
        int last = Math.min(list.size(), first + perPage);
        for (int i = first; i < last; i++) {
            final int index = i;
            SmartKeyBinding binding = list.get(i);
            int y = cy + (i - first) * ROW;
            String conflict = Conflicts.names(binding).isEmpty() ? "" : " (!)";
            String label = (i + 1) + ". " + KeyNames.chord(binding) + "  >  " + binding.actionLabel() + conflict;
            addRenderableWidget(Button.builder(Component.literal(shorten(label, 36)),
                    b -> go(new BindingEditScreen(index), "")).bounds(cx, y, cw - 44, 20).build());
            addRenderableWidget(Button.builder(Component.literal(onOff(binding.enabled)), b -> {
                binding.enabled = !binding.enabled;
                cfg().save();
                b.setMessage(Component.literal(onOff(binding.enabled)));
            }).bounds(cx + cw - 42, y, 42, 20).build());
        }

        int y = cy + perPage * ROW;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(cx, y, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ Yeni kombinasyon"), b -> startNew())
                .bounds(cx + 24, y, cw - 48, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page = Math.min(pages - 1, page + 1);
            rebuildWidgets();
        }).bounds(cx + cw - 22, y, 22, 20).build());
    }

    private void startNew() {
        if (cfg().smartBindings.size() >= MomentumConfig.MAX_BINDINGS) {
            notice = "En fazla " + MomentumConfig.MAX_BINDINGS + " kombinasyon";
            return;
        }
        minecraft.setScreen(new KeyCaptureScreen(new SmartKeyBinding(), picked -> {
            boolean added = MomentumsPerfectPvpModeClient.addSmartBinding(picked);
            if (added) {
                go(new BindingEditScreen(cfg().smartBindings.size() - 1), "Eklendi: eylemi seç");
            } else {
                go(new SmartKeysScreen(), "Bu kombinasyon zaten var");
            }
        }, SmartKeysScreen::new));
    }

    @Override
    protected void renderContent(GuiGraphics g) {
        if (cfg().smartBindings.isEmpty()) {
            g.drawString(font, "Henüz kombinasyon yok.", cx, cy + 4, 0xFFB9C7D8);
            g.drawString(font, "'+ Yeni kombinasyon' ile bir tuş yakala,", cx, cy + 16, 0xFFB9C7D8);
            g.drawString(font, "sonra ona bir eylem ata.", cx, cy + 28, 0xFFB9C7D8);
        }
    }

    @Override
    protected String footerText() {
        return cfg().smartBindings.size() + "/" + MomentumConfig.MAX_BINDINGS
                + " kombinasyon - sayfa " + (page + 1) + "/" + pages + " - (!) oyun tuşuyla çakışır";
    }
}
