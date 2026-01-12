package com.github.alexmodguy.alexscaves.server.misc;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Helper class for ItemStack NBT operations in 1.21
 * In 1.21, getOrCreateTag() was removed and replaced with DataComponents.CUSTOM_DATA
 */
public class ItemStackNBTHelper {

    /**
     * Gets the custom NBT data from an ItemStack, or creates empty if not present.
     * Note: This returns a copy - modifications must be set back with setCustomData.
     */
    public static CompoundTag getCustomData(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.copyTag();
    }

    /**
     * Sets custom NBT data on an ItemStack.
     */
    public static void setCustomData(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /**
     * Modifies custom data and sets it back in one operation.
     * Use this for simple read-modify-write operations.
     */
    public static CompoundTag getAndModifyCustomData(ItemStack stack) {
        CompoundTag tag = getCustomData(stack);
        // Return the tag - caller should modify it and then call setCustomData
        return tag;
    }

    /**
     * Check if the stack has any custom data.
     */
    public static boolean hasCustomData(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null && !customData.isEmpty();
    }

    /**
     * Convenience method: get int from custom data.
     */
    public static int getInt(ItemStack stack, String key) {
        return getCustomData(stack).getInt(key);
    }

    /**
     * Convenience method: put int to custom data.
     */
    public static void putInt(ItemStack stack, String key, int value) {
        CompoundTag tag = getCustomData(stack);
        tag.putInt(key, value);
        setCustomData(stack, tag);
    }

    /**
     * Convenience method: get boolean from custom data.
     */
    public static boolean getBoolean(ItemStack stack, String key) {
        return getCustomData(stack).getBoolean(key);
    }

    /**
     * Convenience method: put boolean to custom data.
     */
    public static void putBoolean(ItemStack stack, String key, boolean value) {
        CompoundTag tag = getCustomData(stack);
        tag.putBoolean(key, value);
        setCustomData(stack, tag);
    }

    /**
     * Convenience method: get float from custom data.
     */
    public static float getFloat(ItemStack stack, String key) {
        return getCustomData(stack).getFloat(key);
    }

    /**
     * Convenience method: put float to custom data.
     */
    public static void putFloat(ItemStack stack, String key, float value) {
        CompoundTag tag = getCustomData(stack);
        tag.putFloat(key, value);
        setCustomData(stack, tag);
    }

    /**
     * Convenience method: get long from custom data.
     */
    public static long getLong(ItemStack stack, String key) {
        return getCustomData(stack).getLong(key);
    }

    /**
     * Convenience method: put long to custom data.
     */
    public static void putLong(ItemStack stack, String key, long value) {
        CompoundTag tag = getCustomData(stack);
        tag.putLong(key, value);
        setCustomData(stack, tag);
    }

    /**
     * Check if custom data contains a key.
     */
    public static boolean contains(ItemStack stack, String key) {
        return getCustomData(stack).contains(key);
    }
}
