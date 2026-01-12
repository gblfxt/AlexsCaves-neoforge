package com.github.alexmodguy.alexscaves.server.misc;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import java.util.stream.Stream;

/**
 * Dummy biome source used internally.
 * In 1.21, BiomeSource.codec() returns MapCodec.
 * BuiltInRegistries.BIOME doesn't exist - biomes are dynamic registry.
 */
public class ACDummyBiomeSource extends BiomeSource {

    // In 1.21, codec() returns MapCodec
    private static final MapCodec<ACDummyBiomeSource> CODEC = MapCodec.unit(ACDummyBiomeSource::new);

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        // In 1.21, we can't enumerate all biomes from BuiltInRegistries
        // Return empty stream as this is a dummy source
        return Stream.empty();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int p_204238_, int p_204239_, int p_204240_, Climate.Sampler p_204241_) {
        return null;
    }
}
