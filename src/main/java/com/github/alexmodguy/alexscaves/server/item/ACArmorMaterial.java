package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

// ArmorMaterial is now a record in 1.21 - this helper class creates and registers them
public class ACArmorMaterial {

    private final String name;
    private final int durability;
    private final int[] damageReduction;
    private final int enchantability;
    private final Holder<SoundEvent> sound;  // Changed from SoundEvent to Holder<SoundEvent>
    private final float toughness;
    private final float knockbackResistance;
    private Supplier<Ingredient> repairIngredient = () -> Ingredient.EMPTY;

    private Holder<ArmorMaterial> holder;

    protected static final int[] MAX_DAMAGE_ARRAY = new int[]{13, 15, 16, 11};

    // In 1.21, SoundEvents.* returns Holder<SoundEvent>
    public ACArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness) {
        this(name, durability, damageReduction, enchantability, sound, toughness, 0.0F);
    }

    public ACArmorMaterial(String name, int durability, int[] damageReduction, int enchantability, Holder<SoundEvent> sound, float toughness, float knockbackResistance) {
        this.name = name;
        this.durability = durability;
        this.damageReduction = damageReduction;
        this.enchantability = enchantability;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
    }

    public void setRepairMaterial(Ingredient ingredient) {
        this.repairIngredient = () -> ingredient;
    }

    public Holder<ArmorMaterial> getHolder() {
        if (holder == null) {
            // Create the armor material record
            EnumMap<ArmorItem.Type, Integer> defenseMap = Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, damageReduction[3]);
                map.put(ArmorItem.Type.LEGGINGS, damageReduction[2]);
                map.put(ArmorItem.Type.CHESTPLATE, damageReduction[1]);
                map.put(ArmorItem.Type.HELMET, damageReduction[0]);
                map.put(ArmorItem.Type.BODY, damageReduction[1]); // For animal armor
            });

            ArmorMaterial material = new ArmorMaterial(
                defenseMap,
                enchantability,
                sound,  // Now directly using the Holder<SoundEvent>
                repairIngredient,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, name))),
                toughness,
                knockbackResistance
            );

            // Register the material
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, name);
            holder = Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, id, material);
        }
        return holder;
    }

    // Convenience method to get defense for a slot type
    public int getDefenseForType(ArmorItem.Type type) {
        return damageReduction[type.ordinal()];
    }

    // Get durability for a slot type
    public int getDurabilityForType(ArmorItem.Type type) {
        return MAX_DAMAGE_ARRAY[type.ordinal()] * durability;
    }

    public String getName() {
        return name;
    }
}
