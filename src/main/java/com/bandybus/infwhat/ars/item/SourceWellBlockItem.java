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

/** Block item of the Source Well; shows the configured output and the toggle hint. */
public class SourceWellBlockItem extends BlockItem {

    public SourceWellBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.source_well.rate",
                ArsAdditionConfig.sourceWellRate(), ArsAdditionConfig.sourceWellMax())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.source_well.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
