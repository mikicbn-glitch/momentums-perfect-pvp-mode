package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Captures one keyboard key plus currently held modifier keys and optional mouse button. */
public final class KeyCaptureScreen extends Screen {
    public KeyCaptureScreen() { super(Component.literal("Tuş kombinasyonu kaydet")); }
    @Override public void render(GuiGraphics g,int mx,int my,float delta) {
        renderBackground(g,mx,my,delta);
        g.drawCenteredString(font,"Bir klavye tuşuna bas. İptal: ESC",width/2,height/2-18,0xFFFFFFFF);
        g.drawCenteredString(font,"Shift / Ctrl / Alt tuşlarını birlikte tutabilirsin.",width/2,height/2+2,0xFFB9C7D8);
        super.render(g,mx,my,delta);
    }
    @Override public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        int modifiers = event.modifiers();
        if(keyCode==GLFW.GLFW_KEY_ESCAPE){onClose();return true;}
        if(keyCode==GLFW.GLFW_KEY_LEFT_SHIFT||keyCode==GLFW.GLFW_KEY_RIGHT_SHIFT||keyCode==GLFW.GLFW_KEY_LEFT_CONTROL||keyCode==GLFW.GLFW_KEY_RIGHT_CONTROL||keyCode==GLFW.GLFW_KEY_LEFT_ALT||keyCode==GLFW.GLFW_KEY_RIGHT_ALT) return true;
        int mask=0;
        if((modifiers & GLFW.GLFW_MOD_SHIFT)!=0) mask|=GLFW.GLFW_MOD_SHIFT;
        if((modifiers & GLFW.GLFW_MOD_CONTROL)!=0) mask|=GLFW.GLFW_MOD_CONTROL;
        if((modifiers & GLFW.GLFW_MOD_ALT)!=0) mask|=GLFW.GLFW_MOD_ALT;
        boolean added=MomentumsPerfectPvpModeClient.addSmartBinding(new SmartKeyBinding("Kullanıcı kombinasyonu",keyCode,-1,mask,SmartKeyBinding.Action.SELECT_HOTBAR_SLOT,0));
        if(minecraft!=null) minecraft.setScreen(new MomentumSettingsScreen(added?"Kombinasyon kaydedildi":"Tuş çakışıyor veya sınır dolu"));
        return true;
    }
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int button = event.button();
        if(button>=0 && button<=7) {
            boolean added=MomentumsPerfectPvpModeClient.addSmartBinding(new SmartKeyBinding("Fare kombinasyonu",GLFW.GLFW_KEY_K,button,0,SmartKeyBinding.Action.SELECT_HOTBAR_SLOT,0));
            if(minecraft!=null) minecraft.setScreen(new MomentumSettingsScreen(added?"K + fare kombinasyonu kaydedildi":"Kombinasyon zaten var / sınır dolu"));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
