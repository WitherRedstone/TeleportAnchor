package com.chinaex123.teleport_anchor;

import com.chinaex123.teleport_anchor.common.config.TAServerConfig;
import com.chinaex123.teleport_anchor.common.init.TABlockEntityTypes;
import com.chinaex123.teleport_anchor.common.init.TABlocks;
import com.chinaex123.teleport_anchor.common.init.TACreativeModeTabs;
import com.chinaex123.teleport_anchor.common.init.TAItems;
import com.chinaex123.teleport_anchor.common.init.TAMenuTypes;
import com.chinaex123.teleport_anchor.common.init.TAParticles;
import com.chinaex123.teleport_anchor.common.network.TANetwork;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;

@Mod(TeleportAnchor.MODID)
public final class TeleportAnchor {
    public static final String MODID = "teleport_anchor";

    public TeleportAnchor(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, TAServerConfig.SPEC);
        bus.addListener(TANetwork::register);
        TABlocks.register(bus);
        TAItems.register(bus);
        TABlockEntityTypes.register(bus);
        TAMenuTypes.register(bus);
        TAParticles.register(bus);
        TACreativeModeTabs.register(bus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
