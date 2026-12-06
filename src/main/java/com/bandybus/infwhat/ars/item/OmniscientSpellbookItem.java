package com.bandybus.infwhat.ars.item;

import com.bandybus.infwhat.ars.config.ArsAdditionConfig;
import com.hollingsworth.arsnouveau.common.items.Glyph;
import net.minecraftforge.registries.ForgeRegistries;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.common.capability.IPlayerCap;
import com.hollingsworth.arsnouveau.common.capability.CapabilityRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Opt-in knowledge skip: unlocks every non-starter glyph registered with Ars Nouveau.
 *
 * <p>The item is inert unless {@code spellbook.enableOmniscientSpellbook} is enabled. It only
 * touches the player's glyph knowledge; spell costs, tiers and recipes are unchanged.
 */
public class OmniscientSpellbookItem extends Item {

    public OmniscientSpellbookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (!ArsAdditionConfig.omniscientSpellbookEnabled()) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.spellbook.disabled"), true);
            return InteractionResultHolder.fail(stack);
        }

        IPlayerCap cap = CapabilityRegistry.getPlayerDataCap(player).orElse(null);
        if (cap == null) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.spellbook.no_cap"), true);
            return InteractionResultHolder.fail(stack);
        }

        List<AbstractSpellPart> available = ForgeRegistries.ITEMS.getValues().stream()
                .filter(item -> item instanceof Glyph)
                .map(item -> ((Glyph) item).spellPart)
                .filter(part -> part != null && !part.defaultedStarterGlyph())
                .filter(AbstractSpellPart::shouldShowInSpellBook)
                .toList();
        Set<AbstractSpellPart> unlocked = new HashSet<>(cap.getKnownGlyphs());
        int added = 0;
        for (AbstractSpellPart part : available) {
            if (unlocked.add(part)) {
                added++;
            }
        }
        if (added == 0) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                    "message.infwhat_ars.spellbook.already_known"), true);
            return InteractionResultHolder.success(stack);
        }

        cap.setKnownGlyphs(unlocked);
        CapabilityRegistry.EventHandler.syncPlayerCap(player);
        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(
                "message.infwhat_ars.spellbook.unlocked", added), true);
        if (ArsAdditionConfig.consumeOmniscientSpellbook()
                && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.omniscient_spellbook")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent("tooltip.infwhat_ars.omniscient_spellbook.warning")
                .withStyle(ChatFormatting.DARK_GRAY));
        boolean enabled = ArsAdditionConfig.omniscientSpellbookEnabled();
        tooltip.add(new net.minecraft.network.chat.TranslatableComponent(enabled
                        ? "tooltip.infwhat_ars.omniscient_spellbook.enabled"
                        : "tooltip.infwhat_ars.omniscient_spellbook.disabled")
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
