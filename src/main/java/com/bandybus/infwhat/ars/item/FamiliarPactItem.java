package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.client.screen.FamiliarPactScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Opens the familiar selection screen; the server validates and unlocks the choice. */
public class FamiliarPactItem extends Item {

    public FamiliarPactItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            if (FMLEnvironment.dist.isClient()) {
            FamiliarPactScreen.open();
        }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.infwhat_ars.familiar_pact")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.infwhat_ars.familiar_pact.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}

