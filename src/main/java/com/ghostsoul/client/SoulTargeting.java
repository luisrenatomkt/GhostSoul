package com.ghostsoul.client;

import com.ghostsoul.SoulCombat;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

/** Raycast a partir da alma. Só escolhe o alvo; o dano é decidido pelo servidor. */
final class SoulTargeting {
    private SoulTargeting() {}

    static EntityPlayer find(SoulEntity soul) {
        Minecraft mc = Minecraft.getMinecraft();
        Vec3 eye = soul.getPositionEyes(1.0F);
        Vec3 d = SoulCombat.look(soul.rotationYaw, soul.rotationPitch);
        Vec3 end = eye.addVector(d.xCoord * SoulCombat.REACH, d.yCoord * SoulCombat.REACH, d.zCoord * SoulCombat.REACH);
        MovingObjectPosition wall = mc.theWorld.rayTraceBlocks(eye, end);
        double best = wall == null ? SoulCombat.REACH : eye.distanceTo(wall.hitVec);
        EntityPlayer target = null;
        for (EntityPlayer p : mc.theWorld.playerEntities) {
            if (p == mc.thePlayer || !p.isEntityAlive() || p.isSpectator()) continue;
            MovingObjectPosition hit = p.getEntityBoundingBox().expand(0.1, 0.1, 0.1).calculateIntercept(eye, end);
            if (hit != null && eye.distanceTo(hit.hitVec) <= best) {
                best = eye.distanceTo(hit.hitVec);
                target = p;
            }
        }
        return target;
    }
}
