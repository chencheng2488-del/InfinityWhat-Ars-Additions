package com.bandybus.infwhat.ars.menu;

import com.bandybus.infwhat.ars.block.entity.BetterRitualBrazierTile;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

/** Slot-less menu backing the Enhanced Ritual Brazier panel. */
public class BetterRitualBrazierMenu extends AbstractContainerMenu {

    private final BlockPos pos;

    public static void open(ServerPlayer player, BlockPos pos) {
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                        (windowId, inventory, p) -> new BetterRitualBrazierMenu(windowId, inventory, pos),
                        new net.minecraft.network.chat.TranslatableComponent("block.infwhat_ars.better_ritual_brazier")),
                buffer -> buffer.writeBlockPos(pos));
    }

    public BetterRitualBrazierMenu(int windowId, Inventory inventory, FriendlyByteBuf data) {
        this(windowId, inventory, data.readBlockPos());
    }

    public BetterRitualBrazierMenu(int windowId, Inventory inventory, BlockPos pos) {
        super(ModMenus.BETTER_RITUAL_BRAZIER.get(), windowId);
        this.pos = pos;
    }

    public BlockPos pos() {
        return pos;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D
                && player.getLevel().getBlockEntity(pos) instanceof BetterRitualBrazierTile;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
