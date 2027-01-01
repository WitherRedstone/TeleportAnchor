package com.chinaex123.teleport_anchor.common.init;

import com.chinaex123.teleport_anchor.common.item.AnchorItem;
import com.chinaex123.teleport_anchor.TeleportAnchor;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface TAItems {
    DeferredRegister.Items ITEMS = DeferredRegister.createItems(TeleportAnchor.MODID);

    DeferredItem<BlockItem> ANCHOR_CLOSED = ITEMS.register("anchor_closed",
            () -> new AnchorItem(TABlocks.ANCHOR_CLOSED.get(), new Item.Properties(), false));
    DeferredItem<BlockItem> ANCHOR_OPEN = ITEMS.register("anchor_open",
            () -> new AnchorItem(TABlocks.ANCHOR_OPEN.get(), new Item.Properties(), true));

    static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
