package com.chinaex123.teleport_anchor.api.client;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.AnchorMarker;
import com.chinaex123.teleport_anchor.client.map.AnchorMapState;
import com.chinaex123.teleport_anchor.common.network.TANetwork;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public final class AnchorClientApi {

    public static Optional<AnchorMarker> findAnchor(AnchorAddress address) {
        return AnchorMapState.findAnchor(address);
    }

    public static List<AnchorMarker> anchors(ResourceKey<Level> dimension) {
        return AnchorMapState.anchors(dimension);
    }

    public static boolean requestTeleport(AnchorAddress destination) {
        var connection = Minecraft.getInstance().getConnection();
        return connection != null && TANetwork.requestTravel(connection, destination);
    }
}
