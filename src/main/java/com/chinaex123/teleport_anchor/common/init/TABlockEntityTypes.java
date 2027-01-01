package com.chinaex123.teleport_anchor.common.init;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.common.blockentity.AnchorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface TABlockEntityTypes {
    DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TeleportAnchor.MODID);

    DeferredHolder<BlockEntityType<?>, BlockEntityType<AnchorBlockEntity>> ANCHOR = BLOCK_ENTITY_TYPES.register("anchor",
            () -> BlockEntityType.Builder.of(
                    AnchorBlockEntity::new, TABlocks.ANCHOR_CLOSED.get(), TABlocks.ANCHOR_OPEN.get()
            ).build(null));

    static void register(IEventBus bus) {
        BLOCK_ENTITY_TYPES.register(bus);
    }
}
