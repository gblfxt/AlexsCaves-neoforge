package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.message.ArmorKeyMessage;
import com.github.alexmodguy.alexscaves.server.message.UpdateItemTagMessage;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import com.github.alexmodguy.alexscaves.server.potion.DarknessIncarnateEffect;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;

public class DarknessArmorItem extends ArmorItem implements CustomArmorPostRender, KeybindUsingArmor, UpdatesStackTags {

    public DarknessArmorItem(Holder<ArmorMaterial> armorMaterial, Type slot) {
        super(armorMaterial, slot, new Properties().rarity(ACItemRegistry.RARITY_DEMONIC));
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

    private static boolean canChargeUp(LivingEntity entity, boolean creative) {
        return (!DarknessIncarnateEffect.isInLight(entity, 11) || creative && entity instanceof Player player && player.isCreative()) && entity.getItemBySlot(EquipmentSlot.HEAD).is(ACItemRegistry.HOOD_OF_DARKNESS.get()) && !entity.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE);
    }

    public static boolean canChargeUp(ItemStack itemStack) {
        if (!hasTag(itemStack)) return true;
        CompoundTag tag = getTagOrEmpty(itemStack);
        return tag.getBoolean("CanCharge");
    }

    public static boolean hasMeter(Player player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ACItemRegistry.CLOAK_OF_DARKNESS.get()) && player.getItemBySlot(EquipmentSlot.HEAD).is(ACItemRegistry.HOOD_OF_DARKNESS.get()) && !player.hasEffect(ACEffectRegistry.DARKNESS_INCARNATE);
    }

    public static float getMeterProgress(ItemStack cloak) {
        if (!hasTag(cloak)) return 0.0F;
        CompoundTag tag = getTagOrEmpty(cloak);
        return tag.getInt("CloakCharge") / (float) AlexsCaves.COMMON_CONFIG.darknessCloakChargeTime.get();
    }

    // Client extensions are now registered via RegisterClientExtensionsEvent in ClientProxy

    // In 1.21, getEquipSound returns Holder<SoundEvent>
    @Override
    public Holder<SoundEvent> getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    // In NeoForge 1.21, onArmorTick is deprecated/removed from ArmorItem
    // Using inventoryTick with slot check instead would be one approach
    // For now, using legacy method with suppression
    @SuppressWarnings("removal")
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (stack.is(ACItemRegistry.CLOAK_OF_DARKNESS.get())) {
            if (!level.isClientSide) {
                CompoundTag tag = getTagOrEmpty(stack);
                int charge = tag.getInt("CloakCharge");
                boolean flag = false;
                if (charge < AlexsCaves.COMMON_CONFIG.darknessCloakChargeTime.get() && canChargeUp(stack)) {
                    charge += 1;
                    tag.putInt("CloakCharge", charge);
                    setTag(stack, tag);
                    flag = true;
                }
                if (flag) {
                    AlexsCaves.sendNonLocal(new UpdateItemTagMessage(player.getId(), stack), (ServerPlayer) player);
                }
            }
        }
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean held) {
        super.inventoryTick(stack, level, entity, i, held);
        if (stack.is(ACItemRegistry.CLOAK_OF_DARKNESS.get()) && entity instanceof LivingEntity living) {
            if (living.getItemBySlot(EquipmentSlot.CHEST) == stack) {
                CompoundTag tag = getTagOrEmpty(stack);
                if (!level.isClientSide) {
                    long lastLightTimestamp = tag.getLong("LastLightTimestamp");
                    long lastEquipMessageTime = tag.getLong("LastEquipMessageTime");
                    if (lastLightTimestamp <= 0 || level.getGameTime() - lastLightTimestamp > 10) {
                        tag.putLong("LastLightTimestamp", level.getGameTime());
                        tag.putBoolean("CanCharge", canChargeUp(living, true));
                        setTag(stack, tag);
                    }
                    if (lastEquipMessageTime <= 0 && entity instanceof Player player) {
                        tag.putLong("LastEquipMessageTime", level.getGameTime());
                        setTag(stack, tag);
                        player.displayClientMessage(Component.translatable("item.alexscaves.cloak_of_darkness.equip"), true);
                    }
                } else if (AlexsCaves.PROXY.getClientSidePlayer() == entity && getMeterProgress(stack) >= 1.0F && AlexsCaves.PROXY.isKeyDown(2)) {
                    AlexsCaves.sendMSGToServer(new ArmorKeyMessage(EquipmentSlot.CHEST.ordinal(), living.getId(), 2));
                    onKeyPacket(living, stack, 2);
                }
            }
        }
    }

    public void onKeyPacket(Entity wearer, ItemStack itemStack, int key) {
        if (wearer instanceof LivingEntity living && canChargeUp(living, false)) {
            CompoundTag tag = getTagOrEmpty(itemStack);
            tag.putInt("CloakCharge", 0);
            setTag(itemStack, tag);
            living.addEffect(new MobEffectInstance(ACEffectRegistry.DARKNESS_INCARNATE, AlexsCaves.COMMON_CONFIG.darknessCloakFlightTime.get(), 0, false, false, false));
        } else if (wearer instanceof Player player && !wearer.level().isClientSide) {
            player.displayClientMessage(Component.translatable("item.alexscaves.cloak_of_darkness.requires_darkness"), true);
        }
    }


    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return AlexsCaves.MODID + ":textures/armor/darkness_armor.png";
    }
}
