package com.chinaex123.teleport_anchor.common.init;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.common.block.AnchorBlock;
import com.chinaex123.teleport_anchor.common.block.AnchorPartBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public interface TABlocks {
    DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TeleportAnchor.MODID);

    DeferredBlock<AnchorBlock> ANCHOR_CLOSED =
            BLOCKS.register("anchor_closed", () -> new AnchorBlock(false, properties()));
    DeferredBlock<AnchorBlock> ANCHOR_OPEN =
            BLOCKS.register("anchor_open", () -> new AnchorBlock(true, properties().lightLevel(state -> 9)));
    DeferredBlock<AnchorPartBlock> ANCHOR_PART =
            BLOCKS.register("anchor_part", () -> new AnchorPartBlock(properties().noLootTable()));

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                .strength(2.5F, 6.0F)
                .sound(SoundType.COPPER).noOcclusion()
                .pushReaction(PushReaction.BLOCK);
    }

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
