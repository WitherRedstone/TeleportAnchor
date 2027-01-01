package com.chinaex123.teleport_anchor.client.renderer.blockentity;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.common.block.AnchorBlock;
import com.chinaex123.teleport_anchor.common.blockentity.AnchorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public final class AnchorBlockEntityRenderer extends GeoBlockRenderer<AnchorBlockEntity> {
    public AnchorBlockEntityRenderer() {
        super(new Model());
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public void preRender(PoseStack pose, AnchorBlockEntity entity, BakedGeoModel model, MultiBufferSource buffers,
                          VertexConsumer vertices, boolean reRender, float partialTick, int light, int overlay, int color) {
        boolean large = AnchorBlock.isLarge(entity.getBlockState());
        withScale(large ? 1 : 1 / AnchorBlock.MODEL_SCALE);
        super.preRender(pose, entity, model, buffers, vertices, reRender, partialTick, light, overlay, color);
        if (large && !reRender) {
            pose.translate(.5, 0, .5);
        }
    }

    @Override
    public AABB getRenderBoundingBox(AnchorBlockEntity entity) {
        AABB block = new AABB(entity.getBlockPos());
        if (AnchorBlock.isLarge(entity.getBlockState())) {
            int reach = AnchorBlock.FOOTPRINT_SIZE - 1;
            return block.expandTowards(reach, AnchorBlock.HEIGHT - 1, reach).inflate(.15);
        }
        return block.expandTowards(0, 1.2, 0).inflate(.15);
    }

    private static final class Model extends GeoModel<AnchorBlockEntity> {
        @Override
        public ResourceLocation getModelResource(AnchorBlockEntity entity) {
            return TeleportAnchor.id(entity.isOpen() ? "geo/anchor_open.geo.json" : "geo/anchor_closed.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(AnchorBlockEntity entity) {
            return TeleportAnchor.id(entity.isOpen() ? "textures/block/anchor_open.png" : "textures/block/anchor_closed.png");
        }

        @Override
        public ResourceLocation getAnimationResource(AnchorBlockEntity entity) {
            return TeleportAnchor.id(entity.isOpen() ? "animations/anchor_open.animation.json" : "animations/anchor_closed.animation.json");
        }

        @Override
        public RenderType getRenderType(AnchorBlockEntity entity, ResourceLocation texture) {
            return RenderType.entityCutoutNoCull(texture);
        }
    }
}
