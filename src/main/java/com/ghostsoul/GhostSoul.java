package com.ghostsoul;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;

@Mod(modid = GhostSoul.MODID, name = "Ghost Soul", version = GhostSoul.VERSION, acceptedMinecraftVersions = "[1.8.9]")
public class GhostSoul {
    public static final String MODID = "ghostsoul";
    public static final String VERSION = "1.0";

    @SidedProxy(clientSide = "com.ghostsoul.client.ClientProxy", serverSide = "com.ghostsoul.CommonProxy")
    public static CommonProxy proxy;

    /** No cliente: indica se o servidor atual também tem o mod. */
    public static volatile boolean serverHasMod;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SoulConfig.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        SoulNetworkHandler.register();
        MinecraftForge.EVENT_BUS.register(new SoulStateManager());
        proxy.init();
    }

    @Mod.EventHandler
    public void stopping(FMLServerStoppingEvent event) {
        SoulStateManager.clear();
    }

    /** Aceita conexões com e sem o mod; só exige a mesma versão quando os dois têm. */
    @NetworkCheckHandler
    public boolean checkRemote(Map<String, String> mods, Side remote) {
        String version = mods.get(MODID);
        if (remote == Side.SERVER) serverHasMod = VERSION.equals(version);
        return version == null || VERSION.equals(version);
    }
}
