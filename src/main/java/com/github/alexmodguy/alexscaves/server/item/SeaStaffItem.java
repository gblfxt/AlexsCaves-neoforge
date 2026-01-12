package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.WaterBoltEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class SeaStaffItem extends Item {

    // Sea Staff enchantments - ResourceKeys
    public static final ResourceKey<Enchantment> SOAK_SEEKING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "soak_seeking"));
    public static final ResourceKey<Enchantment> TRIPLE_SPLASH = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "triple_splash"));
    public static final ResourceKey<Enchantment> ENVELOPING_BUBBLE = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "enveloping_bubble"));
    public static final ResourceKey<Enchantment> BOUNCING_BOLT = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "bouncing_bolt"));
    public static final ResourceKey<Enchantment> SEAPAIRING = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "seapairing"));

    public SeaStaffItem(Item.Properties properties) {
        super(properties);
    }

    // Client extensions are now registered via RegisterClientExtensionsEvent in ClientProxy

    // Helper to get enchantment level in 1.21
    private static int getEnchantLevel(Level level, ItemStack stack, ResourceKey<Enchantment> enchantment) {
        var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var holder = registry.getHolder(enchantment);
        return holder.map(stack::getEnchantmentLevel).orElse(0);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        level.playSound((Player) null, player.getX(), player.getY(), player.getZ(), ACSoundRegistry.SEA_STAFF_CAST.get(), SoundSource.PLAYERS, 0.5F, (level.getRandom().nextFloat() * 0.45F + 0.75F));
        player.swing(hand);
        float seekAmount = getEnchantLevel(level, itemstack, SOAK_SEEKING);
        if (!level.isClientSide) {
            double dist = 128;
            Entity closestValid = getClosestLookingAtEntityFor(level, player, dist);
            int bolts = getEnchantLevel(level, itemstack, TRIPLE_SPLASH) > 0 ? 3 : 1;
            for(int i = 0; i < bolts; i++){
                float shootRot = i == 0 ? 0 : i == 1 ? -50 : 50;
                WaterBoltEntity bolt = new WaterBoltEntity(level, player);
                float rot = player.yHeadRot + (hand == InteractionHand.MAIN_HAND ? 45 : -45);
                bolt.setPos(player.getX() - (double) (player.getBbWidth()) * 1.1F * (double) Mth.sin(rot * ((float) Math.PI / 180F)), player.getEyeY() - (double) 0.4F, player.getZ() + (double) (player.getBbWidth()) * 1.1F * (double) Mth.cos(rot * ((float) Math.PI / 180F)));
                bolt.shootFromRotation(player, player.getXRot(), player.getYRot() + shootRot, -20.0F, i > 0 ? 1F : 2F, 12F);
                if (getEnchantLevel(level, itemstack, ENVELOPING_BUBBLE) > 0) {
                    bolt.setBubbling(player.getRandom().nextBoolean());
                }
                if (getEnchantLevel(level, itemstack, BOUNCING_BOLT) > 0) {
                    bolt.ricochet = true;
                }
                bolt.seekAmount = 0.3F + seekAmount * 0.2F;
                if (closestValid != null) {
                    bolt.setArcingTowards(closestValid.getUUID());
                }
                level.addFreshEntity(bolt);
            }

        }
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            itemstack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    public static Entity getClosestLookingAtEntityFor(Level level, Player player, double dist) {
        Entity closestValid = null;
        Vec3 playerEyes = player.getEyePosition(1.0F);
        HitResult hitresult = level.clip(new ClipContext(playerEyes, playerEyes.add(player.getLookAngle().scale(dist)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (hitresult instanceof EntityHitResult) {
            Entity entity = ((EntityHitResult) hitresult).getEntity();
            if (!entity.equals(player) && !player.isAlliedTo(entity) && !entity.isAlliedTo(player) && entity instanceof Mob && player.hasLineOfSight(entity)) {
                closestValid = entity;
            }
        } else {
            Vec3 at = hitresult.getLocation();
            AABB around = new AABB(at.add(-0.5F, -0.5F, -0.5F), at.add(0.5F, 0.5F, 0.5F)).inflate(15);
            for (Entity entity : level.getEntitiesOfClass(LivingEntity.class, around.inflate(dist))) {
                if (!entity.equals(player) && !player.isAlliedTo(entity) && !entity.isAlliedTo(player) && entity instanceof Mob && player.hasLineOfSight(entity)) {
                    if (closestValid == null || entity.distanceToSqr(at) < closestValid.distanceToSqr(at)) {
                        closestValid = entity;
                    }
                }
            }
        }
        return closestValid;
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean held) {
        super.inventoryTick(stack, level, entity, i, held);
        boolean using = entity instanceof LivingEntity living && living.getUseItem().equals(stack);
        if (!level.isClientSide) {
            if (getEnchantLevel(level, stack, SEAPAIRING) > 0 && !using) {
                if (level.random.nextFloat() < 0.02F) {
                    if (entity.isInWaterRainOrBubble()) {
                        stack.setDamageValue(Math.min(0, stack.getDamageValue() - 1));
                    }
                }
            }
        }
    }

}
