package com.chinaex123.teleport_anchor.common.init;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.common.menu.AnchorMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface TAMenuTypes {
    DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, TeleportAnchor.MODID);

    DeferredHolder<MenuType<?>, MenuType<AnchorMenu>> ANCHOR =
            MENU_TYPES.register("anchor", () -> IMenuTypeExtension.create(AnchorMenu::fromNetwork));

    static void register(IEventBus bus) {
        MENU_TYPES.register(bus);
    }
}
