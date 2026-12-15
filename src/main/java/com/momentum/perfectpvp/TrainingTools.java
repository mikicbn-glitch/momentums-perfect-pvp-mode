package com.momentum.perfectpvp;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Locale;

/**
 * Training helpers: spawns tagged practice dummies through vanilla commands and keeps read-only
 * statistics about the player's own clicks. It never attacks, aims or alters entities.
 */
public final class TrainingTools {
    public static final String TAG = "momentum_dummy";
    /** Vanilla player attack reach, used only for the "in reach" readout. */
    public static final double REACH = 3.0;
    public static final String[] SCENARIOS = {
            "Tek kukla",
            "Menzil çizgisi (2-3-4)",
            "Yarım daire (3 kukla)",
            "Yan yana (4 kukla)"
    };
    public static final String[] DUMMY_TYPES = {"Kukla", "Zırh askısı"};

    private static final ArrayDeque<Integer> CLICKS = new ArrayDeque<>();
    private static int tickCounter;
    private static boolean wasAttackDown;
    private static int totalClicks;
    private static int targetClicks;
    private static double distanceSum;
    private static int maxCps;
    private static int currentCps;

    private TrainingTools() {}

    public static int totalClicks() { return totalClicks; }
    public static int targetClicks() { return targetClicks; }
    public static int currentCps() { return currentCps; }
    public static int maxCps() { return maxCps; }

    public static int accuracyPercent() {
        return totalClicks == 0 ? 0 : Math.round(targetClicks * 100f / totalClicks);
    }

    public static double averageHitDistance() {
        return targetClicks == 0 ? 0.0 : distanceSum / targetClicks;
    }

    public static void resetStats() {
        CLICKS.clear();
        totalClicks = 0;
        targetClicks = 0;
        distanceSum = 0;
        maxCps = 0;
        currentCps = 0;
    }

    public static Entity nearest(Minecraft client, int range) {
        if (client.player == null || client.level == null) return null;
        var player = client.player;
        AABB area = player.getBoundingBox().inflate(range);
        return client.level.getEntities(player, area, e -> e.isAlive() && e.isPickable())
                .stream().filter(e -> player.hasLineOfSight(e))
                .min(Comparator.comparingDouble(e -> player.distanceToSqr(e))).orElse(null);
    }

    public static void tick(Minecraft client) {
        MomentumConfig config = MomentumsPerfectPvpModeClient.getConfig();
        if (client.player == null || client.level == null || !config.trainingToolsEnabled) {
            wasAttackDown = false;
            return;
        }
        tickCounter++;
        boolean down = client.screen == null && client.options.keyAttack.isDown();
        if (down && !wasAttackDown) {
            totalClicks++;
            CLICKS.addLast(tickCounter);
            if (client.hitResult instanceof EntityHitResult hit) {
                targetClicks++;
                distanceSum += client.player.getEyePosition().distanceTo(hit.getLocation());
            }
        }
        wasAttackDown = down;
        while (!CLICKS.isEmpty() && tickCounter - CLICKS.peekFirst() >= 20) CLICKS.removeFirst();
        currentCps = CLICKS.size();
        maxCps = Math.max(maxCps, currentCps);

        if (config.trainingHud && client.screen == null && tickCounter % 2 == 0) {
            showHud(client, config);
        }
    }

    private static void showHud(Minecraft client, MomentumConfig config) {
        var player = client.player;
        Entity target;
        double distance;
        if (client.hitResult instanceof EntityHitResult hit) {
            target = hit.getEntity();
            distance = player.getEyePosition().distanceTo(hit.getLocation());
        } else {
            target = nearest(client, config.trainingRange);
            distance = target == null ? 0.0 : Math.sqrt(player.distanceToSqr(target));
        }
        if (target == null && currentCps == 0) return;
        StringBuilder text = new StringBuilder("CPS " + currentCps + " | İsabet %" + accuracyPercent());
        if (target != null) {
            text.append(String.format(Locale.ROOT, " | %.2f blok", distance));
            text.append(distance <= REACH ? " (menzilde)" : " (menzil dışı)");
        }
        player.displayClientMessage(Component.literal(text.toString()), true);
    }

    private static String nbt(MomentumConfig config) {
        StringBuilder sb = new StringBuilder("{Tags:[\"" + TAG + "\"],CustomName:\"Antrenman\",CustomNameVisible:1b");
        if (config.dummyInvulnerable) {
            sb.append(",Invulnerable:1b");
        } else {
            sb.append(",Health:1024f,attributes:[{id:\"minecraft:max_health\",base:1024.0d}]");
        }
        if (config.dummyType == 0) {
            sb.append(",Immovable:1b,hide_description:1b");
        } else {
            sb.append(",ShowArms:1b");
        }
        return sb.append("}").toString();
    }

    private static void summon(Minecraft client, String yaw, String position, MomentumConfig config) {
        String type = config.dummyType == 1 ? "minecraft:armor_stand" : "minecraft:mannequin";
        client.player.connection.sendCommand(
                "execute rotated " + yaw + " 0 run summon " + type + " " + position + " " + nbt(config));
    }

    /** Spawns the selected scenario in front of the player using vanilla /summon (needs permission). */
    public static boolean spawn(Minecraft client) {
        if (client.player == null || client.player.connection == null) return false;
        MomentumConfig config = MomentumsPerfectPvpModeClient.getConfig();
        int d = config.dummyDistance;
        switch (config.scenario) {
            case 1 -> {
                for (int dist : new int[]{2, 3, 4}) summon(client, "~", "^ ^ ^" + dist, config);
            }
            case 2 -> {
                for (int yaw : new int[]{-45, 0, 45}) summon(client, "~" + yaw, "^ ^ ^" + d, config);
            }
            case 3 -> {
                for (int side : new int[]{-3, -1, 1, 3}) summon(client, "~", "^" + side + " ^ ^" + d, config);
            }
            default -> summon(client, "~", "^ ^ ^" + d, config);
        }
        return true;
    }

    public static boolean clear(Minecraft client) {
        if (client.player == null || client.player.connection == null) return false;
        client.player.connection.sendCommand("kill @e[tag=" + TAG + "]");
        return true;
    }
}
