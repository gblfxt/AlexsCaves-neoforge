package com.github.alexmodguy.alexscaves.server.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ACPotPatternRegistry {

    // In 1.21, DecoratedPotPatterns registry holds DecoratedPotPattern records, not Strings
    public static final DeferredRegister<DecoratedPotPattern> DEF_REG = DeferredRegister.create(Registries.DECORATED_POT_PATTERN, AlexsCaves.MODID);

    // ResourceKeys for custom patterns
    public static final ResourceKey<DecoratedPotPattern> DINOSAUR_KEY = ResourceKey.create(Registries.DECORATED_POT_PATTERN, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "dinosaur_pottery_pattern"));
    public static final ResourceKey<DecoratedPotPattern> FOOTPRINT_KEY = ResourceKey.create(Registries.DECORATED_POT_PATTERN, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "footprint_pottery_pattern"));
    public static final ResourceKey<DecoratedPotPattern> GUARDIAN_KEY = ResourceKey.create(Registries.DECORATED_POT_PATTERN, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "guardian_pottery_pattern"));
    public static final ResourceKey<DecoratedPotPattern> HERO_KEY = ResourceKey.create(Registries.DECORATED_POT_PATTERN, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "hero_pottery_pattern"));

    // Register patterns with the deferred register
    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> DINOSAUR = DEF_REG.register("dinosaur_pottery_pattern",
        () -> new DecoratedPotPattern(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "dinosaur_pottery_pattern")));
    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> FOOTPRINT = DEF_REG.register("footprint_pottery_pattern",
        () -> new DecoratedPotPattern(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "footprint_pottery_pattern")));
    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> GUARDIAN = DEF_REG.register("guardian_pottery_pattern",
        () -> new DecoratedPotPattern(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "guardian_pottery_pattern")));
    public static final DeferredHolder<DecoratedPotPattern, DecoratedPotPattern> HERO = DEF_REG.register("hero_pottery_pattern",
        () -> new DecoratedPotPattern(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "hero_pottery_pattern")));

    // In 1.21, pot patterns are data-driven and the ITEM_TO_POT_TEXTURE map is no longer directly modifiable
    // Sherds are now automatically mapped to patterns via the registry using resource location matching
    // The expandVanillaDefinitions method is no longer needed as patterns are registered automatically
    public static void expandVanillaDefinitions() {
        // No-op in 1.21 - patterns are automatically associated via data-driven system
        // Sherd items with matching registry names are automatically mapped
    }
}
