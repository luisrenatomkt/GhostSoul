package com.ghostsoul;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.*;

/** Sessões autoritativas no servidor. Guarda só UUIDs, nunca entidades. */
public class SoulStateManager {
    static final class Session {
        double originX, originY, originZ;
        double x, y, z;
        float yaw, pitch;
        int lastMove, lastAttack;
        boolean attacking;
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<UUID, Session>();

    static Session get(EntityPlayer p) { return SESSIONS.get(p.getUniqueID()); }

    static void clear() { SESSIONS.clear(); }

    private static int now() { return MinecraftServer.getServer().getTickCounter(); }

    static void start(EntityPlayerMP p) {
        if (!SoulConfig.enabled || !p.isEntityAlive() || p.isSpectator() || p.ridingEntity != null
                || p.isPlayerSleeping() || !p.onGround) {
            send(p, false, "O servidor recusou: fique vivo, no chão e fora de veículos.");
            return;
        }
        Session s = new Session();
        s.originX = s.x = p.posX;
        s.originY = p.posY;
        s.y = p.posY;
        s.originZ = s.z = p.posZ;
        s.lastMove = now();
        s.lastAttack = now() - SoulConfig.attackIntervalTicks;
        SESSIONS.put(p.getUniqueID(), s);
        send(p, true, "");
    }

    static void move(EntityPlayerMP p, double x, double y, double z, float yaw, float pitch) {
        Session s = get(p);
        if (s == null || Float.isNaN(yaw) || Float.isNaN(pitch)) return;
        double dx = x - s.originX, dy = y - s.originY, dz = z - s.originZ;
        double limit = SoulConfig.maxDistance + 0.5;
        // NaN e infinito falham nesta comparação e são descartados
        if (!(dx * dx + dy * dy + dz * dz <= limit * limit)) return;
        s.x = x; s.y = y; s.z = z;
        s.yaw = yaw; s.pitch = pitch;
        s.lastMove = now();
    }

    static void end(EntityPlayerMP p, String reason) {
        if (SESSIONS.remove(p.getUniqueID()) == null) return;
        if (p.isEntityAlive()) unstick(p);
        send(p, false, reason);
    }

    /** Se colocaram um bloco dentro do corpo, sobe até o primeiro espaço livre. */
    private static void unstick(EntityPlayerMP p) {
        for (int up = 0; up <= 4; up++) {
            if (p.worldObj.getCollidingBoundingBoxes(p, p.getEntityBoundingBox().offset(0, up, 0)).isEmpty()) {
                if (up > 0) p.playerNetServerHandler.setPlayerLocation(p.posX, p.posY + up, p.posZ, p.rotationYaw, p.rotationPitch);
                return;
            }
        }
    }

    private static void send(EntityPlayerMP p, boolean active, String reason) {
        SoulNetworkHandler.NET.sendTo(new SoulNetworkHandler.State(active, reason), p);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || SESSIONS.isEmpty()) return;
        for (UUID id : new ArrayList<UUID>(SESSIONS.keySet())) {
            EntityPlayerMP p = MinecraftServer.getServer().getConfigurationManager().getPlayerByUUID(id);
            Session s = SESSIONS.get(id);
            if (p == null) SESSIONS.remove(id);
            else if (!SoulConfig.enabled) end(p, "Ghost Soul desativado.");
            else if (p.getDistanceSq(s.originX, s.originY, s.originZ) > 16) end(p, "Seu corpo foi movido.");
            else if (now() - s.lastMove > 100) end(p, "Conexão com a alma perdida.");
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onHurt(LivingHurtEvent e) {
        if (e.ammount > 0 && e.entityLiving instanceof EntityPlayerMP) end((EntityPlayerMP) e.entityLiving, "Seu corpo sofreu dano!");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent e) {
        if (e.entityLiving instanceof EntityPlayerMP) end((EntityPlayerMP) e.entityLiving, "Seu corpo morreu.");
    }

    @SubscribeEvent
    public void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.player instanceof EntityPlayerMP && SESSIONS.remove(e.player.getUniqueID()) != null)
            send((EntityPlayerMP) e.player, false, "Mudança de dimensão.");
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        SESSIONS.remove(e.player.getUniqueID());
    }

    // Enquanto separado, o corpo não ataca nem interage.
    @SubscribeEvent
    public void onBodyAttack(AttackEntityEvent e) {
        Session s = get(e.entityPlayer);
        if (s != null && !s.attacking && !e.entityPlayer.worldObj.isRemote) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent e) {
        if (!e.world.isRemote && get(e.entityPlayer) != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent e) {
        if (get(e.getPlayer()) != null) e.setCanceled(true);
    }
}
