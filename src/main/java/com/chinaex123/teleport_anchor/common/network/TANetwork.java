package com.chinaex123.teleport_anchor.common.network;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.AnchorApi;
import com.chinaex123.teleport_anchor.api.AnchorMarker;
import com.chinaex123.teleport_anchor.api.TeleportResult;
import com.chinaex123.teleport_anchor.client.map.AnchorMapState;
import com.chinaex123.teleport_anchor.common.menu.AnchorMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;
import java.util.function.Consumer;

public final class TANetwork {

    static final int MAX_MARKERS_PER_PACKET = 256;

    public static final StreamCodec<FriendlyByteBuf, AnchorAddress> ADDRESS_CODEC = StreamCodec.of(
            (buf, address) -> {
                buf.writeResourceLocation(address.dimension().location());
                buf.writeBlockPos(address.pos());
            },
            buf -> new AnchorAddress(ResourceKey.create(Registries.DIMENSION, buf.readResourceLocation()),
                    buf.readBlockPos()));

    private TANetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2");
        registrar.playToClient(AnchorMarkerUpdatePayload.TYPE, AnchorMarkerUpdatePayload.CODEC,
                (payload, context) -> applyUpdates(payload));
        registrar.playToServer(AnchorTravelRequestPayload.TYPE, AnchorTravelRequestPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                TeleportResult result = AnchorApi.get().teleport(player, payload.destination());
                if (result != TeleportResult.SUCCESS) {
                    player.displayClientMessage(Component.translatable("gui.teleport_anchor.error." + result.ordinal()), true);
                }
            }
        });
        registrar.playToServer(AnchorReorderPayload.TYPE, AnchorReorderPayload.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof AnchorMenu menu
                    && menu.containerId == payload.containerId()) {
                menu.reorder(player, payload.fromRow(), payload.targetIndex());
            }
        });
    }

    private static void applyUpdates(AnchorMarkerUpdatePayload payload) {
        if (payload.reset()) {
            AnchorMapState.clear();
        }
        for (AnchorUpdate update : payload.markers()) {
            switch (update.state()) {
                case REMOVED -> AnchorMapState.remove(update.address());
                case INACTIVE, ACTIVE -> AnchorMapState.put(
                        new AnchorMarker(update.address(), update.state() == AnchorUpdate.State.ACTIVE));
            }
        }
    }

    public static void send(List<AnchorUpdate> markers, Consumer<AnchorMarkerUpdatePayload> sender) {
        for (int start = 0; start < markers.size(); start += MAX_MARKERS_PER_PACKET) {
            int end = Math.min(start + MAX_MARKERS_PER_PACKET, markers.size());
            sender.accept(new AnchorMarkerUpdatePayload(false, markers.subList(start, end)));
        }
    }

    public static boolean requestTravel(ICommonPacketListener connection, AnchorAddress destination) {
        if (!connection.getConnection().isConnected() || !connection.hasChannel(AnchorTravelRequestPayload.TYPE)) {
            return false;
        }
        connection.send(new AnchorTravelRequestPayload(destination));
        return true;
    }

    public static boolean requestReorder(ICommonPacketListener connection, int containerId, int fromRow, int targetIndex) {
        if (!connection.getConnection().isConnected() || !connection.hasChannel(AnchorReorderPayload.TYPE)) {
            return false;
        }
        connection.send(new AnchorReorderPayload(containerId, fromRow, targetIndex));
        return true;
    }

}
