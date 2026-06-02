package com.huntsight.mod.capability;

import net.minecraft.nbt.CompoundTag;

public class DarkSightCapability implements IDarkSightCapability {

    // Constants matching Hunt: Showdown 1896 lore
    public static final int MAX_BOOST_TICKS = 100;   // 5 seconds * 20 ticks
    public static final int BOOST_PER_TOKEN  = 100;  // +5s on pickup
    public static final int BOOST_PER_KILL   = 20;   // +1s on mob kill (loot equivalent)
    public static final int SCAN_COOLDOWN    = 40;   // 2s cooldown between activations
    public static final int INSTINCT_RANGE   = 30;   // 30 blocks ≈ 75m in Hunt

    private boolean darkSightActive   = false;
    private int     boostTicks        = 0;
    private boolean carryingBounty    = false;
    private boolean instinctActive    = false;
    private int     cooldownTicks     = 0;

    @Override public boolean isDarkSightActive()          { return darkSightActive; }
    @Override public void    setDarkSightActive(boolean v){ this.darkSightActive = v; }

    @Override public int  getBoostTicks()                 { return boostTicks; }
    @Override public void setBoostTicks(int ticks)        { this.boostTicks = Math.min(ticks, MAX_BOOST_TICKS); }

    @Override
    public void addBoostTicks(int ticks) {
        this.boostTicks = Math.min(this.boostTicks + ticks, MAX_BOOST_TICKS);
    }

    @Override
    public void tickBoost() {
        if (boostTicks > 0) {
            boostTicks--;
        }
    }

    @Override public boolean hasBoost()                   { return boostTicks > 0; }

    @Override public boolean isCarryingBounty()           { return carryingBounty; }
    @Override public void    setCarryingBounty(boolean v) { this.carryingBounty = v; }

    @Override public boolean isInstinctActive()           { return instinctActive; }
    @Override public void    setInstinctActive(boolean v) { this.instinctActive = v; }

    @Override public int  getCooldownTicks()              { return cooldownTicks; }
    @Override public void setCooldownTicks(int ticks)     { this.cooldownTicks = Math.max(ticks, 0); }

    @Override
    public void tickCooldown() {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
    }

    // ── NBT ───────────────────────────────────────────────────────────────

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("darkSightActive", darkSightActive);
        tag.putInt("boostTicks",          boostTicks);
        tag.putBoolean("carryingBounty",  carryingBounty);
        tag.putBoolean("instinctActive",  instinctActive);
        tag.putInt("cooldownTicks",       cooldownTicks);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        if (tag.contains("darkSightActive")) darkSightActive = tag.getBoolean("darkSightActive");
        if (tag.contains("boostTicks"))      boostTicks      = tag.getInt("boostTicks");
        if (tag.contains("carryingBounty"))  carryingBounty  = tag.getBoolean("carryingBounty");
        if (tag.contains("instinctActive"))  instinctActive  = tag.getBoolean("instinctActive");
        if (tag.contains("cooldownTicks"))   cooldownTicks   = tag.getInt("cooldownTicks");
    }
}
