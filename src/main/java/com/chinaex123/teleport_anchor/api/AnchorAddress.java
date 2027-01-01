package com.chinaex123.teleport_anchor.api;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Objects;

public record AnchorAddress(ResourceKey<Level> dimension, BlockPos pos) {
    public AnchorAddress {
        Objects.requireNonNull(dimension, "dimension");
        pos = Objects.requireNonNull(pos, "pos").immutable();
    }
}
