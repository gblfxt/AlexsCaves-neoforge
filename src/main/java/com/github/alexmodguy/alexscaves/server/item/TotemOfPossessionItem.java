package com.github.alexmodguy.alexscaves.server.item;

import net.minecraft.core.registries.BuiltInRegistries;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.enchantment.ACEnchantmentRegistry;
import com.github.alexmodguy.alexscaves.server.entity.util.TotemExplosion;
import com.github.alexmodguy.alexscaves.server.message.UpdateItemTagMessage;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Vanishable marker interface removed in 1.21 - vanishing curse handled via enchantment tags
public class TotemOfPossessionItem extends Item implements UpdatesStackTags {
    public static final net.minecraft.resources.ResourceLocation ATTACK_DAMAGE_ID = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "totem_attack_damage");
    public static final net.minecraft.resources.ResourceLocation ATTACK_SPEED_ID = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "totem_attack_speed");

    public TotemOfPossessionItem() {
        super(new Item.Properties().durability(1000).rarity(Rarity.UNCOMMON)
            .attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(ATTACK_DAMAGE_ID, 2.0D, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(ATTACK_SPEED_ID, -2.4D, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build()));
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

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack itemstack = player.getItemInHand(interactionHand);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            updateEntityIdFromServer(serverLevel, player, itemstack);
        }
        Entity controlledEntity = getControlledEntity(level, itemstack);
        if (isBound(itemstack) && (controlledEntity == null || !controlledEntity.isAlive()) && !level.isClientSide) {
            setPossessed(controlledEntity, false);
            resetBound(itemstack);
        }
        if (isBound(itemstack) && controlledEntity != null && (isEntityLookingAt(player, controlledEntity, 5F) || getEnchantmentLevel(itemstack, ACEnchantmentRegistry.SIGHTLESS) > 0)) {
            player.playSound(ACSoundRegistry.TOTEM_OF_POSSESSION_USE.get());
            player.startUsingItem(interactionHand);
            return InteractionResultHolder.consume(itemstack);
        } else {
            return InteractionResultHolder.pass(itemstack);
        }
    }

    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int i1) {
        Entity controlledEntity = getControlledEntity(level, stack);
        if (controlledEntity != null) {
            controlledEntity.setGlowingTag(false);
        }

        if (level.isClientSide) {
            AlexsCaves.sendMSGToServer(new UpdateItemTagMessage(user.getId(), stack));
        }
        if (stack.getDamageValue() >= stack.getMaxDamage()) {
            stack.shrink(1);
        }
    }

    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int timeUsing) {
        Entity controlledEntity = getControlledEntity(level, stack);

        if (isBound(stack) && (controlledEntity == null || !controlledEntity.isAlive()) || stack.getDamageValue() >= stack.getMaxDamage()) {
            if (controlledEntity != null && getEnchantmentLevel(stack, ACEnchantmentRegistry.DETONATING_DEATH) > 0) {
                TotemExplosion explosion = new TotemExplosion(level, user, controlledEntity.getX(), controlledEntity.getY(), controlledEntity.getZ(), 2F + (float) Math.floor(controlledEntity.getBbWidth()), Explosion.BlockInteraction.KEEP);
                explosion.explode();
                explosion.finalizeExplosion(true);
            }
            setPossessed(controlledEntity, false);
            resetBound(stack);
            user.stopUsingItem();
            if (level.isClientSide) {
                AlexsCaves.sendMSGToServer(new UpdateItemTagMessage(user.getId(), stack));
            }
            return;
        }
        if (!isBound(stack) || controlledEntity == null || !isEntityLookingAt(user, controlledEntity, 5F) && getEnchantmentLevel(stack, ACEnchantmentRegistry.SIGHTLESS) == 0 || controlledEntity instanceof Player && !AlexsCaves.COMMON_CONFIG.totemOfPossessionPlayers.get()) {

            user.stopUsingItem();
            if (level.isClientSide) {
                AlexsCaves.sendMSGToServer(new UpdateItemTagMessage(user.getId(), stack));
            }
            return;
        }

        if (timeUsing % 2 == 0 && level.isClientSide && !(user instanceof Player player && player.isCreative())) {
            stack.setDamageValue(stack.getDamageValue() + 1);
        }

        int i = getUseDuration(stack, user) - timeUsing;
        int realStart = 15;
        float time = i < realStart ? i / (float) realStart : 1F;
        float maxDist = 32.0F * time;
        float speed = 1.25F + 0.35F * getEnchantmentLevel(stack, ACEnchantmentRegistry.RAPID_POSSESSION);
        HitResult hitResult = ProjectileUtil.getHitResultOnViewVector(user, entity -> entity.canBeHitByProjectile() && !entity.equals(controlledEntity), maxDist);
        Vec3 vec3 = hitResult.getLocation();
        if (controlledEntity instanceof Mob mob) {
            PathNavigation pathNavigation = mob.getNavigation();
            pathNavigation.moveTo(vec3.x, vec3.y, vec3.z, time * speed);
            if (getEnchantmentLevel(stack, ACEnchantmentRegistry.SIGHTLESS) > 0) {
                controlledEntity.setGlowingTag(true);
            }
        } else {
            boolean flying = controlledEntity instanceof FlyingAnimal || controlledEntity instanceof FlyingMob;
            Vec3 vec31 = vec3.subtract(controlledEntity.position());
            boolean jumpFlag = false;
            if (!flying && controlledEntity.horizontalCollision && controlledEntity.onGround() && vec31.y > 0) {
                jumpFlag = true;
            } else if (!flying && vec31.y > 0) {
                vec31 = new Vec3(vec31.x, 0, vec31.z);
            }
            float yaw = -((float) Mth.atan2(vec31.x, vec31.z)) * (180F / (float) Math.PI);
            if (vec31.length() > 1F) {
                vec31 = vec31.normalize();
                if (!level.isClientSide) {
                    controlledEntity.setYRot(yaw);
                    controlledEntity.setYBodyRot(controlledEntity.getYRot());
                }
            }
            Vec3 jumpAdd = vec31.scale(0.15F * speed);
            if (jumpFlag) {
                jumpAdd = jumpAdd.add(0, 0.6, 0);
            }
            controlledEntity.setDeltaMovement(controlledEntity.getDeltaMovement().scale(0.8F).add(jumpAdd));
        }
        if (level.isClientSide) {
            for (int particles = 0; particles < 1 + controlledEntity.getBbWidth() * 2; particles++) {
                level.addParticle(DustParticleOptions.REDSTONE, (double) controlledEntity.getRandomX(0.75F), (double) controlledEntity.getRandomY(), (double) controlledEntity.getRandomZ(0.75F), 0.0D, 0.0D, 0.0D);
            }
        } else {
            AABB hitBox = controlledEntity.getBoundingBox().inflate(3F);
            if (controlledEntity instanceof Player || controlledEntity instanceof Mob) {
                for (Entity entity : level.getEntities(controlledEntity, hitBox, Entity::canBeHitByProjectile)) {
                    if (!controlledEntity.is(entity) && !controlledEntity.isAlliedTo(entity) && !entity.is(user) && !entity.isAlliedTo(controlledEntity) && !entity.isPassengerOfSameVehicle(controlledEntity)) {
                        if (entity instanceof LivingEntity target) {
                            if (controlledEntity instanceof Mob mob) {
                                mob.setTarget(target);
                                mob.setLastHurtByMob(target);
                                if (i % 4 == 0 && target.getHealth() > mob.getHealth() && !target.getType().is(ACTagRegistry.RESISTS_TOTEM_OF_POSSESSION) && getEnchantmentLevel(stack, ACEnchantmentRegistry.ASTRAL_TRANSFERRING) > 0) {
                                    setPossessed(target, true);
                                    CompoundTag tag = getTagOrEmpty(stack);
                                    tag.putUUID("BoundEntityUUID", target.getUUID());
                                    // In 1.21, serializeNBT requires a provider - use saveWithoutId for entity data
                                    CompoundTag entityTag = new CompoundTag();
                                    target.saveAsPassenger(entityTag);
                                    entityTag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString());
                                    tag.put("BoundEntityTag", entityTag);
                                    setTag(stack, tag);
                                    user.playSound(ACSoundRegistry.TOTEM_OF_POSSESSION_USE.get());
                                    if (level instanceof ServerLevel serverLevel && user instanceof Player player) {
                                        updateEntityIdFromServer(serverLevel, player, stack);
                                    }
                                }
                            } else if (controlledEntity instanceof Player player) {
                                player.attack(target);
                                player.resetAttackStrengthTicker();
                            }
                        }
                    }
                }
            }
        }
    }

    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }


    // Attributes now set via Item.Properties in constructor

    private static void resetBound(ItemStack itemStack) {
        CompoundTag tag = getTagOrEmpty(itemStack);
        tag.remove("BoundEntityTag");
        tag.remove("BoundEntityUUID");
        tag.remove("ControllingEntityID");
        setTag(itemStack, tag);
    }


    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (hasTag(stack)) {
            CompoundTag tag = getTagOrEmpty(stack);
            Tag entity = tag.get("BoundEntityTag");
            if (entity instanceof CompoundTag) {
                Optional<EntityType<?>> optional = EntityType.by((CompoundTag) entity);
                if (optional.isPresent()) {
                    Component untranslated = optional.get().getDescription().copy().withStyle(ChatFormatting.GRAY);
                    tooltip.add(untranslated);
                }
            }
        }
        super.appendHoverText(stack, context, tooltip, flagIn);
    }

    public static UUID getBoundEntityUUID(ItemStack stack) {
        if (hasTag(stack)) {
            CompoundTag tag = getTagOrEmpty(stack);
            return tag.contains("BoundEntityUUID") ? tag.getUUID("BoundEntityUUID") : null;
        }
        return null;
    }

    private static void updateEntityIdFromServer(ServerLevel level, Player player, ItemStack itemStack) {
        UUID uuid = getBoundEntityUUID(itemStack);
        CompoundTag tag = getTagOrEmpty(itemStack);
        int prev = !tag.contains("ControllingEntityID") ? -1 : tag.getInt("ControllingEntityID");
        int set = -1;
        if (uuid != null) {
            Entity entity = level.getEntity(uuid);
            set = entity == null ? -1 : entity.getId();
        }
        tag.putInt("ControllingEntityID", set);
        setTag(itemStack, tag);
        if (prev != set) {
            AlexsCaves.sendMSGToAll(new UpdateItemTagMessage(player.getId(), itemStack));
        }
    }

    private Entity getControlledEntity(Level level, ItemStack itemStack) {
        if (level.isClientSide) {
            CompoundTag tag = getTagOrEmpty(itemStack);
            int id = tag.contains("ControllingEntityID") ? tag.getInt("ControllingEntityID") : -1;
            return id == -1 ? null : level.getEntity(id);
        } else if (level instanceof ServerLevel serverLevel) {
            UUID uuid = getBoundEntityUUID(itemStack);
            return uuid == null ? null : serverLevel.getEntity(uuid);
        } else {
            return null;
        }
    }

    private static boolean isEntityLookingAt(LivingEntity looker, Entity seen, double degree) {
        degree *= 1 + (looker.distanceTo(seen) * 0.1);
        Vec3 vec3 = looker.getViewVector(1.0F).normalize();
        Vec3 vec31 = new Vec3(seen.getX() - looker.getX(), seen.getBoundingBox().minY + (double) seen.getEyeHeight() - (looker.getY() + (double) looker.getEyeHeight()), seen.getZ() - looker.getZ());
        double d0 = vec31.length();
        vec31 = vec31.normalize();
        double d1 = vec3.dot(vec31);
        return d1 > 1.0D - degree / d0 && looker.hasLineOfSight(seen);
    }

    public static boolean isBound(ItemStack stack) {
        return getBoundEntityUUID(stack) != null;
    }

    public boolean hurtEnemy(ItemStack stack, LivingEntity hurtMob, LivingEntity livingEntity1) {
        if (hurtMob.getType().is(ACTagRegistry.RESISTS_TOTEM_OF_POSSESSION) || hurtMob instanceof Player && !AlexsCaves.COMMON_CONFIG.totemOfPossessionPlayers.get()) {
            if (livingEntity1 instanceof Player player) {
                player.displayClientMessage(Component.translatable("item.alexscaves.totem_of_possession.invalid"), true);
            }
        } else {
            setPossessed(hurtMob, true);
            CompoundTag tag = getTagOrEmpty(stack);
            tag.putUUID("BoundEntityUUID", hurtMob.getUUID());
            // In 1.21, serializeNBT requires a provider - use saveAsPassenger for entity data
            CompoundTag entityTag = new CompoundTag();
            hurtMob.saveAsPassenger(entityTag);
            entityTag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(hurtMob.getType()).toString());
            tag.put("BoundEntityTag", entityTag);
            setTag(stack, tag);
            livingEntity1.playSound(ACSoundRegistry.TOTEM_OF_POSSESSION_USE.get());
        }

        return true;
    }

    private static void setPossessed(@Nullable Entity e, boolean v) {
        if (e == null) return;
        if (v) {
            e.getPersistentData().putBoolean("TotemPossessed", true);
        } else {
            e.getPersistentData().remove("TotemPossessed");
        }
    }

}


