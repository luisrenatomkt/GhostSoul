package com.ghostsoul.client;

import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.world.World;

/**
 * Alma local: nunca é adicionada ao mundo, então não existe para outros jogadores.
 * É um EntityPlayer porque o HUD do Forge faz cast da entidade da câmera.
 */
public class SoulEntity extends EntityOtherPlayerMP {
    public SoulEntity(World world, EntityPlayerSP body) {
        super(world, body.getGameProfile());
        setLocationAndAngles(body.posX, body.posY, body.posZ, body.rotationYaw, body.rotationPitch);
        noClip = true;
        mirror(body);
        savePrevious();
    }

    /** O HUD continua mostrando o estado real do corpo. */
    void mirror(EntityPlayerSP body) {
        inventory = body.inventory;
        setHealth(body.getHealth());
        getFoodStats().setFoodLevel(body.getFoodStats().getFoodLevel());
    }

    void savePrevious() {
        prevPosX = lastTickPosX = posX;
        prevPosY = lastTickPosY = posY;
        prevPosZ = lastTickPosZ = posZ;
    }

    void turn(float yawDelta, float pitchDelta) {
        rotationYaw += yawDelta;
        rotationPitch = Math.max(-90F, Math.min(90F, rotationPitch + pitchDelta));
        prevRotationYaw = rotationYaw;
        prevRotationPitch = rotationPitch;
    }
}
