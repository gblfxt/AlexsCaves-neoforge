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
}
