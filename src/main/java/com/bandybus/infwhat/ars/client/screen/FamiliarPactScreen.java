package com.bandybus.infwhat.ars.client.screen;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.familiar.FamiliarPactColors;
import com.bandybus.infwhat.ars.network.ModNetwork;
import com.hollingsworth.arsnouveau.api.familiar.AbstractFamiliarHolder;
import com.hollingsworth.arsnouveau.api.familiar.IFamiliar;
import com.hollingsworth.arsnouveau.api.registry.FamiliarRegistry;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarEntity;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Familiar selection screen. It lists every registered Ars familiar with a live entity preview,
 * its display name and registry id, and only sends the unlock request after an explicit confirm.
 */
public final class FamiliarPactScreen extends Screen {

    private static final int PANEL_W = 300;
    private static final int PANEL_H = 220;
    private static final int LIST_TOP = 42;
    private static final int ROW_H = 36;
    private static final int VISIBLE_ROWS = 3;
    private static final int COLOR_Y = 158;

    private final List<Entry> entries = new ArrayList<>();
    private int left;
    private int top;
    private int selected = -1;
    private int scroll;
    private String selectedColor = "";
    private Button confirmButton;
    private Button cancelButton;
    private static boolean previewLogged;

    public static void open() {
        Minecraft.getInstance().setScreen(new FamiliarPactScreen());
    }

    private FamiliarPactScreen() {
        super(Component.translatable("gui.infwhat_ars.familiar_pact.title"));
        if (Minecraft.getInstance().level == null) {
            return;
        }
        FamiliarRegistry.getFamiliarHolderMap().values().stream()
                .sorted(Comparator.comparing(holder -> holder.getRegistryName().toString()))
                .forEach(holder -> {
                    try {
                        IFamiliar familiar = holder.getSummonEntity(Minecraft.getInstance().level, new CompoundTag());
                        if (familiar != null && familiar.getThisEntity() instanceof LivingEntity living) {
                            living.setYRot(0.0F);
                            living.setYBodyRot(0.0F);
                            living.setYHeadRot(0.0F);
                            living.setXRot(0.0F);
                            entries.add(new Entry(holder, living));
                        }
                    } catch (RuntimeException ignored) {
                        // A broken third-party familiar must not take the whole screen down.
                    }
                });
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;
        this.confirmButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.infwhat_ars.familiar_pact.confirm"),
                        button -> confirm())
                .bounds(this.left + PANEL_W / 2 - 85, this.top + PANEL_H - 30, 80, 20)
                .build());
        this.cancelButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.infwhat_ars.familiar_pact.cancel"),
                        button -> this.onClose())
                .bounds(this.left + PANEL_W / 2 + 5, this.top + PANEL_H - 30, 80, 20)
                .build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Do not blur/dim the custom panel.
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(this.left, this.top, this.left + PANEL_W, this.top + PANEL_H, 0xE0181020);
        graphics.renderOutline(this.left, this.top, PANEL_W, PANEL_H, 0xFF8A6A3A);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.top + 10, 0xFFE8D6B0);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.infwhat_ars.familiar_pact.hint"),
                this.width / 2, this.top + 24, 0xFF9A8A70);

        int rowX = this.left + 10;
        int rowW = PANEL_W - 20;
        int first = Math.min(this.scroll, Math.max(0, this.entries.size() - VISIBLE_ROWS));
        int last = Math.min(this.entries.size(), first + VISIBLE_ROWS);
        for (int index = first; index < last; index++) {
            Entry entry = this.entries.get(index);
            int rowY = this.top + LIST_TOP + (index - first) * ROW_H;
            boolean hovered = mouseX >= rowX && mouseX < rowX + rowW
                    && mouseY >= rowY && mouseY < rowY + ROW_H - 2;
            if (index == this.selected) {
                graphics.fill(rowX, rowY, rowX + rowW, rowY + ROW_H - 2, 0x803A2A12);
                graphics.renderOutline(rowX, rowY, rowW, ROW_H - 2, 0xFFD6B05A);
            } else if (hovered) {
                graphics.fill(rowX, rowY, rowX + rowW, rowY + ROW_H - 2, 0x403A2A12);
            }

            if (!previewLogged) {
                previewLogged = true;
                InfinityWhatArs.LOGGER.info("[preview_entity] class={} level={} invisible={} renderer={}",
                        entry.entity.getClass().getName(), entry.entity.level() != null,
                        entry.entity.isInvisible(),
                        Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entry.entity));
            }
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    rowX + 4, rowY + 2, rowX + 40, rowY + ROW_H - 4, 17, 0.0F,
                    (float) (rowX + 22 - mouseX), (float) (rowY + ROW_H / 2 - mouseY),
                    entry.entity);
            graphics.drawString(this.font, entry.holder.getLangName(),
                    rowX + 48, rowY + 6, 0xFFF2E5C8, false);
            graphics.drawString(this.font,
                    Component.literal(entry.holder.getRegistryName().toString())
                            .withStyle(ChatFormatting.GRAY),
                    rowX + 48, rowY + 18, 0xFF8A7A64, false);

            if (isUnlocked(entry.holder)) {
                graphics.drawString(this.font,
                        Component.translatable("gui.infwhat_ars.familiar_pact.owned")
                                .withStyle(ChatFormatting.GREEN),
                        rowX + rowW - 50, rowY + 12, 0xFF7FD08A, false);
            }
        }

        if (this.entries.size() > VISIBLE_ROWS) {
            graphics.drawString(this.font,
                    Component.translatable("gui.infwhat_ars.familiar_pact.scroll",
                            this.scroll + 1, Math.max(1, this.entries.size() - VISIBLE_ROWS + 1)),
                    this.left + PANEL_W - 74, this.top + 8, 0xFF9A8A70, false);
        }
        renderColors(graphics, mouseX, mouseY);
        this.confirmButton.active = this.selected >= 0;
        this.cancelButton.active = true;
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int rowX = this.left + 10;
            int rowW = PANEL_W - 20;
            int first = Math.min(this.scroll, Math.max(0, this.entries.size() - VISIBLE_ROWS));
            int last = Math.min(this.entries.size(), first + VISIBLE_ROWS);
            for (int index = first; index < last; index++) {
                int rowY = this.top + LIST_TOP + (index - first) * ROW_H;
                if (mouseX >= rowX && mouseX < rowX + rowW
                        && mouseY >= rowY && mouseY < rowY + ROW_H - 2) {
                    select(index);
                    return true;
                }
            }
            if (this.selected >= 0 && this.selected < this.entries.size()) {
                Entry entry = this.entries.get(this.selected);
                List<String> colors = FamiliarPactColors.colorsFor(entry.holder.getRegistryName());
                for (int i = 0; i < colors.size(); i++) {
                    int x = this.left + 60 + i * 14;
                    int y = this.top + COLOR_Y;
                    if (mouseX >= x && mouseX < x + 11 && mouseY >= y && mouseY < y + 11) {
                        this.selectedColor = colors.get(i);
                        if (entry.entity instanceof FamiliarEntity familiar) {
                            familiar.setColor(this.selectedColor);
                        }
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        int maxScroll = Math.max(0, this.entries.size() - VISIBLE_ROWS);
        this.scroll = Math.max(0, Math.min(maxScroll, this.scroll - (int) Math.signum(deltaY)));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void renderColors(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.selected < 0 || this.selected >= this.entries.size()) {
            return;
        }
        Entry entry = this.entries.get(this.selected);
        List<String> colors = FamiliarPactColors.colorsFor(entry.holder.getRegistryName());
        if (colors.isEmpty()) {
            graphics.drawString(this.font,
                    Component.translatable("gui.infwhat_ars.familiar_pact.no_colors"),
                    this.left + 12, this.top + COLOR_Y + 2, 0xFF8A7A64, false);
            return;
        }
        graphics.drawString(this.font,
                Component.translatable("gui.infwhat_ars.familiar_pact.color"),
                this.left + 12, this.top + COLOR_Y + 2, 0xFFE8D6B0, false);
        for (int i = 0; i < colors.size(); i++) {
            String color = colors.get(i);
            int x = this.left + 60 + i * 14;
            int y = this.top + COLOR_Y;
            graphics.fill(x, y, x + 11, y + 11, 0xFF201810);
            graphics.fill(x + 1, y + 1, x + 10, y + 10, FamiliarPactColors.swatchColor(color));
            if (color.equals(this.selectedColor)) {
                graphics.renderOutline(x - 1, y - 1, 13, 13, 0xFFFFFFFF);
            } else if (mouseX >= x && mouseX < x + 11 && mouseY >= y && mouseY < y + 11) {
                graphics.renderOutline(x - 1, y - 1, 13, 13, 0xFFD6B05A);
            }
        }
    }

    private void select(int index) {
        this.selected = index;
        Entry entry = this.entries.get(index);
        List<String> colors = FamiliarPactColors.colorsFor(entry.holder.getRegistryName());
        this.selectedColor = "";
        if (entry.entity instanceof FamiliarEntity familiar) {
            String current = familiar.getColor();
            if (colors.contains(current)) {
                this.selectedColor = current;
            }
        }
        if (this.selectedColor.isEmpty() && !colors.isEmpty()) {
            this.selectedColor = colors.get(0);
            if (entry.entity instanceof FamiliarEntity familiar) {
                familiar.setColor(this.selectedColor);
            }
        }
    }

    private void confirm() {
        if (this.selected < 0 || this.selected >= this.entries.size()) {
            return;
        }
        ResourceLocation id = this.entries.get(this.selected).holder.getRegistryName();
        ModNetwork.sendToServer(new ModNetwork.SelectFamiliar(id, this.selectedColor));
        this.onClose();
    }

    private boolean isUnlocked(AbstractFamiliarHolder holder) {
        return Minecraft.getInstance().player != null
                && CapabilityRegistry.getPlayerDataCap(Minecraft.getInstance().player) != null
                && CapabilityRegistry.getPlayerDataCap(Minecraft.getInstance().player).ownsFamiliar(holder);
    }

    private record Entry(AbstractFamiliarHolder holder, LivingEntity entity) {
    }
}
