package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.NuclearExplosionEntity;
import com.github.alexmodguy.alexscaves.server.item.tooltip.SackOfSatingTooltip;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.Optional;

public class SackOfSatingItem extends Item {

    public SackOfSatingItem() {
        super(new Item.Properties().stacksTo(1).rarity(ACItemRegistry.RARITY_SWEET));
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

    public static int getHunger(ItemStack itemStack) {
        CompoundTag compoundtag = getTagOrEmpty(itemStack);
        return compoundtag.getInt("HungerValue");
    }

    public static boolean isChewing(ItemStack itemStack, long gameTimeIn) {
        CompoundTag compoundtag = getTagOrEmpty(itemStack);
        return compoundtag.contains("ChewTimestamp") && gameTimeIn - compoundtag.getLong("ChewTimestamp") < 30;
    }

    public static boolean isExploding(ItemStack itemStack) {
        CompoundTag compoundtag = getTagOrEmpty(itemStack);
        return compoundtag.getBoolean("Exploding");
    }

    public static long getFeedTimestamp(ItemStack itemStack) {
        CompoundTag compoundtag = getTagOrEmpty(itemStack);
        return compoundtag.contains("FeedTimestamp") ? compoundtag.getLong("FeedTimestamp") : -1;
    }

    public static void setHunger(ItemStack stack, int hunger) {
        CompoundTag tag = getTagOrEmpty(stack);
        tag.putInt("HungerValue", hunger);
        setTag(stack, tag);
    }

    public static void setChewTimestamp(ItemStack stack, long timestamp) {
        CompoundTag tag = getTagOrEmpty(stack);
        tag.putLong("ChewTimestamp", timestamp);
        setTag(stack, tag);
    }

    public static void setFeedTimestamp(ItemStack stack, long timestamp) {
        CompoundTag tag = getTagOrEmpty(stack);
        tag.putLong("FeedTimestamp", timestamp);
        setTag(stack, tag);
    }

    public static void setExploding(ItemStack stack, boolean exploding) {
        CompoundTag tag = getTagOrEmpty(stack);
        tag.putBoolean("Exploding", exploding);
        setTag(stack, tag);
    }


    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new SackOfSatingTooltip(stack));
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack sackStack, ItemStack foodStack, Slot slot, ClickAction clickAction, Player player, SlotAccess slotAccess) {
        if (clickAction != ClickAction.SECONDARY || !hasTag(sackStack) || foodStack.is(ACTagRegistry.RESTRICTED_FROM_SACK_OF_SATING)) {
            return false;
        } else {
            // In 1.21, check for food properties directly on the stack
            if (!foodStack.isEmpty() && foodStack.has(DataComponents.FOOD)) {
                if(foodStack.is(ACTagRegistry.EXPLODES_SACK_OF_SATING)){
                    setExploding(sackStack, true);
                }
                int wholeHunger = calculateWholeStackHungerValue(foodStack, player);
                setHunger(sackStack, getHunger(sackStack) + wholeHunger);
                // Check if it's a bowl-based food (like stew) - use direct item comparison since BowlFoodItem no longer exists
                if(foodStack.getItem() == Items.MUSHROOM_STEW || foodStack.getItem() == Items.BEETROOT_SOUP || foodStack.getItem() == Items.RABBIT_STEW || foodStack.getItem() == Items.SUSPICIOUS_STEW){
                    ItemStack bowlStack = new ItemStack(Items.BOWL, foodStack.getCount());
                    if(!player.addItem(bowlStack)){
                        player.drop(bowlStack, false);
                    }
                }
                if(foodStack.getItem() instanceof HoneyBottleItem || foodStack.getItem() instanceof DrinkableBottledItem){
                    ItemStack bowlStack = new ItemStack(Items.GLASS_BOTTLE, foodStack.getCount());
                    if(!player.addItem(bowlStack)){
                        player.drop(bowlStack, false);
                    }
                }
                foodStack.setCount(0);
                setChewTimestamp(sackStack, player.level().getGameTime());
                return true;
            }
            return false;
        }
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean held) {
        super.inventoryTick(stack, level, entity, i, held);
        if(!hasTag(stack)){
            setTag(stack, new CompoundTag());
        }
        int hungerValue = getHunger(stack);
        long timestamp = getFeedTimestamp(stack);
        if(!level.isClientSide && hungerValue > 0 && entity instanceof Player player && !player.getAbilities().invulnerable && player.tickCount % 100 == 0 && player.canEat(false) && (timestamp == -1 || player.level().getGameTime() - timestamp > 40)){
            player.getFoodData().eat(1, 0.05F);
            setHunger(stack, hungerValue - 1);
            setFeedTimestamp(stack, player.level().getGameTime());
            level.gameEvent(player, GameEvent.EAT, player.blockPosition());
            level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
        }
        if(isChewing(stack, level.getGameTime()) && entity.tickCount % 6 == 0){
            level.playSound((Player)null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.5F, level.random.nextFloat() * 0.3F + 1.3F);
        }
        if(isExploding(stack)){
            if(!level.isClientSide){
                NuclearExplosionEntity explosion = ACEntityRegistry.NUCLEAR_EXPLOSION.get().create(level);
                explosion.setPos(entity.position().add(0, 4, 0));
                explosion.setSize(0.5F);
                explosion.setIntentionalGameDesign(true);
                level.addFreshEntity(explosion);
                setExploding(stack, false);
                stack.shrink(1);
            }
        }
    }

     public static int calculateWholeStackHungerValue(ItemStack foodStack, LivingEntity eater){
        FoodProperties foodProperties = foodStack.getFoodProperties(eater);
        if(foodProperties != null && !foodStack.is(ACTagRegistry.RESTRICTED_FROM_SACK_OF_SATING)){
            // In 1.21, FoodProperties is a record - use nutrition() method
            return foodProperties.nutrition() * foodStack.getCount();
        }
        return 0;
    }

}
