package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;

public class GingerbreadArmorItem extends ArmorItem {

    private static final double MIN_SPEED_BOOST = 0.1D;
    private static final double MAX_SPEED_BOOST = 1.0D;

    public GingerbreadArmorItem(Holder<ArmorMaterial> armorMaterial, Type slot) {
        super(armorMaterial, slot, new Properties().attributes(createAttributes(slot)));
    }

    // In 1.21, attribute modifiers are defined via Item.Properties.attributes()
    public static ItemAttributeModifiers createAttributes(Type slot) {
        EquipmentSlotGroup slotGroup = slot == Type.HELMET ? EquipmentSlotGroup.HEAD :
                                        slot == Type.CHESTPLATE ? EquipmentSlotGroup.CHEST :
                                        slot == Type.LEGGINGS ? EquipmentSlotGroup.LEGS :
                                        EquipmentSlotGroup.FEET;

        return ItemAttributeModifiers.builder()
            .add(Attributes.ARMOR, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "gingerbread_armor_" + slot.getName()),
                3.0D, AttributeModifier.Operation.ADD_VALUE), slotGroup)
            .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "gingerbread_speed_" + slot.getName()),
                MIN_SPEED_BOOST, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slotGroup)
            .build();
    }

    // Client extensions are now registered via RegisterClientExtensionsEvent in ClientProxy

    // Note: In 1.21, dynamic attribute modifiers based on durability would require
    // a different approach using component modification or events.
    // For now, we use static attributes.

    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        if (slot == EquipmentSlot.LEGS) {
            return AlexsCaves.MODID + ":textures/armor/gingerbread_armor_1.png";
        } else {
            return AlexsCaves.MODID + ":textures/armor/gingerbread_armor_0.png";
        }
    }
}
