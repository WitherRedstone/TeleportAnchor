package com.chinaex123.teleport_anchor.common.event;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.api.AnchorApi;
import com.chinaex123.teleport_anchor.common.network.AnchorMarkerUpdatePayload;
import com.chinaex123.teleport_anchor.common.network.AnchorUpdate;
import com.chinaex123.teleport_anchor.common.network.TANetwork;
import com.chinaex123.teleport_anchor.data.anchor.AnchorIndex;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

@EventBusSubscriber(modid = TeleportAnchor.MODID)
public final class AnchorEvents {
    private AnchorEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            var server = player.serverLevel().getServer();
            PacketDistributor.sendToPlayer(player, new AnchorMarkerUpdatePayload(true, List.of()));
            List<AnchorUpdate> markers = AnchorApi.get().anchors(server).stream().map(AnchorUpdate::present).toList();
            TANetwork.send(markers, payload -> PacketDistributor.sendToPlayer(player, payload));
        }
    }

    @SubscribeEvent
    public static void sendUpdates(ServerTickEvent.Post event) {
        List<AnchorUpdate> changes = AnchorIndex.get(event.getServer()).drainChanges();
        if (!changes.isEmpty() && !event.getServer().getPlayerList().getPlayers().isEmpty()) {
            TANetwork.send(changes, PacketDistributor::sendToAllPlayers);
        }
    }
}
