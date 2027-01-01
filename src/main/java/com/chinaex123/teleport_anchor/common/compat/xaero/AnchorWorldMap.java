package com.chinaex123.teleport_anchor.common.compat.xaero;

import com.chinaex123.teleport_anchor.api.AnchorMarker;
import com.chinaex123.teleport_anchor.api.client.AnchorClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import xaero.lib.client.gui.widget.Tooltip;
import xaero.map.WorldMap;
import xaero.map.element.render.*;
import xaero.map.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;

import java.util.Iterator;

public final class AnchorWorldMap extends ElementRenderer<AnchorMarker, AnchorWorldMap.Context, AnchorWorldMap> {
    private static final int WIDTH = 16;
    private static final int HEIGHT = 24;

    private AnchorWorldMap() {
        super(new Context(), new Provider(), new Reader());
    }

    public static boolean register() {
        if (WorldMap.mapElementRenderHandler == null) {
            return false;
        }
        WorldMap.mapElementRenderHandler.add(new AnchorWorldMap());
        return true;
    }

    @Override
    public int getOrder() {
        return 250;
    }

    @Override
    public boolean shouldBeDimScaled() {
        return false;
    }

    @Override
    public boolean shouldRender(ElementRenderLocation location, boolean shadow) {
        return location == ElementRenderLocation.WORLD_MAP && !shadow;
    }

    @Override
    public void preRender(ElementRenderInfo info, MultiBufferSource.BufferSource buffers,
                          MultiTextureRenderTypeRendererProvider textures, boolean shadow) {
        context.dimension = info.mapDimension;
    }

    @Override
    public void postRender(ElementRenderInfo info, MultiBufferSource.BufferSource buffers,
                           MultiTextureRenderTypeRendererProvider textures, boolean shadow) {
    }

    @Override
    public void renderElementShadow(AnchorMarker marker, boolean hovered, float scale, double x, double z,
                                    ElementRenderInfo info, GuiGraphics graphics, MultiBufferSource.BufferSource buffers,
                                    MultiTextureRenderTypeRendererProvider textures) {
    }

    @Override
    public boolean renderElement(AnchorMarker marker, boolean hovered, double depth, float scale, double x, double z,
                                 ElementRenderInfo info, GuiGraphics graphics, MultiBufferSource.BufferSource buffers,
                                 MultiTextureRenderTypeRendererProvider textures) {
        AnchorMapIcon.draw(graphics, marker, WIDTH, HEIGHT, x, z, depth);
        return true;
    }

    static final class Context {
        private ResourceKey<Level> dimension;
    }

    private static final class Provider extends ElementRenderProvider<AnchorMarker, Context> {
        private Iterator<AnchorMarker> markers;

        @Override
        public void begin(ElementRenderLocation location, Context context) {
            markers = AnchorClientApi.anchors(context.dimension).iterator();
        }

        @Override
        public boolean hasNext(ElementRenderLocation location, Context context) {
            return markers.hasNext();
        }

        @Override
        public AnchorMarker getNext(ElementRenderLocation location, Context context) {
            return markers.next();
        }

        @Override
        public void end(ElementRenderLocation location, Context context) {
            markers = null;
        }
    }

    private static final class Reader extends ElementReader<AnchorMarker, Context, AnchorWorldMap> {
        @Override
        public boolean isHidden(AnchorMarker marker, Context context) {
            return !marker.address().dimension().equals(context.dimension);
        }

        @Override
        public double getRenderX(AnchorMarker marker, Context context, float partialTick) {
            return marker.address().pos().getX() + .5;
        }

        @Override
        public double getRenderZ(AnchorMarker marker, Context context, float partialTick) {
            return marker.address().pos().getZ() + .5;
        }

        @Override
        public int getInteractionBoxLeft(AnchorMarker marker, Context context, float partialTick) {
            return -WIDTH / 2;
        }

        @Override
        public int getInteractionBoxRight(AnchorMarker marker, Context context, float partialTick) {
            return WIDTH / 2;
        }

        @Override
        public int getInteractionBoxTop(AnchorMarker marker, Context context, float partialTick) {
            return -HEIGHT / 2;
        }

        @Override
        public int getInteractionBoxBottom(AnchorMarker marker, Context context, float partialTick) {
            return HEIGHT / 2;
        }

        @Override
        public int getRenderBoxLeft(AnchorMarker marker, Context context, float partialTick) {
            return -WIDTH / 2;
        }

        @Override
        public int getRenderBoxRight(AnchorMarker marker, Context context, float partialTick) {
            return WIDTH / 2;
        }

        @Override
        public int getRenderBoxTop(AnchorMarker marker, Context context, float partialTick) {
            return -HEIGHT / 2;
        }

        @Override
        public int getRenderBoxBottom(AnchorMarker marker, Context context, float partialTick) {
            return HEIGHT / 2;
        }

        @Override
        public int getLeftSideLength(AnchorMarker marker, Minecraft minecraft) {
            return 0;
        }

        @Override
        public String getMenuName(AnchorMarker marker) {
            return getFilterName(marker);
        }

        @Override
        public String getFilterName(AnchorMarker marker) {
            return Component.translatable("gui.teleport_anchor.title").getString();
        }

        @Override
        public int getMenuTextFillLeftPadding(AnchorMarker marker) {
            return 0;
        }

        @Override
        public int getRightClickTitleBackgroundColor(AnchorMarker marker) {
            return 0;
        }

        @Override
        public boolean shouldScaleBoxWithOptionalScale() {
            return false;
        }

        @Override
        public boolean isRightClickValid(AnchorMarker marker) {
            return false;
        }

        @Override
        public boolean isInteractable(ElementRenderLocation location, AnchorMarker marker) {
            return location == ElementRenderLocation.WORLD_MAP;
        }

        @Override
        public Tooltip getTooltip(AnchorMarker marker, Context context, boolean inList) {
            String key = marker.active() ? "map.teleport_anchor.active" : "map.teleport_anchor.inactive";
            return new Tooltip(Component.translatable(key));
        }
    }
}
