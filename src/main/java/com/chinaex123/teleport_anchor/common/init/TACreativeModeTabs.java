package com.chinaex123.teleport_anchor.common.init;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public interface TACreativeModeTabs {

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(TAItems.ANCHOR_CLOSED);
        }
    }

    static void register(IEventBus bus) {
        bus.addListener(TACreativeModeTabs::addCreativeItems);
    }
}
