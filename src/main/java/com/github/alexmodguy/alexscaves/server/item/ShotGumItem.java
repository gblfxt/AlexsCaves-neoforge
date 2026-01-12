package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.GumballEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Predicate;

public class ShotGumItem extends Item implements UpdatesStackTags, AlwaysCombinableOnAnvil {

    public static final Predicate<ItemStack> AMMO = (stack) -> {
        return stack.getItem() == ACItemRegistry.GUMBALL_PILE.get().asItem();
    };
    public static final int MAX_AMMO = 4;

    // Shot Gum enchantments - ResourceKeys
    public static final ResourceKey<Enchantment> TARGETED_RICOCHET = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "targeted_ricochet"));
    public static final ResourceKey<Enchantment> TRIPLE_SPLIT = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "triple_split"));
    public static final ResourceKey<Enchantment> EXPLOSIVE_FLAVOR = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "explosive_flavor"));
    public static final ResourceKey<Enchantment> BOUNCY_BALL = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "bouncy_ball"));

    public ShotGumItem() {
        super(new Item.Properties().stacksTo(1));
    }

    // Helper methods for 1.21 DataComponents API
    private static CompoundTag getTagOrEmpty(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null ? customData.copyTag() : new CompoundTag();
    }

    private static void setTag(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    // Helper to get enchantment level in 1.21
    private static int getEnchantLevel(Level level, ItemStack stack, ResourceKey<Enchantment> enchantment) {
        var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var holder = registry.getHolder(enchantment);
        return holder.map(stack::getEnchantmentLevel).orElse(0);
    }

    // Client extensions are now registered via RegisterClientExtensionsEvent in ClientProxy

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !oldStack.is(ACItemRegistry.SHOT_GUM.get()) || !newStack.is(ACItemRegistry.SHOT_GUM.get());
    }

    public static float getLerpedShootTime(ItemStack stack, float f) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        float prev = (float) compoundtag.getInt("PrevShootTime");
        float current = (float) compoundtag.getInt("ShootTime");
        return prev + f * (current - prev);
    }

    public static float getLerpedCrankAngle(ItemStack stack, float f) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        float prev = compoundtag.getFloat("PrevCrankAngle");
        float current = compoundtag.getFloat("CrankAngle");
        return prev + f * (current - prev);
    }

    public static int getShootTime(ItemStack stack) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        return compoundtag.getInt("ShootTime");
    }

    public static void setShootTime(ItemStack stack, int i) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        compoundtag.putInt("ShootTime", i);
        setTag(stack, compoundtag);
    }

    public static float getCrankAngle(ItemStack stack) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        return compoundtag.getFloat("CrankAngle");
    }

    public static void setCrankAngle(ItemStack stack, float angle) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        compoundtag.putFloat("CrankAngle", angle);
        setTag(stack, compoundtag);
    }

    public static int getGumballsLeft(ItemStack stack) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        return compoundtag.contains("Gumballs") ? compoundtag.getInt("Gumballs") : MAX_AMMO;
    }

    public static void setGumballsLeft(ItemStack stack, int i) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        compoundtag.putInt("Gumballs", i);
        setTag(stack, compoundtag);
    }

    public static boolean isShooting(ItemStack stack) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        return compoundtag.getBoolean("Shooting");
    }

    public static void setShooting(ItemStack stack, boolean shooting) {
        CompoundTag compoundtag = getTagOrEmpty(stack);
        compoundtag.putBoolean("Shooting", shooting);
        setTag(stack, compoundtag);
    }

    public static boolean hasAmmo(ItemStack stack) {
        return getGumballsLeft(stack) > 0;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemstack = player.getItemInHand(interactionHand);
        if (hasAmmo(itemstack)) {
            if(getShootTime(itemstack) == 0 && !isShooting(itemstack)){
                setShooting(itemstack, true);
            }
            return InteractionResultHolder.pass(itemstack);
        } else {
            ItemStack ammo = findAmmo(player);
            boolean flag = player.isCreative();
            if (!ammo.isEmpty()) {
                ammo.shrink(1);
                flag = true;
            }
            if (flag) {
                setGumballsLeft(itemstack, MAX_AMMO);
                player.level().playSound((Player) null, player.getX(), player.getY(), player.getZ(), ACSoundRegistry.SHOTGUM_RELOAD.get(), player.getSoundSource(), 1.0F, 1.0F);
            } else {
                player.level().playSound((Player) null, player.getX(), player.getY(), player.getZ(), ACSoundRegistry.SHOTGUM_EMPTY.get(), player.getSoundSource(), 1.0F, 1.0F);
            }
            return InteractionResultHolder.consume(itemstack);
        }
    }

    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int i, boolean held) {
        super.inventoryTick(stack, level, entity, i, held);
        boolean shooting = isShooting(stack);
        int shootTime = getShootTime(stack);
        CompoundTag tag = getTagOrEmpty(stack);
        boolean needsUpdate = false;
        if (tag.getInt("PrevShootTime") != tag.getInt("ShootTime")) {
            tag.putInt("PrevShootTime", getShootTime(stack));
            needsUpdate = true;
        }
        if (tag.getFloat("PrevCrankAngle") != tag.getFloat("CrankAngle")) {
            tag.putFloat("PrevCrankAngle", getCrankAngle(stack));
            needsUpdate = true;
        }
        if (needsUpdate) {
            setTag(stack, tag);
        }

        if(shootTime == 5 && shooting){
            level.playSound((Player) null, entity.getX(), entity.getY(), entity.getZ(), ACSoundRegistry.SHOTGUM_SHOOT.get(), entity.getSoundSource(), 1.0F, 1.0F);
            setShooting(stack, false);
            boolean leftHand = false;
            boolean ricochetEnchant = getEnchantLevel(level, stack, TARGETED_RICOCHET) > 0;
            boolean splitEnchant = getEnchantLevel(level, stack, TRIPLE_SPLIT) > 0;
            boolean explosiveEnchant = getEnchantLevel(level, stack, EXPLOSIVE_FLAVOR) > 0;
            int maximumBounces = 4 + getEnchantLevel(level, stack, BOUNCY_BALL) * 2;
            if(entity instanceof LivingEntity living){
                boolean mainHand = living.getItemInHand(InteractionHand.MAIN_HAND) == stack;
                boolean offHand = living.getItemInHand(InteractionHand.OFF_HAND) == stack;
                leftHand = mainHand && living.getMainArm() == HumanoidArm.LEFT || offHand && living.getMainArm() == HumanoidArm.RIGHT;
                for(int gumballs = 0; gumballs < (explosiveEnchant ? 1 : 2); gumballs++){
                    GumballEntity gumballEntity = new GumballEntity(level, living);
                    Vec3 relativePos = new Vec3((explosiveEnchant ? 0.0F : (gumballs < 1 ? 0.15F : -0.15F)) + (leftHand ? 0.35F : -0.35F), 0, 0.75F).xRot(-entity.getXRot() * ((float) Math.PI / 180F)).yRot(-entity.getYHeadRot() * ((float) Math.PI / 180F));
                    Vec3 gumballPos = entity.position().add(0, entity.getBbHeight() * 0.8F, 0).add(relativePos);
                    gumballEntity.setPos(gumballPos);
                    gumballEntity.setTargetsOnBounce(ricochetEnchant);
                    gumballEntity.setSplitsOnHit(splitEnchant);
                    gumballEntity.setExplosive(explosiveEnchant);
                    gumballEntity.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, explosiveEnchant ? 0.5F : 1.5F, 5.0F);
                    gumballEntity.setMaximumBounces(maximumBounces);
                    gumballEntity.setDamage(4.0F);
                    if(!level.isClientSide){
                        level.addFreshEntity(gumballEntity);
                    }
                }
            }
            if(!(entity instanceof Player player && player.isCreative())){
                setGumballsLeft(stack, Math.max(getGumballsLeft(stack) - 1, 0));
            }
        }
        if (shooting && shootTime < 5) {
            setShootTime(stack, shootTime + 1);
        }
        if (!shooting && shootTime > 0) {
            setShootTime(stack, shootTime - 1);
        }
        if(shooting){
            setCrankAngle(stack, getCrankAngle(stack) + 45);
        }
    }

    public static boolean shouldBeHeldUpright(ItemStack itemStack) {
        return hasAmmo(itemStack);
    }

    private ItemStack findAmmo(Player entity) {
        if (entity.isCreative()) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < entity.getInventory().getContainerSize(); ++i) {
            ItemStack itemstack1 = entity.getInventory().getItem(i);
            if (AMMO.test(itemstack1)) {
                return itemstack1;
            }
        }
        return ItemStack.EMPTY;
    }


    public boolean isBarVisible(ItemStack stack) {
        return getGumballsLeft(stack) != MAX_AMMO;
    }

    public int getBarWidth(ItemStack stack) {
        return Math.round((float) getGumballsLeft(stack) * 13.0F / (float) MAX_AMMO);
    }

    public int getBarColor(ItemStack stack) {
        return 0XFF9FFF;
    }
}
