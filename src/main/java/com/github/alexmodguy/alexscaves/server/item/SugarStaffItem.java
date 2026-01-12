package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentRegistry;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.SpinningPeppermintEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.SugarStaffHexEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class SugarStaffItem extends Item {

    // Sugar Staff enchantments - add missing ResourceKeys
    public static final ResourceKey<Enchantment> HUMUNGOUS_HEX = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "humungous_hex"));
    public static final ResourceKey<Enchantment> SPELL_LASTING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "spell_lasting"));
    public static final ResourceKey<Enchantment> MULTIPLE_MINT = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "multiple_mint"));
    public static final ResourceKey<Enchantment> PEPPERMINT_PUNTING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "peppermint_punting"));
    public static final ResourceKey<Enchantment> SEEKCANDY = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "seekcandy"));

    public SugarStaffItem(Item.Properties properties) {
        super(properties);
    }

    // Helper to get enchantment level in 1.21
    private static int getEnchantLevel(Level level, ItemStack stack, ResourceKey<Enchantment> enchantment) {
        var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var holder = registry.getHolder(enchantment);
        return holder.map(stack::getEnchantmentLevel).orElse(0);
    }

    // Client extensions are now registered via RegisterClientExtensionsEvent in ClientProxy

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if(!level.isClientSide){
            boolean hex = player.isShiftKeyDown();
            player.swing(hand);
            Entity lookingAtEntity = SeaStaffItem.getClosestLookingAtEntityFor(level, player, 32);
            if(hex){
                Vec3 ground = ACMath.getGroundBelowPosition(player.level(), player.getEyePosition());
                SugarStaffHexEntity sugarStaffHexEntity = ACEntityRegistry.SUGAR_STAFF_HEX.get().create(player.level());
                sugarStaffHexEntity.setOwner(player);
                sugarStaffHexEntity.setPos(ground.x, ground.y, ground.z);
                sugarStaffHexEntity.setHexScale(1.0F + 0.25F * getEnchantLevel(level, itemstack, HUMUNGOUS_HEX));
                level.addFreshEntity(sugarStaffHexEntity);
                level.playSound((Player)null, player.blockPosition(), ACSoundRegistry.SUGAR_STAFF_CAST_HEX.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                sugarStaffHexEntity.setLifespan(100 + 60 * getEnchantLevel(level, itemstack, SPELL_LASTING));
                player.getCooldowns().addCooldown(this, 100);
            }else{
                int spawnIn = 3 + getEnchantLevel(level, itemstack, MULTIPLE_MINT);
                boolean flag = false;
                int despawnTime = 80;
                for (int i = 0; i < spawnIn; i++) {
                    SpinningPeppermintEntity spinningPeppermintEntity = ACEntityRegistry.SPINNING_PEPPERMINT.get().create(player.level());
                    spinningPeppermintEntity.setPos(player.position().add(0, player.getBbHeight() * 0.45F, 0));
                    if(getEnchantLevel(level, itemstack, PEPPERMINT_PUNTING) > 0){
                        spinningPeppermintEntity.setStraight(true);
                        spinningPeppermintEntity.setYRot(180 + player.getYHeadRot() + (i - 1) * 15);
                        spinningPeppermintEntity.setSpinSpeed(8F);
                        despawnTime = 20;
                    }else{
                        spinningPeppermintEntity.setStraight(false);
                        spinningPeppermintEntity.setYRot(180 + (i - 1) * 30);
                        spinningPeppermintEntity.setSpinSpeed(12F);
                    }
                    if(lookingAtEntity != null && getEnchantLevel(level, itemstack, SEEKCANDY) > 0){
                        spinningPeppermintEntity.setSeekingEntityId(lookingAtEntity.getId());
                        spinningPeppermintEntity.setSpinSpeed(50F);
                        despawnTime = 50;
                    }
                    spinningPeppermintEntity.setSpinRadius(3.5F);
                    spinningPeppermintEntity.setOwner(player);
                    spinningPeppermintEntity.setStartAngle(i * 360 / (float) spawnIn);
                    spinningPeppermintEntity.setLifespan(80);
                    level.addFreshEntity(spinningPeppermintEntity);
                }
                level.playSound((Player)null, player.blockPosition(), ACSoundRegistry.SUGAR_STAFF_CAST_PEPPERMINT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                player.getCooldowns().addCooldown(this, despawnTime);
            }
            itemstack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

}
