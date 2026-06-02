package com.huntsight.mod.capability;

import net.minecraft.nbt.CompoundTag;

/**
 * Capability interface attached to every Player entity.
 * Tracks Dark Sight state, boost timer, and bounty status.
 *
 * Dark Sight Boost (from Hunt: Showdown 1896):
 *  - Granted when picking up a Bounty Token
 *  - Max 5 seconds (default) / 10 seconds (solo)
 *  - Cannot exceed max; ticks down while scanning
 *  - Reveals enemy players within 150m as orange glows (in Hunt)
 *    → In Minecraft: glows nearby hostile mobs and players through walls
 *
 * Dark Sight Instinct:
 *  - Passive presence detection within 75m (orange screen edges)
 *    → In Minecraft: slight orange vignette when a mob/player is within 30 blocks
 */
public interface IDarkSightCapability {

    // ── Dark Sight toggle ──────────────────────────────────────────────
    boolean isDarkSightActive();
    void setDarkSightActive(boolean active);

    // ── Boost timer (in ticks; 20 ticks = 1 second) ───────────────────
    int getBoostTicks();
    void setBoostTicks(int ticks);
    void addBoostTicks(int ticks);
    void tickBoost();           // called every server tick when DS is active
    boolean hasBoost();

    // ── Bounty carrier status ──────────────────────────────────────────
    boolean isCarryingBounty();
    void setCarryingBounty(boolean carrying);

    // ── Instinct (passive 75m detection) ──────────────────────────────
    boolean isInstinctActive();
    void setInstinctActive(boolean active);

    // ── Cooldown between Dark Sight activations (ticks) ───────────────
    int getCooldownTicks();
    void setCooldownTicks(int ticks);
    void tickCooldown();

    // ── NBT serialisation ─────────────────────────────────────────────
    CompoundTag serializeNBT();
    void deserializeNBT(CompoundTag tag);
}
