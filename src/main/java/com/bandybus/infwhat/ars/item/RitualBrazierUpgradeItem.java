package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.block.ModBlocks;
import com.bandybus.infwhat.ars.block.entity.BetterRitualBrazierTile;
import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.hollingsworth.arsnouveau.common.block.RitualBrazierBlock;
import com.hollingsworth.arsnouveau.common.block.tile.BrazierRelayTile;
import com.hollingsworth.arsnouveau.common.block.tile.RitualBrazierTile;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Converts a vanilla ritual brazier into the Enhanced Ritual Brazier in place.
 *
 * <p>The old block entity is saved to NBT before the block is replaced, then loaded into the new
 * tile. This keeps a running ritual, its progress, consumed items, stored color and relay link.
 */
public class RitualBrazierUpgradeItem extends Item {

    public RitualBrazierUpgradeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        Player player = context.getPlayer();
        if (!(blockEntity instanceof RitualBrazierTile)) {
            return InteractionResult.PASS;
        }
        if (blockEntity instanceof BetterRitualBrazierTile) {
            message(player, level, "message.infwhat_ars.brazier.already_upgraded");
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (blockEntity instanceof BrazierRelayTile) {
            message(player, level, "message.infwhat_ars.brazier.upgrade_invalid");
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockState state = level.getBlockState(pos);
        boolean lit = state.hasProperty(RitualBrazierBlock.LIT)
                && state.getValue(RitualBrazierBlock.LIT);
        CompoundTag saved = blockEntity.saveWithoutMetadata();

        BlockState upgraded = ModBlocks.BETTER_RITUAL_BRAZIER.get().defaultBlockState();
        if (upgraded.hasProperty(RitualBrazierBlock.LIT)) {
            upgraded = upgraded.setValue(RitualBrazierBlock.LIT, lit);
        }
        if (!level.setBlock(pos, upgraded, 3)) {
            return InteractionResult.FAIL;
        }
        if (level.getBlockEntity(pos) instanceof BetterRitualBrazierTile tile) {
            tile.load(saved);
            tile.setChanged();
            level.sendBlockUpdated(pos, upgraded, upgraded, 3);
        }
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS,
                0.8F, 1.0F);
        message(player, level, "message.infwhat_ars.brazier.upgraded");
        if (player != null && ArsAdditionConfig.consumeBrazierUpgrade()
                && !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(false);
    }

    private static void message(@Nullable Player player, Level level, String key) {
        if (!level.isClientSide && player != null) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key), true);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.ritual_brazier_upgrade")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.ritual_brazier_upgrade.warning")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.ritual_brazier_upgrade.meme")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
    }
}
