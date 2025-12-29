package com.github.alexmodguy.alexscaves.server.block.grower;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public class AncientTreeGrower {
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANCIENT_TREE =
        ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "ancient_tree"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_ANCIENT_TREE =
        ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "giant_ancient_tree"));

    // TreeGrower with mega tree support (3x3 sapling pattern)
    public static final TreeGrower GROWER = new TreeGrower(
        AlexsCaves.MODID + ":ancient",
        0.0F,  // secondaryChance
        Optional.empty(),  // megaTree (2x2)
        Optional.of(GIANT_ANCIENT_TREE),  // secondaryMegaTree (for 3x3, we use mega)
        Optional.of(ANCIENT_TREE),  // tree
        Optional.empty(),  // secondaryTree
        Optional.empty(),  // flowers
        Optional.empty()   // secondaryFlowers
    );
}
