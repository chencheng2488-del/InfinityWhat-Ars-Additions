package com.bandybus.infwhat.ars.loot;

import com.bandybus.infwhat.ars.InfinityWhatArs;
import com.bandybus.infwhat.ars.item.ModItems;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Adds the ritual brazier upgrade template on top of vanilla loot. */
public class UpgradeTemplateLootModifier extends LootModifier {

    public static final DeferredRegister<GlobalLootModifierSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.LOOT_MODIFIER_SERIALIZERS, InfinityWhatArs.MOD_ID);

    public static final RegistryObject<Serializer> SERIALIZER =
            SERIALIZERS.register("upgrade_template", Serializer::new);

    public static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
        SERIALIZERS.register(bus);
    }

    public UpgradeTemplateLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    public LootItemCondition[] conditions() {
        return conditions;
    }

    @Override
    protected @NotNull List<ItemStack> doApply(List<ItemStack> generatedLoot, LootContext context) {
        boolean alreadyPresent = generatedLoot.stream()
                .anyMatch(stack -> stack.is(ModItems.RITUAL_BRAZIER_UPGRADE.get()));
        if (!alreadyPresent) {
            generatedLoot.add(new ItemStack(ModItems.RITUAL_BRAZIER_UPGRADE.get()));
        }
        return generatedLoot;
    }

    public static final class Serializer extends GlobalLootModifierSerializer<UpgradeTemplateLootModifier> {
        @Override
        public UpgradeTemplateLootModifier read(ResourceLocation location, JsonObject json,
                                                LootItemCondition[] conditions) {
            return new UpgradeTemplateLootModifier(conditions);
        }

        @Override
        public JsonObject write(UpgradeTemplateLootModifier instance) {
            return makeConditions(instance.conditions());
        }
    }
}
