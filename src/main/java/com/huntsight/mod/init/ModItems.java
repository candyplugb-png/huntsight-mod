package com.huntsight.mod.init;

import com.huntsight.mod.HuntSightMod;
import com.huntsight.mod.item.BountyTokenItem;
import com.huntsight.mod.item.SealedDarkSightBoostItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HuntSightMod.MOD_ID);

    // Bounty Token — drops from bosses, grants Dark Sight Boost
    public static final RegistryObject<Item> BOUNTY_TOKEN = ITEMS.register(
            "bounty_token",
            () -> new BountyTokenItem(new Item.Properties().stacksTo(1))
    );

    // Sealed Dark Sight Boost — consumable that refills boost seconds
    public static final RegistryObject<Item> SEALED_DARK_SIGHT_BOOST = ITEMS.register(
            "sealed_dark_sight_boost",
            () -> new SealedDarkSightBoostItem(new Item.Properties().stacksTo(16))
    );
}
