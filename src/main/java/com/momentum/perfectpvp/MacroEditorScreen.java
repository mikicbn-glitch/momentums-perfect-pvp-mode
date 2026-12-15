package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;

/** "Makro" tab: list of named macros. Click a row to edit it; "Başlat" runs it. */
public final class MacroEditorScreen extends MenuScreen {
    private static int page;
    private int pages = 1;

    public MacroEditorScreen() {
        super(Tab.MACROS, null);
    }

    @Override
    protected void buildContent() {
        MomentumConfig c = cfg();
        List<MacroPreset> list = c.macros;
        int perPage = Math.max(2, contentRows() - 1);
        pages = Math.max(1, (list.size() + perPage - 1) / perPage);
        page = Math.max(0, Math.min(page, pages - 1));

        int first = page * perPage;
        int last = Math.min(list.size(), first + perPage);
        for (int i = first; i < last; i++) {
            final int index = i;
            MacroPreset macro = list.get(i);
            int y = cy + (i - first) * ROW;
            String label = (i + 1) + ". " + macro.name + " (" + macro.steps.size() + " adım)";
            addRenderableWidget(Button.builder(Component.literal(shorten(label, 34)),
                    b -> go(new MacroStepsScreen(index), "")).bounds(cx, y, cw - 54, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Başlat"), b -> {
                minecraft.setScreen(null);
                MacroEngine.getInstance().start(macro);
            }).bounds(cx + cw - 52, y, 52, 20).build());
        }

        int y = cy + perPage * ROW;
        int middle = (cw - 52 - 2) / 2;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(cx, y, 22, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+ Yeni makro"), b -> createMacro())
                .bounds(cx + 24, y, middle, 20).build());
        addRenderableWidget(Button.builder(Component.literal("İçe aktar"), b -> {
            int count = MacroIO.importAll(cfg());
            notice = count + " makro içe aktarıldı (" + MacroIO.folderName() + ")";
            rebuildWidgets();
        }).bounds(cx + 26 + middle, y, middle, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page = Math.min(pages - 1, page + 1);
            rebuildWidgets();
        }).bounds(cx + cw - 22, y, 22, 20).build());
    }

    private void createMacro() {
        MomentumConfig c = cfg();
        if (c.macros.size() >= MomentumConfig.MAX_MACROS) {
            notice = "En fazla " + MomentumConfig.MAX_MACROS + " makro";
            rebuildWidgets();
            return;
        }
        MacroPreset preset = new MacroPreset();
        preset.name = MacroIO.uniqueName(c, "Makro");
        c.macros.add(preset);
        c.save();
        go(new MacroStepsScreen(c.macros.size() - 1), "Yeni makro oluşturuldu");
    }

    @Override
    protected void renderContent(GuiGraphics g) {
        if (cfg().macros.isEmpty()) {
            g.drawString(font, "Henüz makro yok. '+ Yeni makro' ile oluştur.", cx, cy + 4, 0xFFB9C7D8);
            g.drawString(font, "Makrolar yalnızca eşya seçer/kullanır;", cx, cy + 20, 0xFFFFD080);
            g.drawString(font, "saldırı yapmaz.", cx, cy + 31, 0xFFFFD080);
        }
    }

    @Override
    protected String footerText() {
        return cfg().macros.size() + "/" + MomentumConfig.MAX_MACROS + " makro - sayfa " + (page + 1) + "/" + pages;
    }
}
