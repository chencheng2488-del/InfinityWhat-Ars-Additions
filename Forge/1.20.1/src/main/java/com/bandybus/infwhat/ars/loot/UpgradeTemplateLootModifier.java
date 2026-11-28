package com.bandybus.infwhat.ars.loot;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.item.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

/**
 * 把原版锻造模板的掉落按 1:1 概率替换成升级模板。
 *
 * <p>只对 JSON 里指定了 loot_table_id 的表生效；原版模板不在掉落里时什么都不做。
 * 这样既不会额外多塞一份模板，也能让升级模板和原版模板保持同等稀有度。
 */
public class UpgradeTemplateLootModifier extends LootModifier {

    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, InfinityWhatArs.MOD_ID);

    public static final RegistryObject<Codec<UpgradeTemplateLootModifier>> SERIALIZER =
            SERIALIZERS.register("upgrade_template", () -> UpgradeTemplateLootModifier.CODEC);

    public static final Codec<UpgradeTemplateLootModifier> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance).apply(instance, UpgradeTemplateLootModifier::new));

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }

    public UpgradeTemplateLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        for (int i = 0; i < generatedLoot.size(); i++) {
            ItemStack stack = generatedLoot.get(i);
            if (!stack.is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                    && !stack.is(Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE)) {
                continue;
            }
            // 1:1：原版模板和升级模板各占一半，箱子里仍然只出一份模板。
            if (context.getRandom().nextBoolean()) {
                generatedLoot.set(i, new ItemStack(ModItems.RITUAL_BRAZIER_UPGRADE.get(), stack.getCount()));
            }
        }
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
