package com.github.alexmodguy.alexscaves.server.potion;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.message.UpdateEffectVisualityEntityMessage;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class MagnetizedEffect extends MobEffect {

    protected MagnetizedEffect() {
        super(MobEffectCategory.NEUTRAL, 0X53556C);
    }

    // In 1.21, applyEffectTick returns boolean
    @Override
    public boolean applyEffectTick(LivingEntity entity, int tick) {
        if (!entity.level().isClientSide && entity.tickCount % 20 == 0) {
            // In 1.21, getEffect() takes Holder<MobEffect>
            MobEffectInstance instance = entity.getEffect((Holder<MobEffect>)(Holder<?>) ACEffectRegistry.MAGNETIZING);
            if (instance != null) {
                AlexsCaves.sendMSGToAll(new UpdateEffectVisualityEntityMessage(entity.getId(), entity.getId(), 2, instance.getDuration()));
            }
        }
        return true;
    }

    // In 1.21, isDurationEffectTick renamed to shouldApplyEffectTickThisTick
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration > 0;
    }

    // In 1.21, use onEffectAdded instead of addAttributeModifiers with LivingEntity
    @Override
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide) {
            MobEffectInstance instance = entity.getEffect((Holder<MobEffect>)(Holder<?>) ACEffectRegistry.MAGNETIZING);
            if (instance != null) {
                AlexsCaves.sendMSGToAll(new UpdateEffectVisualityEntityMessage(entity.getId(), entity.getId(), 2, instance.getDuration()));
            }
        }
        super.onEffectAdded(entity, amplifier);
    }
}
