package com.github.alexmodguy.alexscaves.server.potion;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;

public class DeepsightEffect extends MobEffect {

    private int lastDuration = -1;
    private int firstDuration = -1;

    protected DeepsightEffect() {
        super(MobEffectCategory.BENEFICIAL, 0X002972);
    }

    public int getActiveTime() {
        return firstDuration - lastDuration;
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

    // In 1.21, removeAttributeModifiers only takes AttributeMap
    @Override
    public void removeAttributeModifiers(AttributeMap map) {
        lastDuration = -1;
        firstDuration = -1;
        super.removeAttributeModifiers(map);
    }

    // In 1.21, use onEffectAdded instead of addAttributeModifiers with LivingEntity
    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        lastDuration = -1;
        firstDuration = -1;
        super.onEffectAdded(entity, amplifier);
    }


    public static float getIntensity(Player player, float partialTicks) {
        // In 1.21, getEffect takes Holder<MobEffect>
        MobEffectInstance instance = player.getEffect((Holder<MobEffect>)(Holder<?>) ACEffectRegistry.DEEPSIGHT);
        if (instance == null) {
            return 0.0F;
        } else if(instance.isInfiniteDuration()) {
            return 1.0F;
        } else {
            // In 1.21, instance.getEffect() returns Holder<MobEffect>, need to get value
            MobEffect effect = instance.getEffect().value();
            if (effect instanceof DeepsightEffect deepsightEffect) {
                float j = deepsightEffect.getActiveTime() + partialTicks;
                int duration = instance.getDuration();
                return Math.min(20, (Math.min(j, duration + partialTicks))) * 0.05F;
            }
            return 0.0F;
        }
    }
}
