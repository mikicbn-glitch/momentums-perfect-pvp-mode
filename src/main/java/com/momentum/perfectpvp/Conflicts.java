package com.momentum.perfectpvp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Finds vanilla Minecraft controls that use the same key or mouse button as a chord. */
public final class Conflicts {
    private Conflicts() {}

    private static void add(List<KeyMapping> list, KeyMapping... mappings) {
        for (KeyMapping mapping : mappings) if (mapping != null) list.add(mapping);
    }

    private static List<KeyMapping> vanilla(Options o) {
        List<KeyMapping> list = new ArrayList<>();
        add(list, o.keyUp, o.keyLeft, o.keyDown, o.keyRight, o.keyJump, o.keyShift, o.keySprint,
                o.keyInventory, o.keySwapOffhand, o.keyDrop, o.keyUse, o.keyAttack, o.keyPickItem,
                o.keyChat, o.keyCommand, o.keyPlayerList);
        add(list, o.keyHotbarSlots);
        return list;
    }

    /** Display names of vanilla controls that share the chord's key or mouse button. */
    public static List<String> names(SmartKeyBinding binding) {
        List<String> names = new ArrayList<>();
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.options == null || binding == null) return names;
        String keyName = binding.keyCode >= 32
                ? InputConstants.Type.KEYSYM.getOrCreate(binding.keyCode).getName() : null;
        String mouseName = binding.mouseButton >= 0
                ? InputConstants.Type.MOUSE.getOrCreate(binding.mouseButton).getName() : null;
        for (KeyMapping mapping : vanilla(client.options)) {
            if (mapping.isUnbound()) continue;
            String bound = mapping.saveString();
            if (bound.equals(keyName) || bound.equals(mouseName)) {
                names.add(Component.translatable(mapping.getName()).getString());
            }
        }
        return names;
    }
}
