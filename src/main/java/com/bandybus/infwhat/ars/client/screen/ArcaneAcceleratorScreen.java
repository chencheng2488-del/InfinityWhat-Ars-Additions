package com.bandybus.infwhat.ars.client.screen;

import com.bandybus.infwhat.ars.block.entity.ArcaneAcceleratorTile;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.menu.ArcaneAcceleratorMenu;
import com.bandybus.infwhat.ars.network.ModNetwork;
import com.hollingsworth.arsnouveau.common.block.tile.BrazierRelayTile;
import com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile;
import com.hollingsworth.arsnouveau.common.block.tile.ImbuementTile;
import com.hollingsworth.arsnouveau.common.block.tile.RitualBrazierTile;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Panel for the Arcane Accelerator: multiplier, enabled switch and target count. */
public class ArcaneAcceleratorScreen extends AbstractContainerScreen<ArcaneAcceleratorMenu> {

    private static final int WIDTH = 220;
    private static final int HEIGHT = 160;

    private static final int COLOR_TITLE = 0xFFF2E6FF;
    private static final int COLOR_LABEL = 0xFFCBB8E8;
    private static final int COLOR_HINT = 0xFF8E7FAF;
    private static final int COLOR_FRAME = 0xFF8A4E12;
    private static final int COLOR_FRAME_INNER = 0xFF1E1428;
    private static final int COLOR_FRAME_TOP = 0xFF5A3A1E;

    private EditBox multiplierField;
    private boolean enabled;
    private int targets;
    private int targetCooldown;

    public ArcaneAcceleratorScreen(ArcaneAcceleratorMenu menu, Inventory inventory,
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

    private ArcaneAcceleratorTile accelerator() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(menu.pos())
                instanceof ArcaneAcceleratorTile tile ? tile : null;
    }

    private void populate() {
        ArcaneAcceleratorTile tile = accelerator();
        if (tile == null) {
            return;
        }
        multiplierField.setValue(Integer.toString(tile.storedMultiplier()));
        enabled = tile.storedEnabled();
        targets = countTargets();
    }

    private int countTargets() {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return 0;
        }
        int radius = ArsAdditionConfig.arcaneAcceleratorRadius();
        BlockPos origin = menu.pos();
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-radius, -radius, -radius),
                origin.offset(radius, radius, radius))) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof BrazierRelayTile) {
                continue;
            }
            if (blockEntity instanceof RitualBrazierTile
                    || blockEntity instanceof EnchantingApparatusTile
                    || blockEntity instanceof ImbuementTile) {
                count++;
            }
        }
        return count;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        ArcaneAcceleratorTile tile = accelerator();
        if (tile == null) {
            return;
        }
        if (!multiplierField.isFocused()
                && !multiplierField.getValue().equals(Integer.toString(tile.storedMultiplier()))) {
            multiplierField.setValue(Integer.toString(tile.storedMultiplier()));
        }
        if (targetCooldown-- <= 0) {
            targets = countTargets();
            targetCooldown = 20;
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
        ArcaneAcceleratorTile tile = accelerator();
        boolean operational = tile != null && tile.displayEnabled();
        int max = tile == null ? 1 : tile.maxMultiplier();

        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.accelerator.speed"),
                10, 32, COLOR_LABEL);
        font.draw(graphics, "x", 124, 32, COLOR_HINT);
        font.draw(graphics, "/ " + max, 134, 32, COLOR_HINT);

        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.accelerator.enabled"),
                10, 58, COLOR_LABEL);
        drawButton(graphics, 162, 54, 44, 14, enabled && operational, !operational,
                new net.minecraft.network.chat.TranslatableComponent(enabled && operational
                        ? "gui.infwhat_ars.on" : "gui.infwhat_ars.off"));

        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.accelerator.targets",
                targets), 10, 84, COLOR_LABEL);

        drawButton(graphics, 70, 104, 80, 18, operational, !operational,
                new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.apply"));

        if (tile == null) {
            return;
        }
        if (!operational) {
            font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.accelerator.disabled"),
                    10, 130, 0xFFFF5555);
        } else {
            font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.accelerator.status",
                    tile.storedMultiplier()), 10, 130, COLOR_LABEL);
        }
        font.draw(graphics, new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.accelerator.hint"),
                10, 144, COLOR_HINT);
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
            ArcaneAcceleratorTile tile = accelerator();
            if (tile == null) {
                return super.mouseClicked(mouseX, mouseY, button);
            }
            if (x >= 162 && x < 206 && y >= 54 && y < 68) {
                if (tile.displayEnabled()) {
                    enabled = !enabled;
                }
                return true;
            }
            if (x >= 70 && x < 150 && y >= 104 && y < 122) {
                applySettings(tile);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            ArcaneAcceleratorTile tile = accelerator();
            if (tile != null) {
                applySettings(tile);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void applySettings(ArcaneAcceleratorTile tile) {
        int multiplier;
        try {
            multiplier = Mth.clamp(Integer.parseInt(multiplierField.getValue()), 1,
                    tile.maxMultiplier());
        } catch (NumberFormatException exception) {
            multiplier = tile.storedMultiplier();
        }
        multiplierField.setValue(Integer.toString(multiplier));
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.SetAcceleratorSettings(menu.pos(),
                multiplier, enabled));
    }
}
