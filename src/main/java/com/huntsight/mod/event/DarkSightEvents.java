package com.huntsight.mod.event;

import com.huntsight.mod.HuntSightMod;
import com.huntsight.mod.capability.DarkSightCapability;
import com.huntsight.mod.capability.DarkSightProvider;
import com.huntsight.mod.capability.IDarkSightCapability;
import com.huntsight.mod.init.ModEffects;
import com.huntsight.mod.init.ModItems;
import com.huntsight.mod.network.ModNetwork;
import com.huntsight.mod.network.PacketSyncDarkSight;
import com.huntsight.mod.util.DarkSightHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DarkSightEvents {

    /**
     * PlayerTickEvent — runs every tick for each player.
     * Handles:
     *   - Dark Sight Boost countdown
     *   - Dark Sight Instinct (passive 30-block detection)
     *   - Cooldown ticking
     *   - Syncing to client when state changes
     */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide()) return;

        DarkSightProvider.get(player).ifPresent(cap -> {
            // Tick cooldown every tick
            cap.tickCooldown();

            // Tick boost only when Dark Sight is actively scanning
            if (cap.isDarkSightActive() && cap.isCarryingBounty() && cap.hasBoost()) {
                cap.tickBoost();

                // Apply glow to nearby entities while boost is active
                DarkSightHelper.glowNearbyEntities(player, 60); // 60 blocks ≈ 150m in Hunt

                // If boost just ran out, deactivate boost mode
                if (!cap.hasBoost()) {
                    cap.setDarkSightActive(false);
                    removeEffect(player, false);
                    syncToClient(player, cap);
                }
            }

            // Dark Sight Instinct — passive edge-glow detection within 30 blocks
            if (cap.isCarryingBounty()) {
                boolean enemyNear = DarkSightHelper.isHostileWithinRange(player, DarkSightCapability.INSTINCT_RANGE);
                cap.setInstinctActive(enemyNear);
            } else {
                cap.setInstinctActive(false);
            }

            // Normal Dark Sight (no bounty) — apply clue-finding effect only
            if (cap.isDarkSightActive() && !cap.isCarryingBounty()) {
                // Night Vision so the player can see in the dark while scanning
                applyEffect(player, true);
            }

            // Sync to client every 5 ticks to keep HUD accurate
            if (player.tickCount % 5 == 0) {
                syncToClient(player, cap);
            }
        });
    }

    /**
     * LivingDeathEvent — killing a monster while carrying a bounty
     * refills +1 second (20 ticks) of Dark Sight Boost,
     * matching the "looting dead Hunters" mechanic from Hunt.
     */
    @SubscribeEvent
    public void onEntityKilled(LivingDeathEvent event) {
        Entity killer = event.getSource().getEntity();
        if (!(killer instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (!(event.getEntity() instanceof Monster)) return;

        DarkSightProvider.get(player).ifPresent(cap -> {
            if (cap.isCarryingBounty()) {
                cap.addBoostTicks(DarkSightCapability.BOOST_PER_KILL);
                syncToClient(player, cap);
                HuntSightMod.LOGGER.debug("[HuntSight] +1s Boost awarded to {} for kill", player.getName().getString());
            }
        });
    }

    /**
     * PlayerCloneEvent — copy capability data when player respawns or
     * returns from The End (important: prevents capability reset on death).
     */
    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return; // Only on actual death, not End Portal

        event.getOriginal().reviveCaps();
        DarkSightProvider.get(event.getOriginal()).ifPresent(oldCap -> {
            DarkSightProvider.get(event.getEntity()).ifPresent(newCap -> {
                // On death: reset everything (player loses bounty in Hunt too)
                newCap.setCarryingBounty(false);
                newCap.setBoostTicks(0);
                newCap.setDarkSightActive(false);
                newCap.setInstinctActive(false);
                newCap.setCooldownTicks(0);
            });
        });
        event.getOriginal().invalidateCaps();
    }

    /**
     * PlayerChangedDimensionEvent — sync caps after dimension change.
     */
    @SubscribeEvent
    public void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;
        DarkSightProvider.get(serverPlayer).ifPresent(cap -> syncToClient(serverPlayer, cap));
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private void applyEffect(Player player, boolean nightVision) {
        if (nightVision && !player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION)) {
            player.addEffect(new MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.NIGHT_VISION, 60, 0, false, false));
        }
        if (!player.hasEffect(ModEffects.DARK_SIGHT_EFFECT.get())) {
            player.addEffect(new MobEffectInstance(
                    ModEffects.DARK_SIGHT_EFFECT.get(), 40, 0, false, false));
        }
    }

    private void removeEffect(Player player, boolean removeNightVision) {
        player.removeEffect(ModEffects.DARK_SIGHT_EFFECT.get());
        if (removeNightVision) {
            player.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
        }
    }

    private void syncToClient(Player player, IDarkSightCapability cap) {
        if (player instanceof ServerPlayer serverPlayer) {
            ModNetwork.sendToPlayer(
                    new PacketSyncDarkSight(
                            cap.isDarkSightActive(),
                            cap.getBoostTicks(),
                            cap.isCarryingBounty(),
                            cap.isInstinctActive(),
                            cap.getCooldownTicks()
                    ),
                    serverPlayer
            );
        }
    }
}
