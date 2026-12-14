package com.ghostsoul.client;

import com.ghostsoul.SoulConfig;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

/** Voo livre com aceleração suave e sem colisão. */
final class SoulMovement {
    private double vx, vy, vz;
    float speed = SoulConfig.defaultSpeed;

    void changeSpeed(float delta) {
        speed = Math.max(0.1F, Math.min(2.0F, speed + delta));
    }

    void reset() {
        vx = vy = vz = 0;
    }

    private static int axis(KeyBinding positive, KeyBinding negative) {
        return (positive.isKeyDown() ? 1 : 0) - (negative.isKeyDown() ? 1 : 0);
    }

    void tick(SoulEntity soul, GameSettings keys, double ox, double oy, double oz, double max) {
        soul.savePrevious();
        double forward = axis(keys.keyBindForward, keys.keyBindBack);
        double strafe = axis(keys.keyBindLeft, keys.keyBindRight);
        double up = axis(keys.keyBindJump, keys.keyBindSneak);
        double length = Math.max(1, Math.sqrt(forward * forward + strafe * strafe));
        double yaw = Math.toRadians(soul.rotationYaw);
        double tx = (strafe * Math.cos(yaw) - forward * Math.sin(yaw)) / length * speed;
        double tz = (forward * Math.cos(yaw) + strafe * Math.sin(yaw)) / length * speed;

        vx += (tx - vx) * 0.5;
        vy += (up * speed - vy) * 0.5;
        vz += (tz - vz) * 0.5;

        double x = soul.posX + vx, y = soul.posY + vy, z = soul.posZ + vz;
        double dx = x - ox, dy = y - oy, dz = z - oz;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance > max) {
            double k = max / distance;
            x = ox + dx * k;
            y = oy + dy * k;
            z = oz + dz * k;
        }
        soul.setPosition(x, y, z);
    }
}
