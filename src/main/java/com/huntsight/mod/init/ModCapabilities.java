package com.huntsight.mod.init;

import com.huntsight.mod.capability.IDarkSightCapability;
import com.huntsight.mod.capability.DarkSightCapability;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public class ModCapabilities {

    public static final Capability<IDarkSightCapability> DARK_SIGHT_CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {});

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(IDarkSightCapability.class);
    }
}
