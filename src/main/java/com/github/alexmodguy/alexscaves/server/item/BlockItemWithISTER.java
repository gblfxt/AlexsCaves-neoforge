package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexthe666.citadel.item.BlockItemWithSupplier;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Block item with custom ISTER rendering.
 * Client extensions are registered via RegisterClientExtensionsEvent in ClientProxy.
 */
public class BlockItemWithISTER extends BlockItemWithSupplier {

    public BlockItemWithISTER(DeferredHolder<Block, Block> blockSupplier, Properties props) {
        super(blockSupplier, props);
    }
}
