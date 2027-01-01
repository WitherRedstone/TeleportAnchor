package com.chinaex123.teleport_anchor.data.anchor;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.api.AnchorAddress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Each player's preferred mode and order belong to the current world. */
public final class AnchorSortData extends SavedData {
    private static final Factory<AnchorSortData> FACTORY = new Factory<>(AnchorSortData::new, AnchorSortData::load, null);
    private final Map<UUID, PlayerOrder> players = new HashMap<>();

    public static AnchorSortData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, TeleportAnchor.MODID + "_sort");
    }

    private static AnchorSortData load(CompoundTag data, HolderLookup.Provider registries) {
        AnchorSortData result = new AnchorSortData();
        ListTag players = data.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < players.size(); i++) {
            CompoundTag entry = players.getCompound(i);
            if (!entry.hasUUID("Player")) {
                continue;
            }
            PlayerOrder order = new PlayerOrder();
            order.manual = entry.getBoolean("Manual");
            ListTag addresses = entry.getList("Order", Tag.TAG_COMPOUND);
            LinkedHashSet<AnchorAddress> unique = new LinkedHashSet<>();
            for (int j = 0; j < addresses.size(); j++) {
                CompoundTag address = addresses.getCompound(j);
                ResourceLocation dimension = ResourceLocation.tryParse(address.getString("Dimension"));
                if (dimension != null && address.contains("Pos", Tag.TAG_LONG)) {
                    unique.add(new AnchorAddress(ResourceKey.create(Registries.DIMENSION, dimension),
                            BlockPos.of(address.getLong("Pos"))));
                }
            }
            order.addresses.addAll(unique);
            result.players.put(entry.getUUID("Player"), order);
        }
        return result;
    }

    @Override
    public CompoundTag save(CompoundTag data, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        players.forEach((player, order) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", player);
            entry.putBoolean("Manual", order.manual);
            ListTag addresses = new ListTag();
            for (AnchorAddress address : order.addresses) {
                CompoundTag saved = new CompoundTag();
                saved.putString("Dimension", address.dimension().location().toString());
                saved.putLong("Pos", address.pos().asLong());
                addresses.add(saved);
            }
            entry.put("Order", addresses);
            entries.add(entry);
        });
        data.put("Players", entries);
        return data;
    }

    public boolean manualSort(UUID player) {
        PlayerOrder order = players.get(player);
        return order != null && order.manual;
    }

    public void toggle(UUID player, List<AnchorAddress> automatic) {
        PlayerOrder order = players.computeIfAbsent(player, ignored -> new PlayerOrder());
        order.manual = !order.manual;
        if (order.manual) {
            appendNew(order, automatic);
        }
        setDirty();
    }

    public List<AnchorAddress> destinations(UUID player, List<AnchorAddress> automatic) {
        PlayerOrder order = players.get(player);
        if (order == null || !order.manual) {
            return automatic;
        }
        if (appendNew(order, automatic)) {
            setDirty();
        }
        var available = new HashSet<>(automatic);
        return order.addresses.stream().filter(available::contains).toList();
    }

    public void setOrder(UUID player, List<AnchorAddress> visibleOrder) {
        PlayerOrder order = players.get(player);
        if (order == null || !order.manual) {
            return;
        }
        // Keep hidden anchors (including the current source) in their existing slots.
        var visible = new HashSet<>(visibleOrder);
        var replacements = visibleOrder.iterator();
        List<AnchorAddress> merged = new ArrayList<>(order.addresses.size());
        for (AnchorAddress address : order.addresses) {
            merged.add(visible.contains(address) ? replacements.next() : address);
        }
        replacements.forEachRemaining(merged::add);
        if (!merged.equals(order.addresses)) {
            order.addresses.clear();
            order.addresses.addAll(merged);
            setDirty();
        }
    }

    private static boolean appendNew(PlayerOrder order, List<AnchorAddress> automatic) {
        var known = new HashSet<>(order.addresses);
        boolean changed = false;
        for (AnchorAddress address : automatic) {
            if (known.add(address)) {
                order.addresses.add(address);
                changed = true;
            }
        }
        return changed;
    }

    private static final class PlayerOrder {
        private boolean manual;
        private final List<AnchorAddress> addresses = new ArrayList<>();
    }
}
