package com.ghostsoul.client;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.MovementInput;

/** Mantém o corpo sem comandos e informa ao servidor o estado real dele. */
final class BodyController {
    private MovementInput originalInput;
    private float yaw, pitch, health;
    double x, y, z;
    private double sentX, sentY, sentZ;
    private int ticks;

    void freeze(EntityPlayerSP p) {
        originalInput = p.movementInput;
        p.movementInput = new MovementInput();
        p.moveForward = 0;
        p.moveStrafing = 0;
        p.setJumping(false);
        p.setSprinting(false);
        p.motionX = 0;
        p.motionZ = 0;
        yaw = p.rotationYaw;
        pitch = p.rotationPitch;
        health = p.getHealth();
        x = sentX = p.posX;
        y = sentY = p.posY;
        z = sentZ = p.posZ;
        ticks = 0;
    }

    boolean disturbed(EntityPlayerSP p) {
        boolean hurt = p.hurtTime > 0 || p.getHealth() < health;
        health = p.getHealth();
        return hurt || p.getDistanceSq(x, y, z) > 16;
    }

    /**
     * O cliente vanilla para de enviar posição quando a câmera sai do jogador.
     * Enviamos o mesmo que um jogador parado enviaria.
     */
    void sync(EntityPlayerSP p) {
        boolean moved = p.getDistanceSq(sentX, sentY, sentZ) > 0.0009;
        if (moved || ++ticks >= 20) {
            p.sendQueue.addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(
                    p.posX, p.getEntityBoundingBox().minY, p.posZ, p.rotationYaw, p.rotationPitch, p.onGround));
            sentX = p.posX;
            sentY = p.posY;
            sentZ = p.posZ;
            ticks = 0;
        } else {
            p.sendQueue.addToSendQueue(new C03PacketPlayer(p.onGround));
        }
    }

    void release(EntityPlayerSP p) {
        if (originalInput == null) return;
        p.movementInput = originalInput;
        originalInput = null;
        p.rotationYaw = p.prevRotationYaw = yaw;
        p.rotationPitch = p.prevRotationPitch = pitch;
    }
}
