package com.bandybus.infwhat.ars.loot;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.item.ModItems;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

/**
 * 在原版锻造模板之外独立追加升级模板。
 *
 * <p>原版模板仍按原概率出现，不会减少或替换；这里只负责在条件命中时额外塞一份。
 * 每个目标表的独立概率写在该表的 loot_modifiers JSON 里。
 */
public class UpgradeTemplateLootModifier extends LootModifier {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, InfinityWhatArs.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<UpgradeTemplateLootModifier>> SERIALIZER =
            SERIALIZERS.register("upgrade_template", () -> UpgradeTemplateLootModifier.CODEC);

    public static final MapCodec<UpgradeTemplateLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, UpgradeTemplateLootModifier::new));

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }

    public UpgradeTemplateLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        boolean alreadyPresent = generatedLoot.stream()
                .anyMatch(stack -> stack.is(ModItems.RITUAL_BRAZIER_UPGRADE.get()));
        if (!alreadyPresent) {
            generatedLoot.add(new ItemStack(ModItems.RITUAL_BRAZIER_UPGRADE.get()));
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
