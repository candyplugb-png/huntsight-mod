package com.huntsight.mod.network;

import com.huntsight.mod.capability.DarkSightCapability;
import com.huntsight.mod.capability.DarkSightProvider;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Sent from client → server when the player presses the Dark Sight keybind.
 * Server validates, toggles the cap, applies effects, and syncs back.
 *
 * Validation rules (matching Hunt: Showdown 1896):
 *   1. Dark Sight without bounty: always available, no boost consumed.
 *   2. Dark Sight with bounty: consumes boost ticks while active.
 *   3. Cooldown between activations: SCAN_COOLDOWN ticks.
 */
public class PacketToggleDarkSight {

    public static void encode(PacketToggleDarkSight pkt, FriendlyByteBuf buf) {
        // No payload needed — just the packet itself is the signal
    }

    public static PacketToggleDarkSight decode(FriendlyByteBuf buf) {
        return new PacketToggleDarkSight();
    }

    public static void handle(PacketToggleDarkSight pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            DarkSightProvider.get(player).ifPresent(cap -> {
                // Respect cooldown
                if (cap.getCooldownTicks() > 0) return;

                boolean currentlyActive = cap.isDarkSightActive();

                if (!currentlyActive) {
                    // Activate Dark Sight
                    cap.setDarkSightActive(true);
                    cap.setCooldownTicks(DarkSightCapability.SCAN_COOLDOWN);

                    // Apply Night Vision for visual atmosphere
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.NIGHT_VISION, 80, 0, false, false));

                    // Dark eerie sound on activation
                    player.level().playSound(null, player.blockPosition(),
                            SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.6f, 0.3f);

                } else {
                    // Deactivate Dark Sight
                    cap.setDarkSightActive(false);
                    player.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);

                    player.level().playSound(null, player.blockPosition(),
                            SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.4f, 0.3f);
                }

                // Sync new state to the same player's client immediately
                ModNetwork.sendToPlayer(new PacketSyncDarkSight(
                        cap.isDarkSightActive(),
                        cap.getBoostTicks(),
                        cap.isCarryingBounty(),
                        cap.isInstinctActive(),
                        cap.getCooldownTicks()
                ), player);
            });
        });
        ctx.get().setPacketHandled(true);
    }
}
