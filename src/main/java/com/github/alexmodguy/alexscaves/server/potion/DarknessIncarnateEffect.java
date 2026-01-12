package com.github.alexmodguy.alexscaves.server.potion;

import com.github.alexmodguy.alexscaves.server.entity.util.DarknessIncarnateUserAccessor;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;

import java.util.List;

public class DarknessIncarnateEffect extends MobEffect {

    private int lastDuration = -1;
    private int firstDuration = -1;
    // Store entity reference for removeAttributeModifiers
    private LivingEntity lastEntity = null;

    protected DarknessIncarnateEffect() {
        super(MobEffectCategory.BENEFICIAL, 0X510E0E);
    }


    // In 1.21, applyEffectTick returns boolean
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        toggleFlight(entity, true);
        if (entity.onGround()) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0, 0.1, 0));
        }
        if ((entity.tickCount + entity.getId() * 5) % 50 == 0 && entity.getRandom().nextInt(2) == 0) {
            entity.playSound(ACSoundRegistry.DARKNESS_INCARNATE_IDLE.get());
        }
        return true;
    }

    public List<ItemStack> getCurativeItems() {
        return List.of();
    }

    // In 1.21, removeAttributeModifiers only takes AttributeMap
    @Override
    public void removeAttributeModifiers(AttributeMap attributeMap) {
        lastDuration = -1;
        firstDuration = -1;
        super.removeAttributeModifiers(attributeMap);
        // Toggle flight off using stored entity reference
        if (lastEntity != null) {
            toggleFlight(lastEntity, false);
            lastEntity = null;
        }
    }

    public int getActiveTime() {
        return firstDuration - lastDuration;
    }


    // In 1.21, use onEffectAdded instead of addAttributeModifiers with LivingEntity
    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        lastDuration = -1;
        firstDuration = -1;
        lastEntity = entity;
        super.onEffectAdded(entity, amplifier);
    }

    // In 1.21, isDurationEffectTick renamed to shouldApplyEffectTickThisTick
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        lastDuration = duration;
        if (duration <= 0) {
            lastDuration = -1;
            firstDuration = -1;
        }
        if (firstDuration == -1) {
            firstDuration = duration;
        }
        return duration > 0;
    }


    public void toggleFlight(LivingEntity living, boolean flight) {
        if (!living.level().isClientSide && living instanceof ServerPlayer player) {
            boolean prevFlying = player.getAbilities().flying;
            boolean trueFlight = isCreativePlayer(living) || flight;
            player.getAbilities().mayfly = trueFlight;
            player.getAbilities().flying = trueFlight;
            float defaultFlightSpeed = 0.05F;
            if (flight) {
                player.getAbilities().setFlyingSpeed(defaultFlightSpeed * 4.0F);
            } else {
                player.getAbilities().setFlyingSpeed(defaultFlightSpeed);
                if (!player.isSpectator()) {
                    player.getAbilities().flying = false;
                    if(!player.isCreative()){
                        player.getAbilities().mayfly = false;
                    }
                    if(player instanceof DarknessIncarnateUserAccessor darknessIncarnateUserAccessor){
                        darknessIncarnateUserAccessor.setSlowFallingFlag(true);
                    }
                }
            }
            if (prevFlying != flight) {
                player.onUpdateAbilities();
            }
        }
        living.fallDistance = 0.0F;
    }

    public static float getIntensity(LivingEntity player, float partialTicks, float scaleBy) {
        // In 1.21, getEffect takes Holder<MobEffect>
        MobEffectInstance instance = player.getEffect((Holder<MobEffect>)(Holder<?>) ACEffectRegistry.DARKNESS_INCARNATE);
        if (instance == null) {
            return 0.0F;
        } else if (instance.isInfiniteDuration()) {
            return scaleBy;
        } else {
            // In 1.21, instance.getEffect() returns Holder<MobEffect>, need to get value
            MobEffect effect = instance.getEffect().value();
            if (effect instanceof DarknessIncarnateEffect darknessEffect) {
                float j = darknessEffect.getActiveTime() + partialTicks;
                int duration = instance.getDuration();
                return Math.min(scaleBy, (Math.min(j, duration + partialTicks))) / scaleBy;
            }
            return 0.0F;
        }
    }

    public static boolean isInLight(LivingEntity living, int threshold) {
        BlockPos samplePos = living.getRootVehicle().blockPosition();
        int lightLevel = living.level().getBrightness(LightLayer.BLOCK, samplePos);
        float timeOfDay = living.level().getTimeOfDay(1.0F); //night starts at 0.259 and ends at 0.74
        if (living.level().canSeeSky(samplePos) && (timeOfDay < 0.259 || timeOfDay > 0.74)) {
            lightLevel = 15;
        }
        return lightLevel >= threshold;
    }

    private boolean isCreativePlayer(LivingEntity living) {
        return living instanceof Player player && (player.isCreative() || player.isSpectator());
    }
}
