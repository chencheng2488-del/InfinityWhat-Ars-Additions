package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Block item for the Enhanced Ritual Brazier, with the static warning tooltip. */
public class BetterRitualBrazierBlockItem extends BlockItem {

    public BetterRitualBrazierBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.infwhat_ars.better_ritual_brazier")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.infwhat_ars.better_ritual_brazier.warning")
                .withStyle(ChatFormatting.DARK_GRAY));
        boolean enabled = ArsAdditionConfig.betterBrazierEnabled();
        tooltip.add(Component.translatable(enabled
                        ? "tooltip.infwhat_ars.better_ritual_brazier.enabled"
                        : "tooltip.infwhat_ars.better_ritual_brazier.disabled")
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
