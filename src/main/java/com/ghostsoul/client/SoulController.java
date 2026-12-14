package com.ghostsoul.client;

import com.ghostsoul.GhostSoul;
import com.ghostsoul.SoulConfig;
import com.ghostsoul.SoulNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import java.util.ArrayList;
import java.util.List;

/** Ciclo de vida da separação no cliente. */
public class SoulController {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final SoulCamera camera = new SoulCamera();
    private final BodyController body = new BodyController();
    final SoulMovement movement = new SoulMovement();

    SoulEntity soul;
    boolean serverMode, combat;
    private EntityPlayerSP owner;
    private World world;
    private int maxDistance, pending, cooldown;
    private volatile boolean disconnected;

    private void message(String text) {
        if (mc.thePlayer != null && !text.isEmpty())
            mc.thePlayer.addChatMessage(new ChatComponentText("\u00a77[Ghost Soul] " + text));
    }

    private boolean canStart() {
        EntityPlayerSP p = mc.thePlayer;
        return SoulConfig.enabled && p != null && p.isEntityAlive() && p.onGround
                && p.ridingEntity == null && !p.isPlayerSleeping() && !p.isSpectator();
    }

    private void toggle() {
        if (soul != null) {
            end(true);
        } else if (pending > 0) {
            pending = 0;
            SoulNetworkHandler.NET.sendToServer(new SoulNetworkHandler.Request(false));
        } else if (!canStart()) {
            message("Fique vivo, no chão e fora de veículos.");
        } else if (GhostSoul.serverHasMod) {
            pending = 60;
            SoulNetworkHandler.NET.sendToServer(new SoulNetworkHandler.Request(true));
        } else if (SoulConfig.allowLocalMode) {
            begin(false, false, SoulConfig.maxDistance);
            message("Servidor sem o mod: apenas visão local, sem combate. Confira as regras do servidor.");
        }
    }

    void onServerState(SoulNetworkHandler.State state) {
        if (state.active) {
            if (pending > 0 && canStart()) begin(true, state.combat, state.maxDistance);
            else SoulNetworkHandler.NET.sendToServer(new SoulNetworkHandler.Request(false));
        } else {
            end(false);
            message(state.reason);
        }
        pending = 0;
    }

    private void begin(boolean server, boolean allowCombat, int max) {
        owner = mc.thePlayer;
        world = mc.theWorld;
        serverMode = server;
        combat = allowCombat;
        maxDistance = max;
        movement.reset();
        for (KeyBinding key : blocked()) release(key);
        body.freeze(owner);
        soul = new SoulEntity(world, owner);
        camera.attach(soul);
    }

    private void end(boolean notifyServer) {
        if (soul == null) return;
        camera.detach();
        body.release(owner);
        if (notifyServer && serverMode && mc.getNetHandler() != null)
            SoulNetworkHandler.NET.sendToServer(new SoulNetworkHandler.Request(false));
        soul = null;
        owner = null;
        world = null;
    }

    private List<KeyBinding> blocked() {
        GameSettings g = mc.gameSettings;
        List<KeyBinding> keys = new ArrayList<KeyBinding>();
        keys.add(g.keyBindAttack);
        keys.add(g.keyBindUseItem);
        keys.add(g.keyBindPickBlock);
        keys.add(g.keyBindDrop);
        keys.add(g.keyBindInventory);
        for (KeyBinding k : g.keyBindsHotbar) keys.add(k);
        return keys;
    }

    private static void release(KeyBinding key) {
        KeyBinding.setKeyBindState(key.getKeyCode(), false);
        while (key.isPressed()) { /* descarta cliques pendentes */ }
    }

    private void attack() {
        if (cooldown > 0) return;
        cooldown = 5;
        // Animação local: swingItem() faria o corpo balançar o braço para os outros.
        owner.swingProgressInt = -1;
        owner.isSwingInProgress = true;
        if (!serverMode || !combat) return;
        EntityPlayer target = SoulTargeting.find(soul);
        if (target != null) {
            sendPosition();
            SoulNetworkHandler.NET.sendToServer(new SoulNetworkHandler.Attack(target.getEntityId()));
        }
    }

    private void sendPosition() {
        SoulNetworkHandler.NET.sendToServer(new SoulNetworkHandler.Move(
                soul.posX, soul.posY, soul.posZ, soul.rotationYaw, soul.rotationPitch));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (disconnected) {
            disconnected = false;
            end(false);
            pending = 0;
            return;
        }
        if (soul != null && (mc.thePlayer != owner || mc.theWorld != world || !owner.isEntityAlive())) end(true);
        if (mc.thePlayer == null) return;
        if (pending > 0 && --pending == 0) message("O servidor não respondeu.");
        if (cooldown > 0) cooldown--;

        while (SoulKeyBindings.TOGGLE.isPressed()) toggle();
        while (SoulKeyBindings.RETURN.isPressed()) end(true);
        while (SoulKeyBindings.FASTER.isPressed()) movement.changeSpeed(0.1F);
        while (SoulKeyBindings.SLOWER.isPressed()) movement.changeSpeed(-0.1F);
        if (soul == null) return;

        if (body.disturbed(owner)) {
            end(true);
            message("Seu corpo foi atingido ou movido.");
            return;
        }
        soul.mirror(owner);
        movement.tick(soul, mc.gameSettings, body.x, body.y, body.z, maxDistance);
        body.sync(owner);
        if (serverMode) sendPosition();
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (soul == null) return;
        if (mc.gameSettings.keyBindAttack.isPressed()) attack();
        for (KeyBinding key : blocked()) release(key);
    }

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (soul == null) return;
        if (e.dwheel != 0) e.setCanceled(true);
        if (e.button < 0 || !e.buttonstate) return;
        for (KeyBinding key : blocked()) {
            if (key.getKeyCode() == e.button - 100) {
                e.setCanceled(true);
                if (key == mc.gameSettings.keyBindAttack) attack();
            }
        }
    }

    /** Baús e outras telas de contêiner trazem o jogador de volta. */
    @SubscribeEvent
    public void onGui(GuiOpenEvent e) {
        if (soul != null && e.gui instanceof GuiContainer) end(true);
    }

    @SubscribeEvent
    public void onHighlight(DrawBlockHighlightEvent e) {
        if (soul != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent e) {
        GhostSoul.serverHasMod = false;
        disconnected = true; // evento vem da thread de rede
    }
}
