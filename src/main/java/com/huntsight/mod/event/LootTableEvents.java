package com.huntsight.mod.event;

import com.huntsight.mod.HuntSightMod;
import com.huntsight.mod.init.ModItems;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;

/**
 * Injects Bounty Token drops into Wither and Elder Guardian (our "bosses").
 *
 * Wither = Primary Boss (like Butcher/Spider in Hunt) → drops 2 tokens
 * Elder Guardian = Secondary Boss (like Wild Target)  → drops 1 token
 *
 * Uses LivingDropsEvent which fires after the entity's loot table runs,
 * so we can simply add ItemEntitys to the drops list without replacing
 * existing drops — preventing any breaking of vanilla/other mod tables.
 */
@Mod.EventBusSubscriber(modid = HuntSightMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class LootTableEvents {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) return;
        if (!event.isRecentlyHit()) return; // Only drop if killed by player

        // ── Wither — Primary Boss → 2 Bounty Tokens ──────────────────────
        if (event.getEntity() instanceof WitherBoss wither) {
            for (int i = 0; i < 2; i++) {
                ItemStack token = new ItemStack(ModItems.BOUNTY_TOKEN.get(), 1);
                net.minecraft.world.entity.item.ItemEntity itemEntity =
                        new net.minecraft.world.entity.item.ItemEntity(
                                serverLevel,
                                wither.getX(), wither.getY(), wither.getZ(),
                                token
                        );
                itemEntity.setDefaultPickUpDelay();
                if (event.getDrops() == null) {
                    // Safety: initialise list if null (shouldn't happen, but guard anyway)
                    event.getDrops().add(itemEntity);
                } else {
                    event.getDrops().add(itemEntity);
                }
            }
            HuntSightMod.LOGGER.info("[HuntSight] Wither killed — 2 Bounty Tokens dropped.");
        }

        // ── Elder Guardian — Secondary / Wild Boss → 1 Bounty Token ──────
        if (event.getEntity() instanceof ElderGuardian elder) {
            ItemStack token = new ItemStack(ModItems.BOUNTY_TOKEN.get(), 1);
            net.minecraft.world.entity.item.ItemEntity itemEntity =
                    new net.minecraft.world.entity.item.ItemEntity(
                            serverLevel,
                            elder.getX(), elder.getY(), elder.getZ(),
                            token
                    );
            itemEntity.setDefaultPickUpDelay();
            event.getDrops().add(itemEntity);
            HuntSightMod.LOGGER.info("[HuntSight] Elder Guardian killed — 1 Bounty Token dropped.");
        }
    }
}
