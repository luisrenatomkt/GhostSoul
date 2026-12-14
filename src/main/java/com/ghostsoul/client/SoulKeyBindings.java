package com.ghostsoul.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;

public final class SoulKeyBindings {
    public static final KeyBinding TOGGLE = key("toggle");
    public static final KeyBinding RETURN = key("return");
    public static final KeyBinding FASTER = key("faster");
    public static final KeyBinding SLOWER = key("slower");

    private SoulKeyBindings() {}

    private static KeyBinding key(String name) {
        return new KeyBinding("key.ghostsoul." + name, Keyboard.KEY_NONE, "key.categories.ghostsoul");
    }

    static void register() {
        for (KeyBinding k : new KeyBinding[]{TOGGLE, RETURN, FASTER, SLOWER}) ClientRegistry.registerKeyBinding(k);
    }
}
