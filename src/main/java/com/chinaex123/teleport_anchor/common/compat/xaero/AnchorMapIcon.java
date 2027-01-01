package com.chinaex123.teleport_anchor.common.compat.xaero;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.api.AnchorMarker;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

final class AnchorMapIcon {
    private static final ResourceLocation ACTIVE = TeleportAnchor.id("textures/gui/map/anchor_active.png");
    private static final ResourceLocation INACTIVE = TeleportAnchor.id("textures/gui/map/anchor_inactive.png");

    static void draw(GuiGraphics graphics, AnchorMarker marker, int width, int height, double x, double y, double depth) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, depth);
        RenderSystem.enableBlend();
        graphics.blit(marker.active() ? ACTIVE : INACTIVE, -width / 2, -height / 2,
                width, height, 0F, 0F, 32, 48, 32, 48);
        pose.popPose();
    }
}
