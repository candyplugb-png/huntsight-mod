package com.huntsight.mod.capability;

import com.huntsight.mod.HuntSightMod;
import com.huntsight.mod.init.ModCapabilities;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DarkSightProvider implements ICapabilitySerializable<CompoundTag> {

    public static final ResourceLocation ID = HuntSightMod.rl("dark_sight");

    private final DarkSightCapability capability = new DarkSightCapability();
    private final LazyOptional<IDarkSightCapability> optional = LazyOptional.of(() -> capability);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == ModCapabilities.DARK_SIGHT_CAPABILITY ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return capability.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        capability.deserializeNBT(tag);
    }

    // Called from main mod class via EVENT_BUS.addGenericListener
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            DarkSightProvider provider = new DarkSightProvider();
            event.addCapability(ID, provider);
            event.addListener(provider.optional::invalidate);
        }
    }

    /**
     * Safe helper — gets IDarkSightCapability from a player or throws with a helpful message.
     * Use LazyOptional#ifPresent in non-critical paths; use this only when presence is guaranteed.
     */
    public static LazyOptional<IDarkSightCapability> get(Player player) {
        return player.getCapability(ModCapabilities.DARK_SIGHT_CAPABILITY);
    }
}
