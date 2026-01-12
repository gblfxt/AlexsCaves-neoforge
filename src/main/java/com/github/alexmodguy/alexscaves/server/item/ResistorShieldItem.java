package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.List;

public class ResistorShieldItem extends ShieldItem {

    public ResistorShieldItem() {
        super(new Item.Properties().stacksTo(1).durability(1000).rarity(Rarity.UNCOMMON));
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

    // Helper to get enchantment level - enchantments are data-driven in 1.21
    private static int getEnchantmentLevel(ItemStack stack, Object enchantmentKey) {
        // TODO: Implement proper enchantment lookup using registry
        return 0;
    }

    // Client extensions are now registered via RegisterClientExtensionsEvent in ClientProxy

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemstack = player.getItemInHand(interactionHand);
        player.startUsingItem(interactionHand);
        if (player.isShiftKeyDown()) {
            setPolarity(itemstack, !isScarlet(itemstack));
        }
        player.playSound(ACSoundRegistry.RESITOR_SHIELD_SPIN.get());
        return InteractionResultHolder.consume(itemstack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        tooltip.add(Component.translatable("item.alexscaves.resistor_shield.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int timeUsing) {
        super.onUseTick(level, living, stack, timeUsing);
        int i = getUseDuration(stack, living) - timeUsing;
        boolean scarlet = isScarlet(stack);
        boolean firstHit = i >= 10 && i <= 12;
        int slamEnchantAmount = getEnchantmentLevel(stack, ACEnchantmentRegistry.HEAVY_SLAM);
        float range = 5F;
        if (level.isClientSide) {
            setUseTime(stack, i);
            if(i == 10){
                living.playSound(ACSoundRegistry.RESITOR_SHIELD_SLAM.get());
            }
            if (i >= 10 && i % 5 == 0) {
                AlexsCaves.PROXY.playWorldSound(living, (byte) (scarlet ? 9 : 10));
                Vec3 particlesFrom = living.position().add(0, 0.2, 0);
                float particleMax = 5 + living.getRandom().nextInt(5);
                for (int particles = 0; particles < particleMax; particles++) {
                    Vec3 vec3 = new Vec3((living.getRandom().nextFloat() - 0.5) * 0.3F, (living.getRandom().nextFloat() - 0.5) * 0.3F, range * 0.5F + range * 0.5F * living.getRandom().nextFloat()).yRot((float) ((particles / particleMax) * Math.PI * 2)).add(particlesFrom);
                    if (scarlet) {
                        level.addParticle(ACParticleRegistry.SCARLET_SHIELD_LIGHTNING.get(), vec3.x, vec3.y, vec3.z, particlesFrom.x, particlesFrom.y, particlesFrom.z);
                    } else {
                        level.addParticle(ACParticleRegistry.AZURE_SHIELD_LIGHTNING.get(), particlesFrom.x, particlesFrom.y, particlesFrom.z, vec3.x, vec3.y, vec3.z);
                    }
                }
            }
        }
        if (i >= 10 && i % 5 == 0) {
            AABB bashBox = living.getBoundingBox().inflate(5, 1, 5);
            for (LivingEntity entity : living.level().getEntitiesOfClass(LivingEntity.class, bashBox)) {
                if (!living.isAlliedTo(entity) && !entity.equals(living) && entity.distanceTo(living) <= range) {
                    entity.hurt(living.damageSources().mobAttack(living), firstHit ? 6 + (slamEnchantAmount * 3) : 2);
                    if (scarlet) {
                        entity.knockback(firstHit ? 0.5D : 0.2D, entity.getX() - living.getX(), entity.getZ() - living.getZ());
                    } else {
                        entity.knockback(firstHit ? 0.5D : 0.2D, living.getX() - living.getX(), living.getZ() - entity.getZ());
                    }
                }
            }
        }
        if (i == 10 && !level.isClientSide) {
            stack.hurtAndBreak(1, living, EquipmentSlot.MAINHAND);
        }
    }

    public boolean isValidRepairItem(ItemStack item, ItemStack repairItem) {
        return repairItem.is(ACItemRegistry.SCARLET_NEODYMIUM_INGOT.get()) || repairItem.is(ACItemRegistry.AZURE_NEODYMIUM_INGOT.get()) || super.isValidRepairItem(item, repairItem);
    }

    public void releaseUsing(ItemStack stack, Level level, LivingEntity player, int useTimeLeft) {
        super.releaseUsing(stack, level, player, useTimeLeft);
        AlexsCaves.PROXY.clearSoundCacheFor(player);
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean held) {
        super.inventoryTick(stack, level, entity, i, held);
        if (getUseTime(stack) != 0 && entity instanceof LivingEntity living && !living.getUseItem().equals(stack)) {
            setUseTime(stack, 0);
            CompoundTag tag = getTagOrEmpty(stack);
            tag.putInt("PrevUseTime", 0);
            setTag(stack, tag);
        }
        if (level.isClientSide) {
            boolean scarlet = isScarlet(stack);
            int switchTime = getSwitchTime(stack);
            CompoundTag tag = getTagOrEmpty(stack);
            if (tag.getInt("PrevSwitchTime") != tag.getInt("SwitchTime")) {
                tag.putInt("PrevSwitchTime", getSwitchTime(stack));
                setTag(stack, tag);
            }
            if (scarlet && switchTime < 5.0F) {
                setSwitchTime(stack, switchTime + 1);
            }
            if (!scarlet && switchTime > 0.0F) {
                setSwitchTime(stack, switchTime - 1);
            }
        }
    }

    public static void setUseTime(ItemStack stack, int useTime) {
        CompoundTag tag = getTagOrEmpty(stack);
        tag.putInt("PrevUseTime", getUseTime(stack));
        tag.putInt("UseTime", useTime);
        setTag(stack, tag);
    }

    public static void setSwitchTime(ItemStack stack, int useTime) {
        CompoundTag tag = getTagOrEmpty(stack);
        tag.putInt("PrevSwitchTime", getSwitchTime(stack));
        tag.putInt("SwitchTime", useTime);
        setTag(stack, tag);
    }


    public static void setPolarity(ItemStack stack, boolean scarlet) {
        CompoundTag tag = getTagOrEmpty(stack);
        tag.putBoolean("Polarity", scarlet);
        setTag(stack, tag);
    }

    public static int getUseTime(ItemStack stack) {
        if (!hasTag(stack)) return 0;
        CompoundTag compoundtag = getTagOrEmpty(stack);
        return compoundtag.getInt("UseTime");
    }

    public static float getLerpedUseTime(ItemStack stack, float f) {
        if (!hasTag(stack)) return 0F;
        CompoundTag compoundtag = getTagOrEmpty(stack);
        float prev = (float) compoundtag.getInt("PrevUseTime");
        float current = (float) compoundtag.getInt("UseTime");
        return prev + f * (current - prev);
    }

    public static int getSwitchTime(ItemStack stack) {
        if (!hasTag(stack)) return 0;
        CompoundTag compoundtag = getTagOrEmpty(stack);
        return compoundtag.getInt("SwitchTime");
    }

    public static float getLerpedSwitchTime(ItemStack stack, float f) {
        if (!hasTag(stack)) return 0F;
        CompoundTag compoundtag = getTagOrEmpty(stack);
        float prev = (float) compoundtag.getInt("PrevSwitchTime");
        float current = (float) compoundtag.getInt("SwitchTime");
        return prev + f * (current - prev);
    }

    public static boolean isScarlet(ItemStack stack) {
        if (!hasTag(stack)) return false;
        CompoundTag compoundtag = getTagOrEmpty(stack);
        return compoundtag.getBoolean("Polarity");
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.is(ACItemRegistry.RESISTOR_SHIELD.get()) || !newStack.is(ACItemRegistry.RESISTOR_SHIELD.get());
    }
}
