package com.chinaex123.teleport_anchor.client.screen;

import com.chinaex123.teleport_anchor.TeleportAnchor;
import com.chinaex123.teleport_anchor.api.AnchorAddress;
import com.chinaex123.teleport_anchor.common.menu.AnchorMenu;
import com.chinaex123.teleport_anchor.common.network.TANetwork;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AnchorScreen extends AbstractContainerScreen<AnchorMenu> {
    private static final int PANEL_WIDTH = 304;
    private static final int PANEL_HEIGHT = 239;
    private static final int TEXTURE_SCALE = 2;
    private static final ResourceLocation PANEL = TeleportAnchor.id("textures/gui/anchor/panel.png");
    private static final ResourceLocation CONTROLS = TeleportAnchor.id("textures/gui/anchor/controls.png");
    private static final Sprite DESTINATION = new Sprite(0, 0, 276, 22, 24);
    private static final Sprite PREVIOUS = new Sprite(0, 100, 23, 21, 23);
    private static final Sprite NEXT = new Sprite(25, 100, 23, 21, 23);
    private static final Sprite TRAVEL = new Sprite(52, 100, 104, 21, 23);
    private static final Sprite EMPTY = new Sprite(160, 100, 32, 32, 0);
    private static final int SORT_WIDTH = 78;
    private static final int INK = 0xfff3ead6;
    private static final int MUTED = 0xffa9ccd1;

    private int selected = -1;
    private Button travel;
    private Button previous;
    private Button next;
    private final List<DestinationButton> destinations = new ArrayList<>();
    private int pressedRow = -1;
    private int dropIndex = -1;
    private double pressX;
    private double pressY;
    private double dragOffsetY;
    private boolean dragging;
    private boolean awaitingReorder;
    private Component travelHint;

    public AnchorScreen(AnchorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = PANEL_WIDTH;
        imageHeight = PANEL_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        destinations.clear();
        clearDrag();
        for (int i = 0; i < menu.entries().size(); i++) {
            int row = i;
            AnchorAddress destination = menu.entries().get(row);
            destinations.add(addRenderableWidget(new DestinationButton(leftPos + 14,
                    topPos + 54 + row * DESTINATION.stateHeight(), row, destination)));
        }
        previous = addRenderableWidget(footer(14, PREVIOUS, "previous",
                () -> sendButton(AnchorMenu.PREVIOUS), false));
        previous.active = menu.page() > 0;
        next = addRenderableWidget(footer(77, NEXT, "next",
                () -> sendButton(AnchorMenu.NEXT), false));
        next.active = menu.page() + 1 < menu.pages();
        String mode = menu.manualSort() ? "manual" : "automatic";
        Button sort = addRenderableWidget(footer(104, TRAVEL, "sort." + mode,
                () -> sendButton(AnchorMenu.SORT), true, SORT_WIDTH));
        sort.setTooltip(Tooltip.create(Component.translatable("gui.teleport_anchor.sort." + mode + ".tooltip")));
        travel = addRenderableWidget(footer(186, TRAVEL, "travel", () -> sendButton(selected), true));
        travelHint = null;
        updateTravel();
        if (awaitingReorder) {
            children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                    .forEach(button -> button.active = false);
        }
    }

    private Button footer(int x, Sprite sprite, String key, Runnable action, boolean showLabel) {
        return footer(x, sprite, key, action, showLabel, sprite.width());
    }

    private Button footer(int x, Sprite sprite, String key, Runnable action, boolean showLabel, int width) {
        Component label = Component.translatable("gui.teleport_anchor." + key);
        return new Button(Button.builder(label, button -> action.run())
                .bounds(leftPos + x, topPos + 205, width, sprite.height())) {
            @Override
            protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                int state = active ? (isHoveredOrFocused() ? 1 : 0) : 2;
                sprite.draw(graphics, getX(), getY(), state, getWidth());
                if (showLabel) {
                    graphics.drawCenteredString(font, getMessage(), getX() + getWidth() / 2,
                            getY() + 7, active ? INK : 0xff899ca2);
                }
            }
        };
    }

    private void sendButton(int id) {
        if (id >= 0 && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        updateTravel();
    }

    private boolean hasCostQuote() {
        return selected >= 0 && selected < menu.entries().size() && menu.selectedRow() == selected;
    }

    private Component costText() {
        if (selected < 0) {
            return Component.translatable("gui.teleport_anchor.cost.select");
        }
        if (!hasCostQuote()) {
            return Component.translatable("gui.teleport_anchor.cost.loading");
        }
        int points = menu.experiencePoints();
        int levels = menu.experienceLevels();
        if (points > 0 && levels > 0) {
            return Component.translatable("gui.teleport_anchor.cost.both", points, levels);
        }
        if (points > 0) {
            return Component.translatable("gui.teleport_anchor.cost.points", points);
        }
        if (levels > 0) {
            return Component.translatable("gui.teleport_anchor.cost.levels", levels);
        }
        return Component.translatable("gui.teleport_anchor.cost.free");
    }

    private void updateTravel() {
        travel.active = hasCostQuote() && menu.canAfford() && !awaitingReorder;
        Component hint = hasCostQuote() && !menu.canAfford()
                ? Component.translatable("gui.teleport_anchor.cost.insufficient", costText()) : costText();
        if (!hint.equals(travelHint)) {
            travelHint = hint;
            travel.setTooltip(Tooltip.create(hint));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (awaitingReorder) {
            return true;
        }
        clearDrag();
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (handled && button == 0 && menu.manualSort()) {
            for (DestinationButton destination : destinations) {
                if (destination.isMouseOver(mouseX, mouseY)) {
                    pressedRow = destination.row;
                    pressX = mouseX;
                    pressY = mouseY;
                    dragOffsetY = mouseY - destination.getY();
                    break;
                }
            }
        }
        return handled;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && pressedRow >= 0) {
            double dx = mouseX - pressX;
            double dy = mouseY - pressY;
            if (!dragging && dx * dx + dy * dy >= 9) {
                dragging = true;
                destinations.forEach(destination -> destination.setTooltip(null));
            }
            if (dragging) {
                dropIndex = dropIndexAt(mouseX, mouseY);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && pressedRow >= 0) {
            int fromRow = pressedRow;
            int target = dragging ? dropIndexAt(mouseX, mouseY) : -1;
            clearDrag();
            super.mouseReleased(mouseX, mouseY, button);
            if (target >= 0 && target != menu.page() * AnchorMenu.PAGE_SIZE + fromRow
                    && minecraft != null && minecraft.getConnection() != null
                    && TANetwork.requestReorder(minecraft.getConnection(), menu.containerId, fromRow, target)) {
                awaitingReorder = true;
                children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                        .forEach(widget -> widget.active = false);
            }
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private int dropIndexAt(double mouseX, double mouseY) {
        if (previous.active && previous.isMouseOver(mouseX, mouseY)) {
            return menu.page() * AnchorMenu.PAGE_SIZE - 1;
        }
        if (next.active && next.isMouseOver(mouseX, mouseY)) {
            return (menu.page() + 1) * AnchorMenu.PAGE_SIZE;
        }
        if (mouseX < leftPos + 14 || mouseX >= leftPos + 14 + DESTINATION.width()
                || mouseY < topPos + 54
                || mouseY >= topPos + 54 + destinations.size() * DESTINATION.stateHeight()) {
            return -1;
        }
        int row = (int) (mouseY - topPos - 54) / DESTINATION.stateHeight();
        return Math.min(menu.page() * AnchorMenu.PAGE_SIZE + row, menu.totalEntries() - 1);
    }

    private void clearDrag() {
        pressedRow = -1;
        dropIndex = -1;
        dragging = false;
        setDragging(false);
        destinations.forEach(destination -> destination.setTooltip(destination.dragHint));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (dragging && pressedRow >= 0) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);
            int first = menu.page() * AnchorMenu.PAGE_SIZE;
            if (dropIndex >= first && dropIndex < first + destinations.size()) {
                int row = dropIndex - first;
                int lineY = topPos + 54 + row * DESTINATION.stateHeight();
                if (row >= pressedRow) {
                    lineY += DESTINATION.height();
                }
                graphics.fill(leftPos + 14, lineY - 1, leftPos + 290, lineY + 1, 0xffffdb88);
            }
            int ghostY = Math.clamp(mouseY - (int) dragOffsetY, topPos + 54, topPos + 178);
            destinations.get(pressedRow).drawDestination(graphics, leftPos + 14, ghostY, 3);
            graphics.pose().popPose();
            if (dropIndex >= 0 && (dropIndex < first || dropIndex >= first + destinations.size())) {
                String direction = dropIndex < first ? "previous" : "next";
                graphics.renderTooltip(font, Component.translatable("gui.teleport_anchor.sort.move_" + direction),
                        mouseX, mouseY);
            }
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        int texWidth = PANEL_WIDTH * TEXTURE_SCALE;
        int texHeight = PANEL_HEIGHT * TEXTURE_SCALE;
        graphics.blit(PANEL, x, y, imageWidth, imageHeight, 0, 0, texWidth, texHeight, texWidth, texHeight);
        graphics.drawString(font, title, x + 43, y + 13, INK, false);
        Component from = Component.translatable("gui.teleport_anchor.source",
                addressText(menu.source()), dimensionName(menu.source()));
        if (menu.status() == 0) {
            graphics.drawString(font, font.plainSubstrByWidth(from.getString(), 216), x + 43, y + 30, MUTED, false);
        } else {
            Component error = Component.translatable("gui.teleport_anchor.error." + menu.status());
            graphics.drawString(font, font.plainSubstrByWidth(error.getString(), 246),
                    x + 43, y + 30, 0xfff5a891, false);
        }
        int costColor = hasCostQuote() && !menu.canAfford() ? 0xfff5a891 : MUTED;
        graphics.drawString(font, font.plainSubstrByWidth(costText().getString(), 276),
                x + 14, y + 43, costColor, false);
        graphics.drawCenteredString(font, Component.literal((menu.page() + 1) + "/" + menu.pages()),
                x + 57, y + 212, MUTED);

        if (menu.entries().isEmpty()) {
            EMPTY.draw(graphics, x + 136, y + 90, 0);
            graphics.drawCenteredString(font, Component.translatable("gui.teleport_anchor.empty"),
                    x + 152, y + 131, INK);
        }

    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    private static Component dimensionName(AnchorAddress address) {
        if (address.dimension().equals(Level.OVERWORLD)) {
            return Component.translatable("gui.teleport_anchor.overworld");
        }
        if (address.dimension().equals(Level.NETHER)) {
            return Component.translatable("gui.teleport_anchor.nether");
        }
        if (address.dimension().equals(Level.END)) {
            return Component.translatable("gui.teleport_anchor.end");
        }
        return Component.literal(address.dimension().location().toString());
    }

    private static Component addressText(AnchorAddress address) {
        BlockPos pos = address.pos();
        return Component.literal(pos.getX() + " / " + pos.getY() + " / " + pos.getZ());
    }

    private Component distanceText(AnchorAddress address) {
        if (!address.dimension().equals(menu.source().dimension())) {
            return Component.translatable("gui.teleport_anchor.distance.cross_dimension");
        }
        BlockPos origin = minecraft != null && minecraft.player != null
                ? minecraft.player.blockPosition() : menu.source().pos();
        double distance = Math.sqrt(origin.distSqr(address.pos()));
        if (distance >= 10000) {
            return Component.translatable("gui.teleport_anchor.distance.kilometers",
                    String.format(Locale.ROOT, "%.1f", distance / 1000));
        }
        return Component.translatable("gui.teleport_anchor.distance.blocks", (int) Math.ceil(distance));
    }

    private record Sprite(int u, int v, int width, int height, int stateHeight) {
        private void draw(GuiGraphics graphics, int x, int y, int state) {
            draw(graphics, x, y, state, width);
        }

        private void draw(GuiGraphics graphics, int x, int y, int state, int drawWidth) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.blit(CONTROLS, x, y, drawWidth, height, u * TEXTURE_SCALE,
                    (v + state * stateHeight) * TEXTURE_SCALE, width * TEXTURE_SCALE, height * TEXTURE_SCALE,
                    288 * TEXTURE_SCALE, 192 * TEXTURE_SCALE);
            RenderSystem.disableBlend();
        }
    }

    private final class DestinationButton extends Button {
        private final int row;
        private final AnchorAddress address;
        private final Tooltip dragHint;

        DestinationButton(int x, int y, int row, AnchorAddress address) {
            super(x, y, DESTINATION.width(), DESTINATION.height(),
                    Component.translatable("gui.teleport_anchor.row", addressText(address), dimensionName(address)),
                    button -> {
                        selected = row;
                        sendButton(AnchorMenu.SELECT_BASE + row);
                        updateTravel();
                    }, Button.DEFAULT_NARRATION);
            this.row = row;
            this.address = address;
            Component detail = Component.translatable("gui.teleport_anchor.row_distance",
                    dimensionName(address), addressText(address), distanceText(address));
            if (menu.manualSort()) {
                detail = detail.copy().append("\n").append(Component.translatable("gui.teleport_anchor.sort.drag_hint"));
            }
            dragHint = Tooltip.create(detail);
            setTooltip(dragHint);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            if (dragging && pressedRow == row) {
                graphics.fill(getX() + 2, getY() + 2, getX() + getWidth() - 2,
                        getY() + getHeight() - 2, 0x6023353e);
                return;
            }
            int state = (selected == row ? 2 : 0) + (isHoveredOrFocused() ? 1 : 0);
            drawDestination(graphics, getX(), getY(), state);
        }

        private void drawDestination(GuiGraphics graphics, int x, int y, int state) {
            DESTINATION.draw(graphics, x, y, state);
            String dimension = font.plainSubstrByWidth(dimensionName(address).getString(), 54);
            String distance = font.plainSubstrByWidth(distanceText(address).getString(), 65);
            int distanceX = x + 266 - font.width(distance);
            int coordinatesX = x + 25 + font.width(dimension) + 8;
            String coordinates = font.plainSubstrByWidth(addressText(address).getString(),
                    Math.max(0, distanceX - coordinatesX - 8));
            graphics.drawString(font, dimension, x + 25, y + 7, MUTED, false);
            graphics.drawString(font, coordinates, coordinatesX, y + 7, INK, false);
            graphics.drawString(font, distance, distanceX, y + 7, MUTED, false);
        }
    }
}
