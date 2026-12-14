package com.ghostsoul;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;

/** Protocolo do mod. O cliente só faz pedidos; quem decide é o servidor. */
public final class SoulNetworkHandler {
    public static final SimpleNetworkWrapper NET = NetworkRegistry.INSTANCE.newSimpleChannel(GhostSoul.MODID);

    private SoulNetworkHandler() {}

    static void register() {
        NET.registerMessage(RequestHandler.class, Request.class, 0, Side.SERVER);
        NET.registerMessage(MoveHandler.class, Move.class, 1, Side.SERVER);
        NET.registerMessage(AttackHandler.class, Attack.class, 2, Side.SERVER);
        NET.registerMessage(StateHandler.class, State.class, 3, Side.CLIENT);
    }

    public static class Request implements IMessage {
        boolean start;
        public Request() {}
        public Request(boolean start) { this.start = start; }
        public void toBytes(ByteBuf b) { b.writeBoolean(start); }
        public void fromBytes(ByteBuf b) { start = b.readBoolean(); }
    }

    public static class Move implements IMessage {
        double x, y, z;
        float yaw, pitch;
        public Move() {}
        public Move(double x, double y, double z, float yaw, float pitch) {
            this.x = x; this.y = y; this.z = z; this.yaw = yaw; this.pitch = pitch;
        }
        public void toBytes(ByteBuf b) {
            b.writeDouble(x).writeDouble(y).writeDouble(z);
            b.writeFloat(yaw).writeFloat(pitch);
        }
        public void fromBytes(ByteBuf b) {
            x = b.readDouble(); y = b.readDouble(); z = b.readDouble();
            yaw = b.readFloat(); pitch = b.readFloat();
        }
    }

    public static class Attack implements IMessage {
        int targetId;
        public Attack() {}
        public Attack(int targetId) { this.targetId = targetId; }
        public void toBytes(ByteBuf b) { b.writeInt(targetId); }
        public void fromBytes(ByteBuf b) { targetId = b.readInt(); }
    }

    public static class State implements IMessage {
        public boolean active, combat;
        public int maxDistance;
        public String reason = "";
        public State() {}
        public State(boolean active, String reason) {
            this.active = active;
            this.reason = reason;
            this.combat = SoulConfig.allowCombat;
            this.maxDistance = SoulConfig.maxDistance;
        }
        public void toBytes(ByteBuf b) {
            b.writeBoolean(active);
            b.writeBoolean(combat);
            b.writeInt(maxDistance);
            ByteBufUtils.writeUTF8String(b, reason);
        }
        public void fromBytes(ByteBuf b) {
            active = b.readBoolean();
            combat = b.readBoolean();
            maxDistance = b.readInt();
            reason = ByteBufUtils.readUTF8String(b);
        }
    }

    // Handlers rodam na thread de rede: tudo é reagendado na thread principal.
    private static void onMain(MessageContext ctx, Runnable task) {
        ctx.getServerHandler().playerEntity.getServerForPlayer().addScheduledTask(task);
    }

    public static class RequestHandler implements IMessageHandler<Request, IMessage> {
        public IMessage onMessage(final Request m, final MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            onMain(ctx, new Runnable() {
                public void run() {
                    if (m.start) SoulStateManager.start(p);
                    else SoulStateManager.end(p, "");
                }
            });
            return null;
        }
    }

    public static class MoveHandler implements IMessageHandler<Move, IMessage> {
        public IMessage onMessage(final Move m, final MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            onMain(ctx, new Runnable() {
                public void run() { SoulStateManager.move(p, m.x, m.y, m.z, m.yaw, m.pitch); }
            });
            return null;
        }
    }

    public static class AttackHandler implements IMessageHandler<Attack, IMessage> {
        public IMessage onMessage(final Attack m, final MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            onMain(ctx, new Runnable() {
                public void run() { SoulCombat.attack(p, m.targetId); }
            });
            return null;
        }
    }

    public static class StateHandler implements IMessageHandler<State, IMessage> {
        public IMessage onMessage(State m, MessageContext ctx) {
            GhostSoul.proxy.onState(m);
            return null;
        }
    }
}
