package com.huntsight.mod.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Simple static data store for client-side Dark Sight state.
 * Populated by PacketSyncDarkSight; read by DarkSightHudRenderer and DarkSightRenderer.
 *
 * Thread-safety: all writes happen in the main client thread (enqueueWork).
 */
@OnlyIn(Dist.CLIENT)
public class DarkSightClientData {

    public static boolean darkSightActive = false;
    public static int     boostTicks      = 0;
    public static boolean carryingBounty  = false;
    public static boolean instinctActive  = false;
    public static int     cooldownTicks   = 0;

    /** Max boost ticks — must match server-side DarkSightCapability.MAX_BOOST_TICKS */
    public static final int MAX_BOOST_TICKS = 100;

    public static float getBoostFraction() {
        if (MAX_BOOST_TICKS == 0) return 0f;
        return (float) boostTicks / MAX_BOOST_TICKS;
    }

    private DarkSightClientData() {}
}
