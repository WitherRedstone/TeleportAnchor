package com.chinaex123.teleport_anchor.api;

import com.chinaex123.teleport_anchor.common.util.AnchorService;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

public interface AnchorApi {
    static AnchorApi get() {
        return AnchorService.INSTANCE;
    }

    Optional<AnchorMarker> findAnchor(MinecraftServer server, AnchorAddress address);

    List<AnchorMarker> anchors(MinecraftServer server);

    List<AnchorAddress> destinations(MinecraftServer server, AnchorAddress source);

    TeleportRules rules();

    default TeleportRules rules(ServerPlayer player, AnchorAddress destination) {
        boolean crossDimension = !player.level().dimension().equals(destination.dimension());
        double distance = crossDimension ? 0 : Math.sqrt(player.blockPosition().distSqr(destination.pos()));
        return rules().costFor(distance, crossDimension);
    }

    TeleportResult teleport(ServerPlayer player, AnchorAddress destination);
}
