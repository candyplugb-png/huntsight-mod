package com.huntsight.mod.client;

import com.huntsight.mod.HuntSightMod;
import com.huntsight.mod.network.ModNetwork;
import com.huntsight.mod.network.PacketToggleDarkSight;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod.EventBusSubscriber(modid = HuntSightMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            KeyBindings.register();
        });

        // Register HUD renderer and key handler on the FORGE event bus
        MinecraftForge.EVENT_BUS.register(new DarkSightHudRenderer());
        MinecraftForge.EVENT_BUS.register(new ClientEvents.InputHandler());

        HuntSightMod.LOGGER.info("[HuntSight] Client setup complete.");
    }

    /** Separate inner class on FORGE bus (not MOD bus) to avoid bus mismatch */
    @Mod.EventBusSubscriber(modid = HuntSightMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class InputHandler {

        @SubscribeEvent
        public void onKeyInput(InputEvent.Key event) {
            if (KeyBindings.TOGGLE_DARK_SIGHT == null) return;
            if (KeyBindings.TOGGLE_DARK_SIGHT.consumeClick()) {
                // Send toggle packet to server — server validates and syncs back
                ModNetwork.sendToServer(new PacketToggleDarkSight());
            }
        }
    }
}
