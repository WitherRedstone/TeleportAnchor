package com.chinaex123.teleport_anchor.data.anchor;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.AnchorMarker;
import com.chinaex123.teleport_anchor.common.config.TAServerConfig;
import com.chinaex123.teleport_anchor.common.network.AnchorUpdate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

public final class AnchorIndex extends SavedData {
    private static final Factory<AnchorIndex> FACTORY = new Factory<>(AnchorIndex::new, AnchorIndex::load, null);
    private final Map<AnchorAddress, AnchorMarker> anchors = new HashMap<>();
    private final Map<AnchorAddress, AnchorUpdate> changes = new HashMap<>();

    public static AnchorIndex get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, TeleportAnchor.MODID + "_anchors");
    }

    private static AnchorIndex load(CompoundTag data, HolderLookup.Provider registries) {
        AnchorIndex index = new AnchorIndex();
        ListTag entries = data.getList("Anchors", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            ResourceLocation dimension = ResourceLocation.tryParse(entry.getString("Dimension"));
            if (dimension != null && entry.contains("Pos", Tag.TAG_LONG)) {
                var address = new AnchorAddress(ResourceKey.create(Registries.DIMENSION, dimension),
                        BlockPos.of(entry.getLong("Pos")));
                boolean active = !entry.contains("Active") || entry.getBoolean("Active");
                index.anchors.put(address, new AnchorMarker(address, active));
            }
        }
        return index;
    }

    @Override
    public CompoundTag save(CompoundTag data, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        anchors.forEach((address, marker) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("Dimension", address.dimension().location().toString());
            entry.putLong("Pos", address.pos().asLong());
            entry.putBoolean("Active", marker.active());
            entries.add(entry);
        });
        data.put("Anchors", entries);
        return data;
    }

    public void set(AnchorAddress address, boolean active) {
        var marker = new AnchorMarker(address, active);
        if (!marker.equals(anchors.put(address, marker))) {
            changes.put(address, AnchorUpdate.present(marker));
            setDirty();
        }
    }

    public void remove(AnchorAddress address) {
        if (anchors.remove(address) != null) {
            changes.put(address, new AnchorUpdate(address, AnchorUpdate.State.REMOVED));
            setDirty();
        }
    }

    public Optional<AnchorMarker> findAnchor(AnchorAddress address) {
        return Optional.ofNullable(anchors.get(address));
    }

    public boolean isActive(AnchorAddress address) {
        AnchorMarker marker = anchors.get(address);
        return marker != null && marker.active();
    }

    public boolean hasAnchorWithin(ResourceKey<Level> dimension, BlockPos pos, int minimumDistance) {
        double minimumDistanceSquared = (double) minimumDistance * minimumDistance;
        for (AnchorAddress address : anchors.keySet()) {
            if (address.dimension().equals(dimension)) {
                double dx = (double) address.pos().getX() - pos.getX();
                double dz = (double) address.pos().getZ() - pos.getZ();
                if (dx * dx + dz * dz < minimumDistanceSquared) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<AnchorAddress> destinations(MinecraftServer server, AnchorAddress source) {
        boolean crossDimension = TAServerConfig.ALLOW_CROSS_DIMENSION.get();
        return anchors.values().stream()
                .filter(AnchorMarker::active)
                .map(AnchorMarker::address)
                .filter(anchor -> !anchor.equals(source)
                        && (crossDimension || anchor.dimension().equals(source.dimension()))
                        && server.getLevel(anchor.dimension()) != null)
                .sorted(Comparator
                        .comparing((AnchorAddress anchor) -> !anchor.dimension().equals(source.dimension()))
                        .thenComparing(anchor -> anchor.dimension().location())
                        .thenComparingDouble(anchor -> anchor.pos().distSqr(source.pos()))
                        .thenComparing(AnchorAddress::pos))
                .toList();
    }

    public List<AnchorMarker> snapshot(MinecraftServer server) {
        return anchors.values().stream()
                .filter(marker -> server.getLevel(marker.address().dimension()) != null)
                .toList();
    }

    public List<AnchorUpdate> drainChanges() {
        List<AnchorUpdate> pending = List.copyOf(changes.values());
        changes.clear();
        return pending;
    }
}
