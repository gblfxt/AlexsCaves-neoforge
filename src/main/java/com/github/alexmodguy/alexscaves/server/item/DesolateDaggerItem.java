package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentRegistry;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.DesolateDaggerEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class DesolateDaggerItem extends SwordItem {
    public DesolateDaggerItem() {
        // In 1.21, SwordItem takes (Tier, Properties) - attack values set via properties
        super(Tiers.DIAMOND, new Item.Properties()
            .rarity(ACItemRegistry.RARITY_DEMONIC)
            .attributes(createAttributes()));
    }

    // In 1.21, attribute modifiers are defined via Item.Properties.attributes()
    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "desolate_dagger_attack_damage"),
                3.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)  // Diamond base is 3, +0 = 3 total
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "desolate_dagger_attack_speed"),
                -2.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)  // -2F attack speed
            .build();
    }

    // Helper to get enchantment level - TODO: implement properly with 1.21 data-driven system
    private static int getEnchantmentLevel(ItemStack stack, Object enchantmentKey) {
        // Enchantments are data-driven in 1.21 - this is a stub
        return 0;
    }

    public int getMaxDamage(ItemStack stack) {
        return 360;
    }

    public boolean hurtEnemy(ItemStack stack, LivingEntity hurt, LivingEntity player) {
        if (super.hurtEnemy(stack, hurt, player)) {
            int delayedLevel = getEnchantmentLevel(stack, ACEnchantmentRegistry.IMPENDING_STAB);
            for(int i = 0; i < 1 + getEnchantmentLevel(stack, ACEnchantmentRegistry.DOUBLE_STAB); i++){
                DesolateDaggerEntity daggerEntity = ACEntityRegistry.DESOLATE_DAGGER.get().create(player.level());
                daggerEntity.setTargetId(hurt.getId());
                daggerEntity.copyPosition(player);
                daggerEntity.setItemStack(stack);
                daggerEntity.orbitFor = (delayedLevel > 0 ? 40 : 20) + player.getRandom().nextInt(10);
                player.level().addFreshEntity(daggerEntity);
            }
            return true;
        } else {
            return false;
        }
    }

    public boolean isValidRepairItem(ItemStack itemStack, ItemStack repairWith) {
        return repairWith.is(ACItemRegistry.PURE_DARKNESS.get());
    }

}
