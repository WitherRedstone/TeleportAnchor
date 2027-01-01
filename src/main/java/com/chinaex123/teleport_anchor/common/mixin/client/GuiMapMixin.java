package com.chinaex123.teleport_anchor.common.mixin.client;

import com.chinaex123.teleport_anchor.api.AnchorMarker;
import com.chinaex123.teleport_anchor.api.client.AnchorClientApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.map.element.HoveredMapElementHolder;
import xaero.map.gui.MapMouseButtonPress;
import xaero.map.gui.dropdown.rightclick.GuiRightClickMenu;

@Pseudo
@Mixin(targets = "xaero.map.gui.GuiMap", remap = false)
abstract class GuiMapMixin {
    @Shadow
    private HoveredMapElementHolder<?, ?> viewed;
    @Shadow
    private MapMouseButtonPress leftMouseButton;
    @Shadow
    private GuiRightClickMenu rightClickMenu;
    @Shadow
    private boolean overWaypointsMenu;
    @Unique
    private AnchorMarker teleportAnchor$pressed;
    @Unique
    private int teleportAnchor$cursorX;
    @Unique
    private int teleportAnchor$cursorY;

    @Inject(method = "render", at = @At("RETURN"))
    private void teleportAnchor$recordCursor(GuiGraphics graphics, int x, int y, float partialTick, CallbackInfo ci) {
        teleportAnchor$cursorX = x;
        teleportAnchor$cursorY = y;
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void teleportAnchor$beginClick(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 0) {
            return;
        }
        teleportAnchor$pressed = null;
        if (!cir.getReturnValue() && leftMouseButton.isDown && rightClickMenu == null && !overWaypointsMenu
                && viewed != null && viewed.getElement() instanceof AnchorMarker marker && marker.active()
                && Math.abs(x - teleportAnchor$cursorX) < 2 && Math.abs(y - teleportAnchor$cursorY) < 2) {
            teleportAnchor$pressed = marker;
        }
    }

    @Inject(method = "mapClicked", at = @At("HEAD"))
    private void teleportAnchor$travelOnClick(int button, int x, int y, CallbackInfo ci) {
        if (button != 0 || teleportAnchor$pressed == null) {
            return;
        }
        AnchorMarker marker = teleportAnchor$pressed;
        teleportAnchor$pressed = null;
        if (viewed != null && marker.equals(viewed.getElement())
                && AnchorClientApi.findAnchor(marker.address()).filter(AnchorMarker::active).isPresent()
                && AnchorClientApi.requestTeleport(marker.address())) {
            Minecraft.getInstance().setScreen(null);
        }
    }
}
