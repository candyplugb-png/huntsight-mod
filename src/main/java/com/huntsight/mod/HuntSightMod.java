package com.huntsight.mod;

import com.huntsight.mod.capability.DarkSightProvider;
import com.huntsight.mod.event.DarkSightEvents;
import com.huntsight.mod.init.ModCapabilities;
import com.huntsight.mod.init.ModEffects;
import com.huntsight.mod.init.ModItems;
import com.huntsight.mod.network.ModNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(HuntSightMod.MOD_ID)
public class HuntSightMod {

    public static final String MOD_ID = "huntsight";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public HuntSightMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);

        MinecraftForge.EVENT_BUS.register(new DarkSightEvents());
        MinecraftForge.EVENT_BUS.addGenericListener(Player.class, DarkSightProvider::onAttachCapabilities);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        ModNetwork.register();
        LOGGER.info("[HuntSight] Common setup complete.");
    }

    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        ModCapabilities.register(event);
    }

    public static ResourceLocation rl(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
