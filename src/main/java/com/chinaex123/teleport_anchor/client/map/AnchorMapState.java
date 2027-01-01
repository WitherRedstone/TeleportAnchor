package com.chinaex123.teleport_anchor.client.map;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.AnchorMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.*;

public final class AnchorMapState {
    private static final Map<ResourceKey<Level>, DimensionMarkers> DIMENSIONS = new HashMap<>();

    private AnchorMapState() {}

    public static void clear() {
        DIMENSIONS.clear();
    }

    public static void put(AnchorMarker marker) {
        var address = marker.address();
        var dimension = DIMENSIONS.computeIfAbsent(address.dimension(), key -> new DimensionMarkers());
        if (!marker.equals(dimension.markers.put(address.pos(), marker))) {
            dimension.snapshot = null;
        }
    }

    public static void remove(AnchorAddress address) {
        var dimension = DIMENSIONS.get(address.dimension());
        if (dimension != null && dimension.markers.remove(address.pos()) != null) {
            dimension.snapshot = null;
            if (dimension.markers.isEmpty()) {
                DIMENSIONS.remove(address.dimension());
            }
        }
    }

    public static List<AnchorMarker> anchors(ResourceKey<Level> dimension) {
        var markers = DIMENSIONS.get(dimension);
        return markers == null ? List.of() : markers.snapshot();
    }

    public static Optional<AnchorMarker> findAnchor(AnchorAddress address) {
        var dimension = DIMENSIONS.get(address.dimension());
        return dimension == null ? Optional.empty() : Optional.ofNullable(dimension.markers.get(address.pos()));
    }

    private static final class DimensionMarkers {
        private final Map<BlockPos, AnchorMarker> markers = new LinkedHashMap<>();
        private List<AnchorMarker> snapshot;

        private List<AnchorMarker> snapshot() {
            if (snapshot == null) {
                snapshot = List.copyOf(markers.values());
            }
            return snapshot;
        }
    }
}
