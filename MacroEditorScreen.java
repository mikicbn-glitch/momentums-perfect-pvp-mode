package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;

/** Small in-game macro editor with persistent step list and safe start/cancel. */
public final class MacroEditorScreen extends Screen {
    private int selected;
    public MacroEditorScreen() { super(Component.literal("Macro Editor")); }

    @Override protected void init() {
        MomentumConfig config = MomentumsPerfectPvpModeClient.getConfig();
        if (config.macros.isEmpty()) {
            config.macros.add(new MacroPreset("Antrenman makrosu", new ArrayList<>()));
            config.save();
        }
        MacroPreset macro = config.macros.get(0);
        int x = width / 2 - 145, y = height / 2 - 92;
        addRenderableWidget(Button.builder(Component.literal("Adım ekle: " + actionName(nextAction())), b -> {
            if (macro.steps.size() < 128) {
                macro.steps.add(new MacroStep(nextAction(), MomentumsPerfectPvpModeClient.getDefaultStepTicks(), 0));
                config.save();
            }
            rebuildWidgets();
        }).bounds(x, y, 290, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Seçili adımın türünü değiştir"), b -> {
            if (!macro.steps.isEmpty()) {
                MacroStep step = macro.steps.get(Math.min(selected, macro.steps.size()-1));
                step.action = MacroStep.Action.values()[(step.action.ordinal()+1)%MacroStep.Action.values().length];
                config.save(); rebuildWidgets();
            }
        }).bounds(x, y+25, 290, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Gecikme +1 tick"), b -> changeDelay(macro, 1)).bounds(x, y+50, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Gecikme -1 tick"), b -> changeDelay(macro, -1)).bounds(x+148, y+50, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Hotbar yuvası değiştir"), b -> {
            if (!macro.steps.isEmpty()) {
                MacroStep step = macro.steps.get(Math.min(selected, macro.steps.size()-1));
                step.hotbarSlot = (step.hotbarSlot+1)%9; config.save(); rebuildWidgets();
            }
        }).bounds(x, y+75, 290, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Son adımı sil"), b -> {
            if (!macro.steps.isEmpty()) { macro.steps.remove(macro.steps.size()-1); selected=Math.max(0,macro.steps.size()-1); config.save(); rebuildWidgets(); }
        }).bounds(x, y+100, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Makroyu başlat"), b -> {
            if (!macro.steps.isEmpty()) { minecraft.setScreen(null); MacroEngine.getInstance().start(macro.steps); }
        }).bounds(x+148, y+100, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Adımı yukarı taşı"), b -> moveStep(macro, -1)).bounds(x, y+125, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Adımı aşağı taşı"), b -> moveStep(macro, 1)).bounds(x+148, y+125, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Makroyu iptal et"), b -> MacroEngine.getInstance().cancel()).bounds(x, y+150, 142, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Kapat"), b -> onClose()).bounds(x+148, y+150, 142, 20).build());
    }

    private MacroStep.Action nextAction() {
        var macros = MomentumsPerfectPvpModeClient.getConfig().macros;
        if (macros.isEmpty() || macros.get(0).steps.isEmpty()) return MacroStep.Action.SELECT_HOTBAR_SLOT;
        return MacroStep.Action.values()[(macros.get(0).steps.get(macros.get(0).steps.size()-1).action.ordinal()+1)%3];
    }
    private static String actionName(MacroStep.Action action) {
        return switch (action) { case WAIT -> "Bekle"; case SELECT_HOTBAR_SLOT -> "Hotbar seç"; case USE_MAIN_HAND -> "Ana eli kullan"; };
    }
    private void moveStep(MacroPreset macro, int direction) {
        if (macro.steps.isEmpty()) return;
        int from=Math.min(selected,macro.steps.size()-1), to=from+direction;
        if(to<0||to>=macro.steps.size()) return;
        var item=macro.steps.remove(from); macro.steps.add(to,item); selected=to;
        MomentumsPerfectPvpModeClient.getConfig().save(); rebuildWidgets();
    }
    private void changeDelay(MacroPreset macro, int amount) {
        if (!macro.steps.isEmpty()) { MacroStep step=macro.steps.get(Math.min(selected,macro.steps.size()-1)); step.delayTicks=Math.max(0,Math.min(1200,step.delayTicks+amount)); MomentumsPerfectPvpModeClient.getConfig().save(); rebuildWidgets(); }
    }
    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        renderBackground(g,mx,my,delta);
        int x=width/2-155, y=height/2-118;
        g.fill(x,y,x+310,y+275,0xE91A1D27);
        g.drawCenteredString(font,title,width/2,y+8,0xFFFFFFFF);
        var macros=MomentumsPerfectPvpModeClient.getConfig().macros;
        if (!macros.isEmpty()) {
            var steps=macros.get(0).steps;
            g.drawString(font,"Adım sayısı: "+steps.size()+" / 128",x+12,y+34,0xFFB9C7D8);
            int lineY=y+50;
            for(int i=0;i<Math.min(steps.size(),5);i++) {
                MacroStep s=steps.get(i);
                g.drawString(font,(i==selected?"> ":"  ")+(i+1)+". "+actionName(s.action)+" | "+s.delayTicks+" tick | yuva "+(s.hotbarSlot+1),x+12,lineY,0xFFFFFFFF);
                lineY+=12;
            }
            g.drawString(font,"Fare tekerleği: adım seç",x+12,y+116,0xFFB9C7D8);
        }
        g.drawString(font,"Makro yalnızca eşya seçer/kullanır; saldırı yapmaz.",x+12,y+257,0xFFFFD080);
        super.render(g,mx,my,delta);
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical) {
        var steps=MomentumsPerfectPvpModeClient.getConfig().macros.get(0).steps;
        if(!steps.isEmpty()) selected=Math.max(0,Math.min(steps.size()-1,selected+(vertical<0?1:-1)));
        return true;
    }
}
