package com.bandybus.infwhat.ars.client.screen;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.block.SourceWellBlock;
import com.bandybus.infwhat.ars.block.entity.SourceWellSettings;
import com.bandybus.infwhat.ars.block.entity.SourceWellTile;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.bandybus.infwhat.ars.menu.SourceWellMenu;
import com.bandybus.infwhat.ars.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.Objects;

/** Control panel of the Source Well: rate, scan range, offset and the range visualization. */
public class SourceWellScreen extends AbstractContainerScreen<SourceWellMenu> {

    private static final ResourceLocation TEXTURE = Objects.requireNonNull(
            ResourceLocation.tryBuild(InfinityWhatArs.MOD_ID, "textures/gui/source_well.png"));

    private static final int WIDTH = 220;
    private static final int HEIGHT = 206;
    private static final int MAX_REACH = SourceWellSettings.MAX_REACH;
    private static final int MAX_OFFSET = SourceWellSettings.MAX_OFFSET;

    private static final int COLOR_TITLE = 0xFFF2E6FF;
    private static final int COLOR_LABEL = 0xFFCBB8E8;
    private static final int COLOR_HINT = 0xFF8E7FAF;
    private static final int COLOR_FRAME = 0xFF8A4E12;
    private static final int COLOR_FRAME_INNER = 0xFF1E1428;
    private static final int COLOR_FRAME_TOP = 0xFF5A3A1E;

    private EditBox rateField;
    private EditBox reachXField;
    private EditBox reachYField;
    private EditBox reachZField;
    private EditBox offsetXField;
    private EditBox offsetYField;
    private EditBox offsetZField;
    private boolean showRange;

    public SourceWellScreen(SourceWellMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = WIDTH;
        this.imageHeight = HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.rateField = field(leftPos + 66, topPos + 32, 52, 8, false);
        this.reachXField = field(leftPos + 66, topPos + 62, 24, 1, false);
        this.reachYField = field(leftPos + 106, topPos + 62, 24, 1, false);
        this.reachZField = field(leftPos + 146, topPos + 62, 24, 1, false);
        this.offsetXField = field(leftPos + 66, topPos + 92, 24, 2, true);
        this.offsetYField = field(leftPos + 106, topPos + 92, 24, 2, true);
        this.offsetZField = field(leftPos + 146, topPos + 92, 24, 2, true);
        populate();
    }

    private EditBox field(int x, int y, int width, int maxLength, boolean signed) {
        EditBox box = new EditBox(this.font, x, y, width, 10, Component.empty());
        box.setBordered(false);
        box.setTextColor(0xFFF7E5FF);
        box.setMaxLength(maxLength);
        box.setFilter(text -> text.chars().allMatch(c -> Character.isDigit(c)
                || (signed && c == '-')));
        addRenderableWidget(box);
        return box;
    }

    private SourceWellTile well() {
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        return Minecraft.getInstance().level.getBlockEntity(menu.pos()) instanceof SourceWellTile well
                ? well : null;
    }

    private void populate() {
        SourceWellTile well = well();
        if (well == null) {
            return;
        }
        rateField.setValue(Integer.toString(well.effectiveRate()));
        reachXField.setValue(Integer.toString(well.reachX()));
        reachYField.setValue(Integer.toString(well.reachY()));
        reachZField.setValue(Integer.toString(well.reachZ()));
        offsetXField.setValue(Integer.toString(well.offsetX()));
        offsetYField.setValue(Integer.toString(well.offsetY()));
        offsetZField.setValue(Integer.toString(well.offsetZ()));
        showRange = well.showRange();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        SourceWellTile well = well();
        if (well == null) {
            return;
        }
        setIfIdle(rateField, Integer.toString(well.effectiveRate()));
        setIfIdle(reachXField, Integer.toString(well.reachX()));
        setIfIdle(reachYField, Integer.toString(well.reachY()));
        setIfIdle(reachZField, Integer.toString(well.reachZ()));
        setIfIdle(offsetXField, Integer.toString(well.offsetX()));
        setIfIdle(offsetYField, Integer.toString(well.offsetY()));
        setIfIdle(offsetZField, Integer.toString(well.offsetZ()));
    }

    private static void setIfIdle(EditBox box, String value) {
        if (!box.isFocused() && !box.getValue().equals(value)) {
            box.setValue(value);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, WIDTH, HEIGHT);
        drawFieldFrame(graphics, leftPos + 62, topPos + 28, 60, 16);
        drawFieldFrame(graphics, leftPos + 62, topPos + 58, 32, 16);
        drawFieldFrame(graphics, leftPos + 102, topPos + 58, 32, 16);
        drawFieldFrame(graphics, leftPos + 142, topPos + 58, 32, 16);
        drawFieldFrame(graphics, leftPos + 62, topPos + 88, 32, 16);
        drawFieldFrame(graphics, leftPos + 102, topPos + 88, 32, 16);
        drawFieldFrame(graphics, leftPos + 142, topPos + 88, 32, 16);
    }

    private void drawFieldFrame(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, COLOR_FRAME);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, COLOR_FRAME_INNER);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, COLOR_FRAME_TOP);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 8, COLOR_TITLE, false);

        SourceWellTile well = well();
        boolean enabled = well != null && well.getBlockState().hasProperty(SourceWellBlock.ENABLED)
                && well.getBlockState().getValue(SourceWellBlock.ENABLED);
        drawButton(graphics, 162, 6, 48, 14, enabled,
                Component.translatable(enabled
                        ? "gui.infwhat_ars.source_well.on" : "gui.infwhat_ars.source_well.off"));

        graphics.drawString(font, Component.translatable("gui.infwhat_ars.source_well.rate"),
                10, 32, COLOR_LABEL, false);
        graphics.drawString(font, "/t", 128, 32, COLOR_HINT, false);

        graphics.drawString(font, Component.translatable("gui.infwhat_ars.source_well.range"),
                10, 62, COLOR_LABEL, false);
        graphics.drawString(font, "X", 70, 50, COLOR_HINT, false);
        graphics.drawString(font, "Y", 110, 50, COLOR_HINT, false);
        graphics.drawString(font, "Z", 150, 50, COLOR_HINT, false);

        graphics.drawString(font, Component.translatable("gui.infwhat_ars.source_well.offset"),
                10, 92, COLOR_LABEL, false);
        graphics.drawString(font, "X", 70, 80, COLOR_HINT, false);
        graphics.drawString(font, "Y", 110, 80, COLOR_HINT, false);
        graphics.drawString(font, "Z", 150, 80, COLOR_HINT, false);

        graphics.drawString(font, Component.translatable("gui.infwhat_ars.source_well.show_range"),
                10, 124, COLOR_LABEL, false);
        drawButton(graphics, 162, 120, 48, 14, showRange,
                Component.translatable(showRange
                        ? "gui.infwhat_ars.source_well.on" : "gui.infwhat_ars.source_well.off"));

        drawButton(graphics, 70, 146, 70, 18, true,
                Component.translatable("gui.infwhat_ars.source_well.apply"));

        Component hint = Component.translatable("gui.infwhat_ars.source_well.hint");
        graphics.drawString(font, hint, 10, 176, COLOR_HINT, false);
        if (well != null) {
            Component buffer = Component.translatable("gui.infwhat_ars.source_well.buffer",
                    well.getSource(), well.getMaxSource());
            graphics.drawString(font, buffer, 10, 188, COLOR_HINT, false);
        }
    }

    private void drawButton(GuiGraphics graphics, int x, int y, int width, int height,
                            boolean active, Component label) {
        graphics.fill(x, y, x + width, y + height, COLOR_FRAME);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1,
                active ? 0xFFC29C2A : 0xFF4B3B5D);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2,
                active ? 0xFFDCC545 : 0xFF684B6D);
        int color = active ? 0xFF2B1F3B : 0xFFE8D8FF;
        graphics.drawString(font, label, x + width / 2 - font.width(label) / 2,
                y + (height - 8) / 2, color, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (int) mouseX - leftPos;
        int y = (int) mouseY - topPos;
        if (button == 0 && x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT) {
            rateField.setFocused(false);
            reachXField.setFocused(false);
            reachYField.setFocused(false);
            reachZField.setFocused(false);
            offsetXField.setFocused(false);
            offsetYField.setFocused(false);
            offsetZField.setFocused(false);

            if (x >= 162 && x < 210 && y >= 6 && y < 20) {
                ModNetwork.CHANNEL.sendToServer(new ModNetwork.ToggleEnabled(menu.pos()));
                return true;
            }
            if (x >= 162 && x < 210 && y >= 120 && y < 134) {
                showRange = !showRange;
                return true;
            }
            if (x >= 70 && x < 140 && y >= 146 && y < 164) {
                applySettings();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 257 || keyCode == 335) {
            applySettings();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void applySettings() {
        int rate = parseField(rateField, ArsAdditionConfig.sourceWellRate(), 0,
                ArsAdditionConfig.sourceWellMax());
        int reachX = parseField(reachXField, ArsAdditionConfig.sourceWellRadius(), 0, MAX_REACH);
        int reachY = parseField(reachYField, ArsAdditionConfig.sourceWellRadius(), 0, MAX_REACH);
        int reachZ = parseField(reachZField, ArsAdditionConfig.sourceWellRadius(), 0, MAX_REACH);
        int offsetX = parseField(offsetXField, 0, -MAX_OFFSET, MAX_OFFSET);
        int offsetY = parseField(offsetYField, 0, -MAX_OFFSET, MAX_OFFSET);
        int offsetZ = parseField(offsetZField, 0, -MAX_OFFSET, MAX_OFFSET);
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.SetSettings(menu.pos(), rate,
                reachX, reachY, reachZ, offsetX, offsetY, offsetZ, showRange));
    }

    private static int parseField(EditBox box, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(box.getValue());
            int clamped = Mth.clamp(value, min, max);
            box.setValue(Integer.toString(clamped));
            return clamped;
        } catch (NumberFormatException exception) {
            box.setValue(Integer.toString(fallback));
            return fallback;
        }
    }
}
