package com.chinaex123.teleport_anchor.client;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.client.map.AnchorMapState;
import com.chinaex123.teleport_anchor.client.particle.AnchorActivationRingParticle;
import com.chinaex123.teleport_anchor.client.renderer.blockentity.AnchorBlockEntityRenderer;
import com.chinaex123.teleport_anchor.client.screen.AnchorScreen;
import com.chinaex123.teleport_anchor.common.compat.xaero.AnchorMinimap;
import com.chinaex123.teleport_anchor.common.compat.xaero.AnchorWorldMap;
import com.chinaex123.teleport_anchor.common.init.TABlockEntityTypes;
import com.chinaex123.teleport_anchor.common.init.TAMenuTypes;
import com.chinaex123.teleport_anchor.common.init.TAParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid = TeleportAnchor.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private static boolean loadWorldMap = ModList.get().isLoaded("xaeroworldmap");
    private static boolean loadMinimap = ModList.get().isLoaded("xaerominimap");

    @SubscribeEvent
    public static void registerMapMarkers(ClientTickEvent.Post event) {
        if (loadWorldMap && AnchorWorldMap.register()) {
            loadWorldMap = false;
        }
        if (loadMinimap && AnchorMinimap.register()) {
            loadMinimap = false;
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        AnchorMapState.clear();
    }

    private ClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TABlockEntityTypes.ANCHOR.get(), context -> new AnchorBlockEntityRenderer());
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSprite(TAParticles.ACTIVATION_RING.get(), AnchorActivationRingParticle::create);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(TAMenuTypes.ANCHOR.get(), AnchorScreen::new);
    }
}
