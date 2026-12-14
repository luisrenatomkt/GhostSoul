package com.ghostsoul;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

/** Validação e aplicação de ataques, somente no servidor. */
public final class SoulCombat {
    public static final double REACH = 3.0;
    private static final double EYE = 1.62;

    private SoulCombat() {}

    public static Vec3 look(float yaw, float pitch) {
        float y = -yaw * 0.017453292F - (float) Math.PI;
        float p = -pitch * 0.017453292F;
        float h = -MathHelper.cos(p);
        return new Vec3(MathHelper.sin(y) * h, MathHelper.sin(p), MathHelper.cos(y) * h);
    }

    static void attack(EntityPlayerMP p, int targetId) {
        SoulStateManager.Session s = SoulStateManager.get(p);
        if (s == null || !SoulConfig.allowCombat || !p.isEntityAlive()) return;
        int now = MinecraftServer.getServer().getTickCounter();
        if (now - s.lastAttack < SoulConfig.attackIntervalTicks) return;

        Entity target = p.worldObj.getEntityByID(targetId);
        if (!(target instanceof EntityPlayer) || target == p || !target.isEntityAlive()) return;

        Vec3 eye = new Vec3(s.x, s.y + EYE, s.z);
        Vec3 dir = look(s.yaw, s.pitch);
        Vec3 end = eye.addVector(dir.xCoord * (REACH + 0.25), dir.yCoord * (REACH + 0.25), dir.zCoord * (REACH + 0.25));
        AxisAlignedBB box = target.getEntityBoundingBox().expand(0.3, 0.3, 0.3);
        Vec3 hit = eye;
        if (!box.isVecInside(eye)) {
            MovingObjectPosition mop = box.calculateIntercept(eye, end);
            if (mop == null) return;
            hit = mop.hitVec;
        }
        if (p.worldObj.rayTraceBlocks(eye, hit) != null) return; // sem ataque através de paredes

        s.lastAttack = now;
        // Ataque vanilla (arma, encantamentos, armadura, PvP, times). A posição é trocada
        // só durante a chamada para que o knockback parta da direção da alma.
        double x = p.posX, y = p.posY, z = p.posZ;
        float yaw = p.rotationYaw;
        s.attacking = true;
        try {
            p.posX = s.x; p.posY = s.y; p.posZ = s.z;
            p.rotationYaw = s.yaw;
            p.attackTargetEntityWithCurrentItem(target);
        } finally {
            p.posX = x; p.posY = y; p.posZ = z;
            p.rotationYaw = yaw;
            s.attacking = false;
        }
    }
}
