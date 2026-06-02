package com.huntsight.mod.entity;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Minimal custom MobEffect used as a flag for Dark Sight states.
 * The actual visual rendering is handled client-side via DarkSightRenderer.
 * This effect itself just acts as a marker with no tick-based logic.
 */
public class DarkSightEffect extends MobEffect {

    public DarkSightEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // No per-tick logic; all logic is in DarkSightEvents
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return false; // Do not call applyEffectTick
    }
}
