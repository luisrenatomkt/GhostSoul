package com.ghostsoul;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class SoulConfig {
    public static boolean enabled = true;
    public static boolean allowCombat = true;
    public static boolean allowLocalMode = true;
    public static int maxDistance = 64;
    public static int attackIntervalTicks = 10;
    public static float defaultSpeed = 0.5F;

    private SoulConfig() {}

    public static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();
        enabled = c.getBoolean("enabled", "general", enabled, "Liga o mod (no servidor vale para todos)");
        allowCombat = c.getBoolean("allowCombat", "server", allowCombat, "Permite ataques pela alma");
        maxDistance = c.getInt("maxDistance", "server", maxDistance, 8, 128, "Distancia maxima corpo-alma");
        attackIntervalTicks = c.getInt("attackIntervalTicks", "server", attackIntervalTicks, 1, 40, "Intervalo minimo entre ataques");
        allowLocalMode = c.getBoolean("allowLocalMode", "client", allowLocalMode, "Camera local em servidores sem o mod");
        defaultSpeed = c.getFloat("defaultSpeed", "client", defaultSpeed, 0.1F, 2.0F, "Velocidade inicial da alma");
        if (c.hasChanged()) c.save();
    }
}
