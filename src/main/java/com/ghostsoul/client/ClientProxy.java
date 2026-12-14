package com.ghostsoul.client;

import com.ghostsoul.CommonProxy;
import com.ghostsoul.SoulNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    private SoulController controller;

    @Override
    public void init() {
        SoulKeyBindings.register();
        controller = new SoulController();
        MinecraftForge.EVENT_BUS.register(controller);
        MinecraftForge.EVENT_BUS.register(new SoulRenderer(controller));
    }

    @Override
    public void onState(final SoulNetworkHandler.State state) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            public void run() { controller.onServerState(state); }
        });
    }
}
