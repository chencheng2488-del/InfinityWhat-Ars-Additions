package com.bandybus.infwhat.ars.client.screen;

import com.bandybus.infwhat.ars.familiar.FamiliarPactColors;
import com.bandybus.infwhat.ars.network.ModNetwork;
import com.hollingsworth.arsnouveau.api.familiar.AbstractFamiliarHolder;
import com.hollingsworth.arsnouveau.api.familiar.IFamiliar;
import com.hollingsworth.arsnouveau.common.items.FamiliarScript;
import net.minecraftforge.registries.ForgeRegistries;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarEntity;
import com.hollingsworth.arsnouveau.common.capability.CapabilityRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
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

    private static ResourceLocation idOf(com.hollingsworth.arsnouveau.api.familiar.AbstractFamiliarHolder holder) {
        String raw = holder.getId();
        if (raw.contains(":")) {
            return new ResourceLocation(raw);
        }
        return new ResourceLocation("ars_nouveau", raw.startsWith("familiar_") ? raw : "familiar_" + raw);
    }

    public static FamiliarPactScreen open() {
        FamiliarPactScreen screen = new FamiliarPactScreen();
        Minecraft.getInstance().setScreen(screen);
        return screen;
    }

    public void confirmForTest() {
        confirm();
    }

    public void selectFirstSupported() {
        for (int i = 0; i < this.entries.size(); i++) {
            if (!FamiliarPactColors.colorsFor(idOf(this.entries.get(i).holder)).isEmpty()) {
                select(i);
                return;
            }
        }
    }

    private FamiliarPactScreen() {
        super(new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.title"));
        if (Minecraft.getInstance().level == null) {
            return;
        }
        ForgeRegistries.ITEMS.getValues().stream()
                .filter(item -> item instanceof FamiliarScript)
                .map(item -> (AbstractFamiliarHolder) ((FamiliarScript) item).familiar)
                .filter(holder -> holder != null)
                .sorted(Comparator.comparing(holder -> holder.getId()))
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
        this.confirmButton = this.addRenderableWidget(new Button(
                this.left + PANEL_W / 2 - 85, this.top + PANEL_H - 30, 80, 20,
                new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.confirm"),
                button -> confirm()));
        this.cancelButton = this.addRenderableWidget(new Button(
                this.left + PANEL_W / 2 + 5, this.top + PANEL_H - 30, 80, 20,
                new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.cancel"),
                button -> this.onClose()));
    }

    @Override
    public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        fill(graphics, this.left, this.top, this.left + PANEL_W, this.top + PANEL_H, 0xE0181020);
        
        drawCenteredString(graphics, this.font, this.title, this.width / 2, this.top + 10, 0xFFE8D6B0);
        drawCenteredString(graphics, this.font,
                new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.hint"),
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
                fill(graphics, rowX, rowY, rowX + rowW, rowY + ROW_H - 2, 0x803A2A12);
                
            } else if (hovered) {
                fill(graphics, rowX, rowY, rowX + rowW, rowY + ROW_H - 2, 0x403A2A12);
            }

            

            InventoryScreen.renderEntityInInventory(
                    rowX + 22, rowY + ROW_H - 5, 17,
                    (float) (rowX + 22 - mouseX), (float) (rowY + ROW_H - 5 - mouseY),
                    entry.entity);

            this.font.draw(graphics, entry.holder.getLangName(),
                    rowX + 48, rowY + 6, 0xFFF2E5C8);
            this.font.draw(graphics,
                    new net.minecraft.network.chat.TextComponent(entry.holder.getId())
                            .withStyle(ChatFormatting.GRAY),
                    rowX + 48, rowY + 18, 0xFF8A7A64);

            if (isUnlocked(entry.holder)) {
                this.font.draw(graphics,
                        new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.owned")
                                .withStyle(ChatFormatting.GREEN),
                        rowX + rowW - 50, rowY + 12, 0xFF7FD08A);
            }
        }

        if (this.entries.size() > VISIBLE_ROWS) {
            this.font.draw(graphics,
                    new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.scroll",
                            this.scroll + 1, Math.max(1, this.entries.size() - VISIBLE_ROWS + 1)),
                    this.left + PANEL_W - 74, this.top + 8, 0xFF9A8A70);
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
                List<String> colors = FamiliarPactColors.colorsFor(idOf(entry.holder));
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
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int maxScroll = Math.max(0, this.entries.size() - VISIBLE_ROWS);
        this.scroll = Math.max(0, Math.min(maxScroll, this.scroll - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void renderColors(PoseStack graphics, int mouseX, int mouseY) {
        if (this.selected < 0 || this.selected >= this.entries.size()) {
            return;
        }
        Entry entry = this.entries.get(this.selected);
        List<String> colors = FamiliarPactColors.colorsFor(idOf(entry.holder));
        if (colors.isEmpty()) {
            this.font.draw(graphics,
                    new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.no_colors"),
                    this.left + 12, this.top + COLOR_Y + 2, 0xFF8A7A64);
            return;
        }
        this.font.draw(graphics,
                new net.minecraft.network.chat.TranslatableComponent("gui.infwhat_ars.familiar_pact.color"),
                this.left + 12, this.top + COLOR_Y + 2, 0xFFE8D6B0);
        for (int i = 0; i < colors.size(); i++) {
            String color = colors.get(i);
            int x = this.left + 60 + i * 14;
            int y = this.top + COLOR_Y;
            fill(graphics, x, y, x + 11, y + 11, 0xFF201810);
            fill(graphics, x + 1, y + 1, x + 10, y + 10, FamiliarPactColors.swatchColor(color));
            if (color.equals(this.selectedColor)) {
                
            } else if (mouseX >= x && mouseX < x + 11 && mouseY >= y && mouseY < y + 11) {
                
            }
        }
    }

    private void select(int index) {
        this.selected = index;
        Entry entry = this.entries.get(index);
        List<String> colors = FamiliarPactColors.colorsFor(idOf(entry.holder));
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
        ResourceLocation id = idOf(this.entries.get(this.selected).holder);
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.SelectFamiliar(id, this.selectedColor));
        this.onClose();
    }

    private boolean isUnlocked(AbstractFamiliarHolder holder) {
        return Minecraft.getInstance().player != null
                && CapabilityRegistry.getPlayerDataCap(Minecraft.getInstance().player)
                .map(cap -> cap.ownsFamiliar(holder))
                .orElse(false);
    }

    private record Entry(AbstractFamiliarHolder holder, LivingEntity entity) {
    }
}
