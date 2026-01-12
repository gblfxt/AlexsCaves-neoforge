package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.NeoForgeMod;

import javax.annotation.Nullable;

public class DivingArmorItem extends ArmorItem {

    // In 1.21, we use the built-in armor attribute system
    // Custom attributes like swim speed need to be added via ItemAttributeModifiers

    public DivingArmorItem(Holder<ArmorMaterial> armorMaterial, Type slot) {
        super(armorMaterial, slot, new Properties());
    }

    // Client extensions are now registered via RegisterClientExtensionsEvent in ClientProxy

    // In 1.21, attribute modifiers are handled through item properties or data components
    // For swim speed bonus, this would need to be added via custom properties
    // TODO: Add swim speed bonus for leggings via ItemAttributeModifiers.Builder in properties

    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (slot == EquipmentSlot.LEGS) {
            return AlexsCaves.MODID + ":textures/armor/diving_suit_1.png";
        } else {
            return AlexsCaves.MODID + ":textures/armor/diving_suit_0.png";
        }
    }
}
