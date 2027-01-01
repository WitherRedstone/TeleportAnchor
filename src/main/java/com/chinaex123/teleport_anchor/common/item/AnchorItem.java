package com.chinaex123.teleport_anchor.common.item;

import com.chinaex123.teleport_anchor.common.block.AnchorPartBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.List;

public final class AnchorItem extends BlockItem {
    private final boolean open;

    public AnchorItem(Block block, Properties properties, boolean open) {
        super(block, properties);
        this.open = open;
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        Level level = context.getLevel();
        BlockPos anchor = context.getClickedPos();
        var player = context.getPlayer();
        CollisionContext collision = player == null ? CollisionContext.empty() : CollisionContext.of(player);

        for (int index = 1; index < AnchorPartBlock.CELL_COUNT; index++) {
            BlockPos pos = AnchorPartBlock.partPosition(anchor, index);
            if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || (player != null && !level.mayInteract(player, pos)) || !level.isEmptyBlock(pos)
                    || !level.isUnobstructed(AnchorPartBlock.partState(index), pos, collision)) {
                return false;
            }
        }

        BlockState previous = level.getBlockState(anchor);
        if (!super.placeBlock(context, state)) {
            return false;
        }

        for (int index = 1; index < AnchorPartBlock.CELL_COUNT; index++) {
            BlockPos pos = AnchorPartBlock.partPosition(anchor, index);
            if (!level.isEmptyBlock(pos) || !level.setBlock(pos, AnchorPartBlock.partState(index), Block.UPDATE_ALL)) {
                if (level.getBlockState(anchor).is(getBlock())) {
                    level.setBlock(anchor, previous, Block.UPDATE_ALL);
                }
                AnchorPartBlock.removeParts(level, anchor);
                return false;
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(open ? "tooltip.teleport_anchor.open" : "tooltip.teleport_anchor.closed")
                .withStyle(open ? ChatFormatting.AQUA : ChatFormatting.GRAY));
    }
}
