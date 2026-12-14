package com.ghostsoul.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.MouseHelper;

/** Move a câmera para a alma e redireciona o mouse, sem girar o corpo. */
final class SoulCamera {
    private final Minecraft mc = Minecraft.getMinecraft();
    private MouseHelper original;

    void attach(final SoulEntity soul) {
        original = mc.mouseHelper;
        mc.mouseHelper = new MouseHelper() {
            @Override
            public void mouseXYChange() {
                super.mouseXYChange();
                float s = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
                float factor = s * s * s * 8.0F * 0.15F;
                int invert = mc.gameSettings.invertMouse ? -1 : 1;
                soul.turn(deltaX * factor, -deltaY * factor * invert);
                deltaX = 0;
                deltaY = 0;
            }
        };
        mc.setRenderViewEntity(soul);
    }

    void detach() {
        if (original != null) mc.mouseHelper = original;
        original = null;
        if (mc.thePlayer != null) mc.setRenderViewEntity(mc.thePlayer);
    }
}
