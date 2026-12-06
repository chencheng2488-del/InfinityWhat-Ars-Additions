package com.bandybus.infwhat.ars.client.screen;

import com.bandybus.infwhat.ars.block.entity.BetterRitualBrazierTile;
import com.bandybus.infwhat.ars.menu.BetterRitualBrazierMenu;
import com.bandybus.infwhat.ars.network.ModNetwork;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** Panel for the Enhanced Ritual Brazier: speed multiplier, free source and free items. */
public class BetterRitualBrazierScreen extends AbstractContainerScreen<BetterRitualBrazierMenu> {

    private static final int WIDTH = 220;
    private static final int HEIGHT = 176;

    private static final int COLOR_TITLE = 0xFFF2E6FF;
    private static final int COLOR_LABEL = 0xFFCBB8E8;
    private static final int COLOR_HINT = 0xFF8E7FAF;
    private static final int COLOR_FRAME = 0xFF8A4E12;
    private static final int COLOR_FRAME_INNER = 0xFF1E1428;
    private static final int COLOR_FRAME_TOP = 0xFF5A3A1E;

    private EditBox multiplierField;
    private boolean freeSource;
    private boolean freeItems;

    public BetterRitualBrazierScreen(BetterRitualBrazierMenu menu, Inventory inventory,
                                     Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.multiplierField = new EditBox(this.font, leftPos + 70, topPos + 32, 44, 8,
                net.minecraft.network.chat.TextComponent.EMPTY);
        this.multiplierField.setBordered(false);
        this.multiplierField.setTextColor(0xFFF7E5FF);
        this.multiplierField.setMaxLength(4);
        this.multiplierField.setFilter(text -> text.chars().allMatch(Character::isDigit));
        addRenderableWidget(this.multiplierField);
        populate();
    }

    private BetterRitualBrazierTile brazier() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(menu.pos())
                instanceof BetterRitualBrazierTile tile ? tile : null;
    }

    private void populate() {
        BetterRitualBrazierTile tile = brazier();
        if (tile == null) {
            return;
        }
        multiplierField.setValue(Integer.toString(tile.storedMultiplier()));
        freeSource = tile.storedFreeSource();
        freeItems = tile.storedFreeItems();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        BetterRitualBrazierTile tile = brazier();
        if (tile == null) {
            return;
        }
        if (!multiplierField.isFocused()
                && !multiplierField.getValue().equals(Integer.toString(tile.storedMultiplier()))) {
            multiplierField.setValue(Integer.toString(tile.storedMultiplier()));
        }
    }

    @Override
    protected void renderBg(PoseStack graphics, float partialTick, int mouseX, int mouseY) {
        fill(graphics, leftPos, topPos, leftPos + WIDTH, topPos + HEIGHT, COLOR_FRAME_INNER);
        fill(graphics, leftPos, topPos, leftPos + WIDTH, topPos + 1, COLOR_FRAME);
        fill(graphics, leftPos, topPos + HEIGHT - 1, leftPos + WIDTH, topPos + HEIGHT, COLOR_FRAME);
        fill(graphics, leftPos, topPos, leftPos + 1, topPos + HEIGHT, COLOR_FRAME);
        fill(graphics, leftPos + WIDTH - 1, topPos, leftPos + WIDTH, topPos + HEIGHT, COLOR_FRAME);
        fill(graphics, leftPos + 1, topPos + 1, leftPos + WIDTH - 1, topPos + 2, COLOR_FRAME_TOP);
        drawFieldFrame(graphics, leftPos + 66, topPos + 28, 52, 16);
    }

    private void drawFieldFrame(PoseStack graphics, int x, int y, int width, int height) {
        fill(graphics, x, y, x + width, y + height, COLOR_FRAME);
        fill(graphics, x + 1, y + 1, x + width - 1, y + height - 1, COLOR_FRAME_INNER);
        fill(graphics, x + 1, y + 1, x + width - 1, y + 2, COLOR_FRAME_TOP);
    }

    @Override
    protected void renderLabels(PoseStack graphics, int mouseX, int mouseY) {
        font.draw(graphics, title, 10, 8, COLOR_TITLE);

        BetterRitualBrazierTile tile = brazier();
        boolean enabled = tile != null && tile.displayEnabled();
        boolean freeSourceAllowed = tile != null && tile.configAllowsFreeSource();
        boolean freeItemsAllowed = tile != null && tile.configAllowsFreeItems();
        int max = tile == null ? 1 : tile.maxMultiplier();

        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.speed"),
                10, 32, COLOR_LABEL);
        font.draw(graphics, "x", 124, 32, COLOR_HINT);
        font.draw(graphics, "/ " + max, 134, 32, COLOR_HINT);

        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.free_source"),
                10, 58, COLOR_LABEL);
        drawButton(graphics, 162, 54, 44, 14, freeSource && freeSourceAllowed,
                !freeSourceAllowed || !enabled,
                new net.minecraft.network.chat.TranslatableComponent(freeSource && freeSourceAllowed
                        ? "gui.infwhat_ars.source_well.on"
                        : "gui.infwhat_ars.source_well.off"));

        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.free_items"),
                10, 82, COLOR_LABEL);
        drawButton(graphics, 162, 78, 44, 14, freeItems && freeItemsAllowed,
                !freeItemsAllowed || !enabled,
                new net.minecraft.network.chat.TranslatableComponent(freeItems && freeItemsAllowed
                        ? "gui.infwhat_ars.source_well.on"
                        : "gui.infwhat_ars.source_well.off"));
        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.free_items.hint"),
                10, 96, COLOR_HINT);

        drawButton(graphics, 70, 112, 80, 18, enabled, !enabled,
                new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.apply"));

        String ritualName = tile == null ? null : tile.ritualName();
        font.draw(graphics, ritualName == null
                        ? new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.no_ritual")
                        : new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.ritual", ritualName),
                10, 134, COLOR_HINT);

        if (tile == null) {
            return;
        }
        if (!enabled) {
            font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.disabled"),
                    10, 146, 0xFFFF5555);
        } else {
            font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.status",
                    tile.storedMultiplier(), max), 10, 146, COLOR_LABEL);
        }
        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.brazier.warning"),
                10, 158, COLOR_HINT);
    }

    private void drawButton(PoseStack graphics, int x, int y, int width, int height,
                            boolean active, boolean locked, Component label) {
        fill(graphics, x, y, x + width, y + height, COLOR_FRAME);
        fill(graphics, x + 1, y + 1, x + width - 1, y + height - 1,
                locked ? 0xFF3A2E48 : active ? 0xFFC29C2A : 0xFF4B3B5D);
        fill(graphics, x + 1, y + 1, x + width - 1, y + 2,
                locked ? 0xFF4B3B5D : active ? 0xFFDCC545 : 0xFF684B6D);
        int color = locked ? 0xFF8E7FAF : active ? 0xFF2B1F3B : 0xFFE8D8FF;
        font.draw(graphics, label, x + width / 2 - font.width(label) / 2,
                y + (height - 8) / 2, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (int) mouseX - leftPos;
        int y = (int) mouseY - topPos;
        if (button == 0 && x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT) {
            setFocused(null);
            BetterRitualBrazierTile tile = brazier();
            if (tile == null) {
                return super.mouseClicked(mouseX, mouseY, button);
            }
            if (x >= 162 && x < 206 && y >= 54 && y < 68) {
                if (tile.displayEnabled() && tile.configAllowsFreeSource()) {
                    freeSource = !freeSource;
                }
                return true;
            }
            if (x >= 162 && x < 206 && y >= 78 && y < 92) {
                if (tile.displayEnabled() && tile.configAllowsFreeItems()) {
                    freeItems = !freeItems;
                }
                return true;
            }
            if (x >= 70 && x < 150 && y >= 112 && y < 130) {
                applySettings(tile);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            BetterRitualBrazierTile tile = brazier();
            if (tile != null) {
                applySettings(tile);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void applySettings(BetterRitualBrazierTile tile) {
        int multiplier;
        try {
            multiplier = Mth.clamp(Integer.parseInt(multiplierField.getValue()), 1,
                    tile.maxMultiplier());
        } catch (NumberFormatException exception) {
            multiplier = tile.storedMultiplier();
        }
        multiplierField.setValue(Integer.toString(multiplier));
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.SetBrazierSettings(menu.pos(), multiplier,
                freeSource, freeItems));
    }
}
