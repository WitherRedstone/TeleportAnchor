package com.chinaex123.teleport_anchor.common.blockentity;

import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.common.block.AnchorBlock;
import com.chinaex123.teleport_anchor.common.init.TABlockEntityTypes;
import com.chinaex123.teleport_anchor.common.init.TABlocks;
import com.chinaex123.teleport_anchor.data.anchor.AnchorIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class AnchorBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final RawAnimation CLOSED_IDLE = RawAnimation.begin().thenLoop("animation.anchor_closed.idle");
    private static final RawAnimation ACTIVATE = RawAnimation.begin().thenPlayAndHold("animation.anchor_closed.activate");
    private static final RawAnimation OPEN_IDLE = RawAnimation.begin().thenLoop("animation.anchor_open.hover");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public AnchorBlockEntity(BlockPos pos, BlockState state) {
        super(TABlockEntityTypes.ANCHOR.get(), pos, state);
    }

    @Override
    public void onLoad() {
        if (level instanceof ServerLevel serverLevel && serverLevel.getServer().overworld() != null) {
            AnchorIndex.get(serverLevel.getServer()).set(new AnchorAddress(level.dimension(), worldPosition), isOpen());
        }
    }

    public boolean isOpen() {
        return getBlockState().is(TABlocks.ANCHOR_OPEN.get());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "anchor", 0, state -> {
            if (isOpen()) {
                return state.setAndContinue(OPEN_IDLE);
            }
            if (getBlockState().getValue(AnchorBlock.ACTIVATING)) {
                return state.setAndContinue(ACTIVATE);
            }
            return state.setAndContinue(CLOSED_IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
