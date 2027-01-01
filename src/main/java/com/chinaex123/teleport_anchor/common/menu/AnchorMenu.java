package com.chinaex123.teleport_anchor.common.menu;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.api.AnchorApi;
import com.chinaex123.teleport_anchor.common.init.TABlocks;
import com.chinaex123.teleport_anchor.common.init.TAMenuTypes;
import com.chinaex123.teleport_anchor.common.network.TANetwork;
import com.chinaex123.teleport_anchor.data.anchor.AnchorIndex;
import com.chinaex123.teleport_anchor.data.anchor.AnchorSortData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class AnchorMenu extends AbstractContainerMenu {
    public static final int PAGE_SIZE = 6;
    public static final int PREVIOUS = 100;
    public static final int NEXT = 101;
    public static final int SORT = 102;

    private static final Component TITLE = Component.translatable("gui.teleport_anchor.title");
    private final AnchorAddress source;
    private final List<AnchorAddress> entries;
    private final int page;
    private final int pages;
    private final int totalEntries;
    private final boolean manualSort;
    private final DataSlot status = DataSlot.standalone();

    private AnchorMenu(int id, AnchorAddress source, List<AnchorAddress> entries, int page, int pages,
                       int totalEntries, boolean manualSort) {
        super(TAMenuTypes.ANCHOR.get(), id);
        this.source = source;
        this.entries = entries;
        this.page = page;
        this.pages = pages;
        this.totalEntries = totalEntries;
        this.manualSort = manualSort;
        addDataSlot(status);
    }

    public static AnchorMenu fromNetwork(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        AnchorAddress source = TANetwork.ADDRESS_CODEC.decode(data);
        int page = data.readVarInt();
        int pages = data.readVarInt();
        int totalEntries = data.readVarInt();
        boolean manualSort = data.readBoolean();
        List<AnchorAddress> entries = data.readCollection(ignored -> new java.util.ArrayList<>(PAGE_SIZE),
                TANetwork.ADDRESS_CODEC::decode);
        return new AnchorMenu(id, source, List.copyOf(entries), page, pages, totalEntries, manualSort);
    }

    public static void open(ServerPlayer player, BlockPos pos, int requestedPage) {
        AnchorAddress source = new AnchorAddress(player.level().dimension(), pos);
        var server = player.serverLevel().getServer();
        AnchorIndex.get(server).set(source, true);
        AnchorSortData sorting = AnchorSortData.get(server);
        List<AnchorAddress> destinations = sorting.destinations(player.getUUID(),
                AnchorApi.get().destinations(server, source));
        boolean manualSort = sorting.manualSort(player.getUUID());
        int pages = Math.max(1, Math.ceilDiv(destinations.size(), PAGE_SIZE));
        int page = Math.clamp(requestedPage, 0, pages - 1);
        int first = page * PAGE_SIZE;
        List<AnchorAddress> entries = List.copyOf(destinations.subList(first,
                Math.min(first + PAGE_SIZE, destinations.size())));

        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) ->
                new AnchorMenu(id, source, entries, page, pages, destinations.size(), manualSort), TITLE), data -> {
            TANetwork.ADDRESS_CODEC.encode(data, source);
            data.writeVarInt(page);
            data.writeVarInt(pages);
            data.writeVarInt(destinations.size());
            data.writeBoolean(manualSort);
            data.writeCollection(entries, TANetwork.ADDRESS_CODEC::encode);
        });
    }

    public AnchorAddress source() {
        return source;
    }

    public List<AnchorAddress> entries() {
        return entries;
    }

    public int page() {
        return page;
    }

    public int pages() {
        return pages;
    }

    public int totalEntries() {
        return totalEntries;
    }

    public boolean manualSort() {
        return manualSort;
    }

    public int status() {
        return status.get();
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().dimension().equals(source.dimension())
                && player.distanceToSqr(Vec3.atCenterOf(source.pos())) <= 64
                && player.level().getBlockState(source.pos()).is(TABlocks.ANCHOR_OPEN.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer serverPlayer) || !stillValid(player)) {
            return false;
        }
        if (button == PREVIOUS && page > 0) {
            open(serverPlayer, source.pos(), page - 1);
            return true;
        }
        if (button == NEXT && page + 1 < pages) {
            open(serverPlayer, source.pos(), page + 1);
            return true;
        }
        if (button == SORT) {
            var server = serverPlayer.serverLevel().getServer();
            AnchorSortData.get(server).toggle(player.getUUID(), AnchorApi.get().destinations(server, source));
            open(serverPlayer, source.pos(), page);
            return true;
        }
        if (button < 0 || button >= entries.size()) {
            return false;
        }
        status.set(AnchorApi.get().teleport(serverPlayer, entries.get(button)).ordinal());
        return true;
    }

    public void reorder(ServerPlayer player, int fromRow, int targetIndex) {
        if (player.containerMenu != this || !stillValid(player)) {
            return;
        }
        var server = player.serverLevel().getServer();
        AnchorSortData sorting = AnchorSortData.get(server);
        if (!manualSort || !sorting.manualSort(player.getUUID())
                || fromRow < 0 || fromRow >= entries.size()
                || targetIndex < 0 || targetIndex >= totalEntries) {
            open(player, source.pos(), page);
            return;
        }
        List<AnchorAddress> current = sorting.destinations(player.getUUID(),
                AnchorApi.get().destinations(server, source));
        int first = page * PAGE_SIZE;
        if (current.size() != totalEntries
                || !current.subList(first, Math.min(first + PAGE_SIZE, current.size())).equals(entries)) {
            open(player, source.pos(), page);
            return;
        }
        List<AnchorAddress> reordered = new ArrayList<>(current);
        AnchorAddress moved = reordered.remove(first + fromRow);
        reordered.add(targetIndex, moved);
        sorting.setOrder(player.getUUID(), reordered);
        open(player, source.pos(), targetIndex / PAGE_SIZE);
    }
}
