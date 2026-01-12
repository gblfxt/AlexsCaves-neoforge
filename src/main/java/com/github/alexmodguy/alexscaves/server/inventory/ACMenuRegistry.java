package com.github.alexmodguy.alexscaves.server.inventory;

import net.minecraft.core.registries.Registries;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ACMenuRegistry {

    public static final DeferredRegister<MenuType<?>> DEF_REG = DeferredRegister.create(Registries.MENU, AlexsCaves.MODID);

    @SuppressWarnings("unchecked")
    public static final DeferredHolder<MenuType<?>, MenuType<SpelunkeryTableMenu>> SPELUNKERY_TABLE_MENU = (DeferredHolder) DEF_REG.register("spelunkery_table_menu", () -> new MenuType<>(SpelunkeryTableMenu::new, FeatureFlags.DEFAULT_FLAGS));
    @SuppressWarnings("unchecked")
    public static final DeferredHolder<MenuType<?>, MenuType<NuclearFurnaceMenu>> NUCLEAR_FURNACE_MENU = (DeferredHolder) DEF_REG.register("nuclear_furnace_menu", () -> new MenuType<>(NuclearFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));

}
