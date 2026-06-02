package com.huntsight.mod.network;

import com.huntsight.mod.capability.DarkSightProvider;
import com.huntsight.mod.client.DarkSightClientData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Sent from server → client every 5 ticks and on state change.
 * Updates the client-side DarkSightClientData so the HUD and
 * renderer have accurate values without querying the capability
 * directly (capability is server-side only in this implementation).
 */
public class PacketSyncDarkSight {

    private final boolean darkSightActive;
    private final int     boostTicks;
    private final boolean carryingBounty;
    private final boolean instinctActive;
    private final int     cooldownTicks;

    public PacketSyncDarkSight(boolean darkSightActive, int boostTicks,
                               boolean carryingBounty, boolean instinctActive,
                               int cooldownTicks) {
        this.darkSightActive = darkSightActive;
        this.boostTicks      = boostTicks;
        this.carryingBounty  = carryingBounty;
        this.instinctActive  = instinctActive;
        this.cooldownTicks   = cooldownTicks;
    }

    // ── Encode / Decode ───────────────────────────────────────────────────

    public static void encode(PacketSyncDarkSight pkt, FriendlyByteBuf buf) {
        buf.writeBoolean(pkt.darkSightActive);
        buf.writeInt(pkt.boostTicks);
        buf.writeBoolean(pkt.carryingBounty);
        buf.writeBoolean(pkt.instinctActive);
        buf.writeInt(pkt.cooldownTicks);
    }

    public static PacketSyncDarkSight decode(FriendlyByteBuf buf) {
        return new PacketSyncDarkSight(
                buf.readBoolean(),
                buf.readInt(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt()
        );
    }

    // ── Handle ────────────────────────────────────────────────────────────

    public static void handle(PacketSyncDarkSight pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            // DistExecutor guards against calling client code on dedicated server
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                DarkSightClientData.darkSightActive = pkt.darkSightActive;
                DarkSightClientData.boostTicks      = pkt.boostTicks;
                DarkSightClientData.carryingBounty  = pkt.carryingBounty;
                DarkSightClientData.instinctActive  = pkt.instinctActive;
                DarkSightClientData.cooldownTicks   = pkt.cooldownTicks;
            })
        );
        ctx.get().setPacketHandled(true);
    }
}
