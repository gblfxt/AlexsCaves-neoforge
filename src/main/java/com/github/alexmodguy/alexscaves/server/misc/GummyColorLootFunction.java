package com.github.alexmodguy.alexscaves.server.misc;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

/**
 * TODO: Loot function system changed in 1.21
 *
 * LootItemConditionalFunction.Serializer was removed.
 * Now uses Codecs for serialization.
 *
 * Need to:
 * 1. Create a MapCodec for this function
 * 2. Register using new loot function type registration
 * 3. Update any usages to use the new API
 */
public class GummyColorLootFunction extends LootItemConditionalFunction {

    public static final MapCodec<GummyColorLootFunction> CODEC = RecordCodecBuilder.mapCodec(
        instance -> commonFields(instance).apply(instance, GummyColorLootFunction::new)
    );

    protected GummyColorLootFunction(List<LootItemCondition> conditions) {
        super(conditions);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        // TODO: Implement gummy color logic
        // Original implementation set random gummy colors on items
        return stack;
    }

    @Override
    public LootItemFunctionType<? extends LootItemConditionalFunction> getType() {
        return ACLootTableRegistry.GUMMY_COLORS_LOOT_FUNCTION.get();
    }
}
