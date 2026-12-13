package com.momentum.perfectpvp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** Read-only live range/target inspector for practice; it never attacks or alters entities. */
public final class TrainingScreen extends Screen {
    public TrainingScreen() { super(Component.literal("Antrenman hedef göstergesi")); }
    @Override public void render(GuiGraphics g,int mx,int my,float delta) {
        renderBackground(g,mx,my,delta);
        int range=MomentumsPerfectPvpModeClient.getTrainingRange();
        g.fill(width/2-145,height/2-65,width/2+145,height/2+65,0xE91A1D27);
        g.drawCenteredString(font,title,width/2,height/2-52,0xFFFFFFFF);
        g.drawCenteredString(font,"Menzil: "+range+" blok",width/2,height/2-30,0xFFB9C7D8);
        Entity target=findTarget();
        if(target==null) g.drawCenteredString(font,"Menzilde uygun hedef yok.",width/2,height/2-5,0xFFFFD080);
        else {
            double distance=Math.sqrt(target.distanceToSqr(minecraft.player));
            g.drawCenteredString(font,"Hedef: "+target.getName().getString(),width/2,height/2-5,0xFFFFFFFF);
            g.drawCenteredString(font,String.format(java.util.Locale.ROOT,"Mesafe: %.2f blok",distance),width/2,height/2+13,0xFFB9C7D8);
        }
        g.drawCenteredString(font,"Salt okunur antrenman aracı — saldırı yapmaz.",width/2,height/2+43,0xFFFFD080);
        super.render(g,mx,my,delta);
    }
    private Entity findTarget() {
        if(minecraft==null||minecraft.player==null||minecraft.level==null) return null;
        var player=minecraft.player;
        AABB area=player.getBoundingBox().inflate(MomentumsPerfectPvpModeClient.getTrainingRange());
        return minecraft.level.getEntities(player,area,e->e.isAlive() && e.isPickable())
                .stream().filter(e->player.hasLineOfSight(e))
                .min(Comparator.comparingDouble(e -> player.distanceToSqr(e))).orElse(null);
    }
}
