package com.github.alexmodguy.alexscaves.server.enchantment;

/**
 * TODO: In Minecraft 1.21, the Enchantment class is now a record and final.
 * Custom enchantments cannot extend Enchantment anymore.
 *
 * Enchantments are now data-driven - define them in JSON files at:
 * data/alexscaves/enchantment/[enchantment_name].json
 *
 * Custom enchantment behavior is handled via enchantment effect components.
 * See: https://docs.neoforged.net/docs/items/enchantments/
 *
 * This class is preserved as documentation only.
 */
public class ACWeaponEnchantment {
    // Enchantment class is final in 1.21 - cannot be extended
    // All enchantments must be defined in JSON data files
    private ACWeaponEnchantment() {
        throw new UnsupportedOperationException("Enchantments are data-driven in 1.21");
    }
}
