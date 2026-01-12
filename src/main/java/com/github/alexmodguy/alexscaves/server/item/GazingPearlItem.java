package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.server.entity.util.DeepOneReaction;
import com.github.alexmodguy.alexscaves.server.level.storage.ACWorldData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.awt.*;
import java.util.List;
import java.util.Locale;

public class GazingPearlItem extends Item {

    public GazingPearlItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    // Helper methods for 1.21 DataComponents API
    private static CompoundTag getTagOrEmpty(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null ? customData.copyTag() : new CompoundTag();
    }

    private static void setTag(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static boolean hasTag(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static int getPearlColor(ItemStack stack) {
        CompoundTag tag = getTagOrEmpty(stack);
        if(tag.getBoolean("HasReputation")){
            float shine = (float) (Math.sin(System.currentTimeMillis() / 4000F) + 1F) * 0.5F;
            int reputation = tag.getInt("Reputation");
            int color = 100 - reputation;
            int rainbow = Color.HSBtoRGB(color / 200F, shine * 0.3F + 0.7F,  1F);
            return rainbow;
        }else{
            float hue = (System.currentTimeMillis() % 10000) / 10000f;
            float shine = (float) (Math.sin(System.currentTimeMillis() / 4000F) + 1F) * 0.5F;
            int rainbow = Color.HSBtoRGB(hue, shine * 0.3F + 0.7F, 1f);
            return rainbow;
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        CompoundTag tag = getTagOrEmpty(stack);
        if(tag.getBoolean("HasReputation")){
            int reputation = tag.getInt("Reputation");
            DeepOneReaction reaction = DeepOneReaction.fromReputation(reputation);
            String key = "item.alexscaves.gazing_pearl.desc_" + reaction.name().toLowerCase(Locale.ROOT);
            tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
        }
        super.appendHoverText(stack, context, tooltip, flagIn);
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean held) {
        super.inventoryTick(stack, level, entity, i, held);
        if(!level.isClientSide){
            CompoundTag tag = getTagOrEmpty(stack);
            long lastReputationTimestamp = tag.getLong("LastReputationTimestamp");
            if(lastReputationTimestamp <= 0 || level.getGameTime() - lastReputationTimestamp > 100){
                ACWorldData acWorldData = ACWorldData.get(level);
                if(acWorldData != null){
                    tag.putLong("LastReputationTimestamp", level.getGameTime());
                    tag.putBoolean("HasReputation", true);
                    tag.putInt("Reputation", acWorldData.getDeepOneReputation(entity.getUUID()));
                    setTag(stack, tag);
                }
            }
        }
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.is(ACItemRegistry.GAZING_PEARL.get()) || !newStack.is(ACItemRegistry.GAZING_PEARL.get());
    }
}
