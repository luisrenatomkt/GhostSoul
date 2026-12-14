package com.ghostsoul.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** HUD mínima: uma única linha enquanto a alma está fora. */
public class SoulRenderer {
    private final SoulController controller;

    SoulRenderer(SoulController controller) {
        this.controller = controller;
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Text e) {
        if (controller.soul == null) return;
        String text = String.format("Alma  %.1fx%s", controller.movement.speed,
                controller.serverMode ? "" : "  (local)");
        if (controller.serverMode && controller.combat && SoulTargeting.find(controller.soul) != null)
            text += "  [alvo]";
        Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(text, 4, 4, 0xAADDFF);
    }
}
