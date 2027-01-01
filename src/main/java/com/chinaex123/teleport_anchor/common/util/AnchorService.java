package com.chinaex123.teleport_anchor.common.util;

import com.chinaex123.teleport_anchor.api.*;
import com.chinaex123.teleport_anchor.common.config.TAServerConfig;
import com.chinaex123.teleport_anchor.data.anchor.AnchorIndex;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

public final class AnchorService implements AnchorApi {
    public static final AnchorApi INSTANCE = new AnchorService();

    private AnchorService() {
    }

    @Override
    public Optional<AnchorMarker> findAnchor(MinecraftServer server, AnchorAddress address) {
        if (server.getLevel(address.dimension()) == null) {
            return Optional.empty();
        }
        return AnchorIndex.get(server).findAnchor(address);
    }

    @Override
    public List<AnchorMarker> anchors(MinecraftServer server) {
        return AnchorIndex.get(server).snapshot(server);
    }

    @Override
    public List<AnchorAddress> destinations(MinecraftServer server, AnchorAddress source) {
        return AnchorIndex.get(server).destinations(server, source);
    }

    @Override
    public TeleportRules rules() {
        return TAServerConfig.rules();
    }

    @Override
    public TeleportResult teleport(ServerPlayer player, AnchorAddress destination) {
        return AnchorTravel.teleport(player, destination);
    }
}
