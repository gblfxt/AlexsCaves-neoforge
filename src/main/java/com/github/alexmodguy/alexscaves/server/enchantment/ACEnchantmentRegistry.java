package com.github.alexmodguy.alexscaves.server.enchantment;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * TODO: Enchantment system completely rewritten in Minecraft 1.21
 *
 * In 1.21, enchantments are now:
 * - Data-driven (defined in JSON files in data/modid/enchantment/)
 * - The Enchantment class is now a record and final (cannot extend)
 * - EnchantmentCategory was removed
 * - Custom enchantment behavior uses enchantment effect components
 *
 * This mod's enchantments need to be migrated to the new system:
 * 1. Create JSON files for each enchantment in data/alexscaves/enchantment/
 * 2. Define enchantment effects using the new component system
 * 3. Use ResourceKey references instead of DeferredHolder for enchantments
 *
 * For now, providing ResourceKey references that can be used once the
 * JSON files are created.
 */
public class ACEnchantmentRegistry {
    // ResourceKeys for enchantments - these will work once JSON files are created
    public static final ResourceKey<Enchantment> FIELD_EXTENSION = key("field_extension");
    public static final ResourceKey<Enchantment> CRYSTALLIZATION = key("crystallization");
    public static final ResourceKey<Enchantment> FERROUS_HASTE = key("ferrous_haste");
    public static final ResourceKey<Enchantment> ARROW_INDUCTING = key("arrow_inducting");
    public static final ResourceKey<Enchantment> HEAVY_SLAM = key("heavy_slam");
    public static final ResourceKey<Enchantment> SWIFTWOOD = key("swiftwood");
    public static final ResourceKey<Enchantment> BONKING = key("bonking");
    public static final ResourceKey<Enchantment> DAZING_SWEEP = key("dazing_sweep");
    public static final ResourceKey<Enchantment> PLUMMETING_FLIGHT = key("plummeting_flight");
    public static final ResourceKey<Enchantment> CHAIN_LIGHTNING = key("chain_lightning");
    public static final ResourceKey<Enchantment> IRRADIATING = key("irradiating");
    public static final ResourceKey<Enchantment> UNDEAD_INFERNO = key("undead_inferno");
    public static final ResourceKey<Enchantment> SIREN_GRACE = key("siren_grace");
    public static final ResourceKey<Enchantment> RAGE_OF_THE_SEA = key("rage_of_the_sea");
    public static final ResourceKey<Enchantment> CALL_THE_DEEP = key("call_the_deep");
    public static final ResourceKey<Enchantment> PARASITIC_CURSE = key("parasitic_curse");
    public static final ResourceKey<Enchantment> MIND_READING = key("mind_reading");
    public static final ResourceKey<Enchantment> VENGEFUL_GAZE = key("vengeful_gaze");
    public static final ResourceKey<Enchantment> DOUBLE_TAP = key("double_tap");
    public static final ResourceKey<Enchantment> FLETCHING = key("fletching");
    public static final ResourceKey<Enchantment> SUPER_SIZED = key("super_sized");
    public static final ResourceKey<Enchantment> BOUNCY = key("bouncy");
    public static final ResourceKey<Enchantment> SUGARY_GRAB = key("sugary_grab");
    public static final ResourceKey<Enchantment> FROSTING = key("frosting");
    public static final ResourceKey<Enchantment> HONEYED = key("honeyed");
    public static final ResourceKey<Enchantment> IMPENDING_STAB = key("impending_stab");
    public static final ResourceKey<Enchantment> SATED_BLADE = key("sated_blade");
    public static final ResourceKey<Enchantment> FAR_FLUNG = key("far_flung");
    public static final ResourceKey<Enchantment> SHARP_CANE = key("sharp_cane");
    public static final ResourceKey<Enchantment> STRAIGHT_HOOK = key("straight_hook");
    public static final ResourceKey<Enchantment> GAMMA_RAY = key("gamma_ray");

    // Totem of Possession enchantments
    public static final ResourceKey<Enchantment> SIGHTLESS = key("sightless");
    public static final ResourceKey<Enchantment> DETONATING_DEATH = key("detonating_death");
    public static final ResourceKey<Enchantment> RAPID_POSSESSION = key("rapid_possession");
    public static final ResourceKey<Enchantment> ASTRAL_TRANSFERRING = key("astral_transferring");

    // Dreadbow enchantments
    public static final ResourceKey<Enchantment> TWILIGHT_PERFECTION = key("twilight_perfection");
    public static final ResourceKey<Enchantment> RELENTLESS_DARKNESS = key("relentless_darkness");
    public static final ResourceKey<Enchantment> SHADED_RESPITE = key("shaded_respite");

    // Sugar Staff enchantments
    public static final ResourceKey<Enchantment> CONFECTIONARY_RAIN = key("confectionary_rain");
    public static final ResourceKey<Enchantment> GUMMY_VOLLEY = key("gummy_volley");

    // Radioactive item enchantments
    public static final ResourceKey<Enchantment> TOXIC_FALLOUT = key("toxic_fallout");

    // Extinction Spear enchantments
    public static final ResourceKey<Enchantment> HERD_PHALANX = key("herd_phalanx");
    public static final ResourceKey<Enchantment> CHOMPING_SPIRIT = key("chomping_spirit");

    // Raygun enchantments
    public static final ResourceKey<Enchantment> SOLAR = key("solar");
    public static final ResourceKey<Enchantment> X_RAY = key("x_ray");
    public static final ResourceKey<Enchantment> ENERGY_EFFICIENCY = key("energy_efficiency");

    // Desolate Dagger enchantments
    public static final ResourceKey<Enchantment> FORGETFUL_CURSE = key("forgetful_curse");
    public static final ResourceKey<Enchantment> DOUBLE_STAB = key("double_stab");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, name));
    }

    // Helper method to check enchantment level - works with the new system
    public static int getEnchantmentLevel(net.minecraft.world.item.ItemStack stack, ResourceKey<Enchantment> enchantment, net.minecraft.core.RegistryAccess registryAccess) {
        var registry = registryAccess.registryOrThrow(Registries.ENCHANTMENT);
        var holder = registry.getHolder(enchantment);
        if (holder.isPresent()) {
            return stack.getEnchantmentLevel(holder.get());
        }
        return 0;
    }

    // Helper to get vanilla enchantment level from entity's main hand item
    public static int getEnchantmentLevelFromEntity(net.minecraft.world.entity.LivingEntity entity, ResourceKey<Enchantment> enchantment) {
        var registryAccess = entity.level().registryAccess();
        var registry = registryAccess.registryOrThrow(Registries.ENCHANTMENT);
        var holder = registry.getHolder(enchantment);
        if (holder.isPresent()) {
            return net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel(holder.get(), entity);
        }
        return 0;
    }

    // Helper to check if entity has aqua affinity (checks helmet)
    public static boolean hasAquaAffinity(net.minecraft.world.entity.LivingEntity entity) {
        return getEnchantmentLevelFromEntity(entity, net.minecraft.world.item.enchantment.Enchantments.AQUA_AFFINITY) > 0;
    }

    // Helper to get block efficiency level
    public static int getBlockEfficiency(net.minecraft.world.entity.LivingEntity entity) {
        return getEnchantmentLevelFromEntity(entity, net.minecraft.world.item.enchantment.Enchantments.EFFICIENCY);
    }

    // Stub for old constants - these are now ResourceKeys defined above
    // TODO: These need to be replaced with actual enchantment item tag lookups
    public static final Object GALENA_GAUNTLET = null;
    public static final Object RESISTOR_SHIELD = null;
    public static final Object PRIMITIVE_CLUB = null;
    public static final Object EXTINCTION_SPEAR = null;
    public static final Object RAYGUN = null;
    public static final Object ORTHOLANCE = null;
    public static final Object MAGIC_CONCH = null;
    public static final Object SEA_STAFF = null;
    public static final Object TOTEM_OF_POSSESSION = null;
    public static final Object DESOLATE_DAGGER = null;
    public static final Object DREADBOW = null;
    public static final Object FROSTMINT_SPEAR = null;
    public static final Object CANDY_CANE_SWORD = null;
    public static final Object FLINGING = IMPENDING_STAB; // Alias for the spear enchantment
    public static final Object TSUNAMI = RAGE_OF_THE_SEA; // Alias for the sea staff enchantment

    // Stub for adding enchantment items to creative tabs - TODO: implement properly
    public static void addAllEnchantsToCreativeTab(net.minecraft.world.item.CreativeModeTab.Output output, Object enchantmentCategory) {
        // In 1.21, enchantments are data-driven and enchanted books are added differently
        // This would need to iterate through registered enchantments and add enchanted books
        // For now, this is a no-op stub
    }
}
