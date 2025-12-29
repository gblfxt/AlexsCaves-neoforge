package com.github.alexmodguy.alexscaves.server.misc;

import net.minecraft.core.Holder;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;

public class ACVanillaMapUtil {
    // In 1.21, MapDecoration.Type was replaced with a registry system.
    // For now, use the built-in TARGET_X decoration for underground cabin maps.
    // TODO: Register a custom MapDecorationType when proper registration is implemented
    public static Holder<MapDecorationType> getUndergroundCabinMapDecoration() {
        return MapDecorationTypes.TARGET_X;
    }

    public static byte getMapIconRenderOrdinal(Holder<MapDecorationType> type) {
        // This method is no longer needed with the new system
        // The renderer uses the decoration type's asset ID directly
        return 0;
    }
}
