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
 * Sealed Dark Sight Boost — single-use consumable that refills +1 second (20 ticks)
 * of Dark Sight Boost for a Bounty Carrier.
 *
 * In Hunt: Showdown 1896, the Sealed Dark Sight Boost is a tool that grants
 * additional boost seconds to the carrier. It cannot exceed the 5s cap.
 */
public class SealedDarkSightBoostItem extends Item {

    public SealedDarkSightBoostItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }

        DarkSightProvider.get(player).ifPresent(cap -> {
            if (!cap.isCarryingBounty()) {
                player.displayClientMessage(
                        Component.translatable("item.huntsight.sealed_dark_sight_boost.no_bounty")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return;
            }

            if (cap.getBoostTicks() >= DarkSightCapability.MAX_BOOST_TICKS) {
                player.displayClientMessage(
                        Component.translatable("item.huntsight.sealed_dark_sight_boost.full")
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
                return;
            }

            // Add 1 second (20 ticks) — matches Hunt's per-clue refill rate
            cap.addBoostTicks(20);

            if (!player.isCreative()) {
                stack.shrink(1);
            }

            level.playSound(null, player.blockPosition(),
                    SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0f, 1.4f);

            if (player instanceof ServerPlayer serverPlayer) {
                ModNetwork.sendToPlayer(new PacketSyncDarkSight(
                        cap.isDarkSightActive(),
                        cap.getBoostTicks(),
                        cap.isCarryingBounty(),
                        cap.isInstinctActive(),
                        cap.getCooldownTicks()
                ), serverPlayer);
            }

            player.displayClientMessage(
                    Component.translatable("item.huntsight.sealed_dark_sight_boost.used")
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );
        });

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huntsight.sealed_dark_sight_boost.tooltip1")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("item.huntsight.sealed_dark_sight_boost.tooltip2")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.huntsight.sealed_dark_sight_boost.tooltip3")
                .withStyle(ChatFormatting.YELLOW));
    }
}
