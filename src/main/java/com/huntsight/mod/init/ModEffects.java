package com.huntsight.mod.init;

import com.huntsight.mod.HuntSightMod;
import com.huntsight.mod.entity.DarkSightEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, HuntSightMod.MOD_ID);

    // Visual indicator effect applied when Dark Sight is active
    public static final RegistryObject<MobEffect> DARK_SIGHT_EFFECT = EFFECTS.register(
            "dark_sight",
            () -> new DarkSightEffect(MobEffectCategory.BENEFICIAL, 0x1a0033)
    );

    // Effect applied to bounty carriers — enables Dark Sight Boost
    public static final RegistryObject<MobEffect> BOUNTY_CARRIER_EFFECT = EFFECTS.register(
            "bounty_carrier",
            () -> new DarkSightEffect(MobEffectCategory.BENEFICIAL, 0xd4500a)
    );
}
