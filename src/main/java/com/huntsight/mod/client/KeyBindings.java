package com.huntsight.mod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import org.lwjgl.glfw.GLFW;

@OnlyIn(Dist.CLIENT)
public class KeyBindings {

    public static net.minecraft.client.KeyMapping TOGGLE_DARK_SIGHT;

    public static void register() {
        TOGGLE_DARK_SIGHT = new net.minecraft.client.KeyMapping(
                "key.huntsight.toggle_dark_sight",    // lang key
                KeyConflictContext.IN_GAME,
                KeyModifier.NONE,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,                       // default: Z (same as Hunt uses E)
                "key.categories.huntsight"             // category in Controls menu
        );
        net.minecraftforge.client.ClientRegistry.registerKeyBinding(TOGGLE_DARK_SIGHT);
    }
}
