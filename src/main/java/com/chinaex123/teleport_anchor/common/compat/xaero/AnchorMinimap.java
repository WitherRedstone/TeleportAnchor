package com.chinaex123.teleport_anchor.common.compat.xaero;

import com.chinaex123.teleport_anchor.api.AnchorMarker;
import com.chinaex123.teleport_anchor.api.client.AnchorClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import xaero.common.HudMod;
import xaero.common.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.hud.minimap.element.render.*;

import java.util.Iterator;

public final class AnchorMinimap extends MinimapElementRenderer<AnchorMarker, AnchorMinimap.Context> {
    private static final int WIDTH = 10;
    private static final int HEIGHT = 16;

    private AnchorMinimap() {
        super(new Reader(), new Provider(), new Context());
    }

    public static boolean register() {
        HudMod minimapMod = HudMod.INSTANCE;
        if (minimapMod == null || minimapMod.getMinimap() == null) {
            return false;
        }
        minimapMod.getMinimap().getOverMapRendererHandler().add(new AnchorMinimap());
        return true;
    }

    @Override
    public int getOrder() {
        return 250;
    }

    @Override
    public boolean shouldRender(MinimapElementRenderLocation location) {
        return location == MinimapElementRenderLocation.OVER_MINIMAP;
    }

    @Override
    public void preRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource buffers,
                          MultiTextureRenderTypeRendererProvider textures) {
        context.dimension = info.mapDimension;
    }

    @Override
    public void postRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource buffers,
                           MultiTextureRenderTypeRendererProvider textures) {
    }

    @Override
    public boolean renderElement(AnchorMarker marker, boolean highlighted, boolean outside, double depth,
                                 float scale, double x, double z, MinimapElementRenderInfo info,
                                 GuiGraphics graphics, MultiBufferSource.BufferSource buffers) {
        if (outside) {
            return false;
        }
        AnchorMapIcon.draw(graphics, marker, WIDTH, HEIGHT, x, z, depth);
        return true;
    }

    static final class Context {
        private ResourceKey<Level> dimension;
    }

    private static final class Provider extends MinimapElementRenderProvider<AnchorMarker, Context> {
        private Iterator<AnchorMarker> markers;

        @Override
        public void begin(MinimapElementRenderLocation location, Context context) {
            markers = AnchorClientApi.anchors(context.dimension).iterator();
        }

        @Override
        public boolean hasNext(MinimapElementRenderLocation location, Context context) {
            return markers.hasNext();
        }

        @Override
        public AnchorMarker getNext(MinimapElementRenderLocation location, Context context) {
            return markers.next();
        }

        @Override
        public void end(MinimapElementRenderLocation location, Context context) {
            markers = null;
        }
    }

    private static final class Reader extends MinimapElementReader<AnchorMarker, Context> {
        @Override
        public boolean isHidden(AnchorMarker marker, Context context) {
            return false;
        }

        @Override
        public double getRenderX(AnchorMarker marker, Context context, float partialTick) {
            return marker.address().pos().getX() + .5;
        }

        @Override
        public double getRenderY(AnchorMarker marker, Context context, float partialTick) {
            return marker.address().pos().getY();
        }

        @Override
        public double getRenderZ(AnchorMarker marker, Context context, float partialTick) {
            return marker.address().pos().getZ() + .5;
        }

        @Override
        public double getCoordinateScale(AnchorMarker marker, Context context, MinimapElementRenderInfo info) {
            return info.backgroundCoordinateScale;
        }

        @Override
        public int getInteractionBoxLeft(AnchorMarker marker, Context context, float partialTick) {
            return 0;
        }

        @Override
        public int getInteractionBoxRight(AnchorMarker marker, Context context, float partialTick) {
            return 0;
        }

        @Override
        public int getInteractionBoxTop(AnchorMarker marker, Context context, float partialTick) {
            return 0;
        }

        @Override
        public int getInteractionBoxBottom(AnchorMarker marker, Context context, float partialTick) {
            return 0;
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
            return "";
        }

        @Override
        public String getFilterName(AnchorMarker marker) {
            return "";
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
    }
}
