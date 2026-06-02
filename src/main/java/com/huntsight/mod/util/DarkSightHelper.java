package com.huntsight.mod.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class DarkSightHelper {

    /**
     * Applies the Glowing effect to all Monster entities and Players within rangeBlocks
     * of the given player. Glowing makes entities visible through walls (outline rendering).
     * This replicates the orange silhouette mechanic from Hunt: Showdown 1896.
     */
    public static void glowNearbyEntities(Player player, int rangeBlocks) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        AABB searchBox = player.getBoundingBox().inflate(rangeBlocks);

        // Glow monsters — equivalent to the enemy-reveal scan in Hunt
        List<Monster> monsters = serverLevel.getEntitiesOfClass(Monster.class, searchBox,
                m -> m != player && m.isAlive());
        for (Monster monster : monsters) {
            monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
        }

        // Glow other players — replicates hunter-reveal in PvP
        List<Player> players = serverLevel.getEntitiesOfClass(Player.class, searchBox,
                p -> p != player && p.isAlive());
        for (Player target : players) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
        }
    }

    /**
     * Returns true if any Monster or enemy Player is within rangeBlocks of the player.
     * Used for Dark Sight Instinct — the passive presence detection (orange vignette).
     */
    public static boolean isHostileWithinRange(Player player, int rangeBlocks) {
        AABB box = player.getBoundingBox().inflate(rangeBlocks);

        // Check monsters
        List<Monster> monsters = player.level().getEntitiesOfClass(Monster.class, box,
                m -> m.isAlive() && m != player);
        if (!monsters.isEmpty()) return true;

        // Check other players (PvP threat)
        List<Player> players = player.level().getEntitiesOfClass(Player.class, box,
                p -> p.isAlive() && p != player);
        return !players.isEmpty();
    }

    /**
     * Counts the number of live clue-equivalent blocks nearby (chests, barrels, etc.)
     * — used as the basis for optional "clue-finding" feedback sounds if desired.
     */
    public static int countValueBlocksNearby(Player player, int rangeBlocks) {
        // Placeholder: extend later to scan for specific block types
        return 0;
    }
}
