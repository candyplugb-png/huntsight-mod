package com.huntsight.mod.item;

import com.huntsight.mod.capability.DarkSightCapability;
import com.huntsight.mod.capability.DarkSightProvider;
import com.huntsight.mod.network.ModNetwork;
import com.huntsight.mod.network.PacketSyncDarkSight;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Bounty Token — drops from bosses (Wither, Elder Guardian) on death.
 * Right-clicking while holding it picks it up and:
 *   - Marks the player as a Bounty Carrier
 *   - Grants MAX_BOOST_TICKS of Dark Sight Boost
 *   - Enables Dark Sight Instinct (passive detection)
 *
 * This exactly mirrors the Hunt: Showdown 1896 mechanic where picking
 * up a Bounty Token after banishing the boss grants 5 seconds of
 * boosted Dark Sight and flags the carrier as a target.
 */
public class BountyTokenItem extends Item {

    public BountyTokenItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }

        DarkSightProvider.get(player).ifPresent(cap -> {
            // Guard: already carrying a bounty — don't double-stack
            if (cap.isCarryingBounty()) {
                player.displayClientMessage(
                        Component.translatable("item.huntsight.bounty_token.already_carrying")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return;
            }

            cap.setCarryingBounty(true);
            cap.addBoostTicks(DarkSightCapability.BOOST_PER_TOKEN);
            cap.setCooldownTicks(0); // Reset cooldown on pickup

            // Consume one token from the stack
            if (!player.isCreative()) {
                stack.shrink(1);
            }

            // Audio feedback — eerie sound to signal bounty pickup
            level.playSound(null, player.blockPosition(),
                    SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 0.5f);

            // Sync to client HUD immediately
            if (player instanceof ServerPlayer serverPlayer) {
                ModNetwork.sendToPlayer(new PacketSyncDarkSight(
                        cap.isDarkSightActive(),
                        cap.getBoostTicks(),
                        true,
                        cap.isInstinctActive(),
                        cap.getCooldownTicks()
                ), serverPlayer);
            }

            player.displayClientMessage(
                    Component.translatable("item.huntsight.bounty_token.picked_up")
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
        });

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huntsight.bounty_token.tooltip1")
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("item.huntsight.bounty_token.tooltip2")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.huntsight.bounty_token.tooltip3")
                .withStyle(ChatFormatting.GOLD));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true; // Enchantment glint — shows it's special
    }
}
