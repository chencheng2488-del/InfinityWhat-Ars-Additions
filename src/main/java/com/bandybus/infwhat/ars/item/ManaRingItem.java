package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.hollingsworth.arsnouveau.setup.registry.CapabilityRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * Mana Ring: restores player mana every tick while equipped in a Curios ring slot.
 *
 * <p>Only the caster's mana is touched; Ars source machines and networks are unaffected. The
 * feature is opt-in through the config because it removes the spell resource constraint.
 */
public class ManaRingItem extends Item implements ICurioItem {

    public ManaRingItem(Properties properties) {
        super(properties);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity wearer = slotContext.entity();
        if (!(wearer instanceof Player player) || player.level().isClientSide) {
            return;
        }
        if (!ArsAdditionConfig.manaRingEnabled()) {
            return;
        }
        var mana = CapabilityRegistry.getMana(player);
        if (mana != null) {
            mana.addMana(ArsAdditionConfig.manaRingRegen());
        }
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "ring".equals(slotContext.identifier());
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.infwhat_ars.mana_ring")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.infwhat_ars.mana_ring.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
        boolean enabled = ArsAdditionConfig.manaRingEnabled();
        tooltip.add(Component.translatable(enabled
                        ? "tooltip.infwhat_ars.mana_ring.enabled"
                        : "tooltip.infwhat_ars.mana_ring.disabled")
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (enabled) {
            tooltip.add(Component.translatable("tooltip.infwhat_ars.mana_ring.rate",
                    ArsAdditionConfig.manaRingRegen()).withStyle(ChatFormatting.GRAY));
        }
    }
}
