package com.huntsight.mod.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Renders the Dark Sight HUD overlay:
 *
 *  ┌──────────────────────────────────────────────────────────────────────┐
 *  │  [TOP-LEFT CORNER]                                                   │
 *  │  • "DARK SIGHT" label when active                                    │
 *  │  • Boost bar (orange, 0-5s) when carrying bounty                     │
 *  │  • "BOUNTY CARRIER" indicator                                        │
 *  │  • Orange screen-edge vignette when Instinct is active               │
 *  └──────────────────────────────────────────────────────────────────────┘
 *
 *  All measurements are in scaled screen coordinates (via guiScale).
 */
@OnlyIn(Dist.CLIENT)
public class DarkSightHudRenderer {

    private static final int HUD_X        = 10;
    private static final int HUD_Y        = 10;
    private static final int BAR_WIDTH    = 80;
    private static final int BAR_HEIGHT   = 6;

    // Dark Sight active: deep purple tint
    private static final int COLOR_DS_LABEL   = 0xFFAA00FF;
    // Boost bar filled colour: orange (matches Hunt's orange silhouette)
    private static final int COLOR_BOOST_FILL = 0xFFFF6A00;
    // Boost bar background
    private static final int COLOR_BOOST_BG   = 0xFF333333;
    // Bounty carrier label
    private static final int COLOR_BOUNTY     = 0xFFFFD700;
    // Instinct indicator
    private static final int COLOR_INSTINCT   = 0xFFFF4500;

    @SubscribeEvent
    public void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        // Only render after the crosshair overlay so we don't fight other elements
        if (event.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int y = HUD_Y;

        // ── DARK SIGHT ACTIVE LABEL ─────────────────────────────────────
        if (DarkSightClientData.darkSightActive) {
            graphics.drawString(mc.font, "◉ DARK SIGHT", HUD_X, y, COLOR_DS_LABEL, true);
            y += 12;
        }

        // ── BOUNTY CARRIER LABEL ────────────────────────────────────────
        if (DarkSightClientData.carryingBounty) {
            graphics.drawString(mc.font, "⚡ BOUNTY CARRIER", HUD_X, y, COLOR_BOUNTY, true);
            y += 12;

            // ── BOOST BAR ───────────────────────────────────────────────
            // Background
            graphics.fill(HUD_X, y, HUD_X + BAR_WIDTH, y + BAR_HEIGHT, COLOR_BOOST_BG);
            // Filled portion
            int filled = (int)(DarkSightClientData.getBoostFraction() * BAR_WIDTH);
            if (filled > 0) {
                graphics.fill(HUD_X, y, HUD_X + filled, y + BAR_HEIGHT, COLOR_BOOST_FILL);
            }
            // Seconds label
            float seconds = DarkSightClientData.boostTicks / 20f;
            String label = String.format("%.1fs", seconds);
            graphics.drawString(mc.font, label, HUD_X + BAR_WIDTH + 4, y - 1, COLOR_BOOST_FILL, true);
            y += BAR_HEIGHT + 4;
        }

        // ── INSTINCT INDICATOR ──────────────────────────────────────────
        if (DarkSightClientData.instinctActive && DarkSightClientData.carryingBounty) {
            graphics.drawString(mc.font, "⚠ THREAT NEARBY", HUD_X, y, COLOR_INSTINCT, true);
            y += 12;
        }

        // ── COOLDOWN ────────────────────────────────────────────────────
        if (DarkSightClientData.cooldownTicks > 0 && !DarkSightClientData.darkSightActive) {
            float cdSec = DarkSightClientData.cooldownTicks / 20f;
            graphics.drawString(mc.font,
                    String.format("Cooldown: %.1fs", cdSec),
                    HUD_X, y, 0xFF888888, true);
        }

        // ── INSTINCT SCREEN VIGNETTE ────────────────────────────────────
        // Orange edge glow when enemy is within Instinct range (30 blocks)
        if (DarkSightClientData.instinctActive && DarkSightClientData.darkSightActive) {
            renderVignette(graphics, mc, 0x40FF4500); // semi-transparent orange
        }

        // ── DARK SIGHT FULL-SCREEN TINT (when active, no bounty boost) ──
        if (DarkSightClientData.darkSightActive && !DarkSightClientData.carryingBounty) {
            renderVignette(graphics, mc, 0x20330066); // subtle purple tint
        }
    }

    /**
     * Renders a full-screen solid colour rectangle over the whole viewport.
     * Used for the screen-edge vignette and Dark Sight tint.
     */
    private void renderVignette(GuiGraphics graphics, Minecraft mc, int argbColor) {
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableBlend();
        graphics.fill(0, 0, w, h, argbColor);
        RenderSystem.disableBlend();
    }
}
