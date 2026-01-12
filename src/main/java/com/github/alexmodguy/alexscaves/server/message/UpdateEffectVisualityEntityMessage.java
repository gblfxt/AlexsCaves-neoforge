package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;


public class UpdateEffectVisualityEntityMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateEffectVisualityEntityMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "update_effect_visuality_entity_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateEffectVisualityEntityMessage> STREAM_CODEC = StreamCodec.of(UpdateEffectVisualityEntityMessage::write, UpdateEffectVisualityEntityMessage::read);

    private int entityID;
    private int fromEntityID;
    private int potionType;
    private int duration;
    private boolean remove;

    public UpdateEffectVisualityEntityMessage(int entityID, int fromEntityID, int potionType, int duration) {
        this(entityID, fromEntityID, potionType, duration, false);
    }

    public UpdateEffectVisualityEntityMessage(int entityID, int fromEntityID, int potionType, int duration, boolean remove) {
        this.entityID = entityID;
        this.fromEntityID = fromEntityID;
        this.potionType = potionType;
        this.duration = duration;
        this.remove = remove;
    }

    public static UpdateEffectVisualityEntityMessage read(RegistryFriendlyByteBuf buf) {
        return new UpdateEffectVisualityEntityMessage(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readBoolean());
    }

    public static void write(RegistryFriendlyByteBuf buf, UpdateEffectVisualityEntityMessage message) {
        buf.writeInt(message.entityID);
        buf.writeInt(message.fromEntityID);
        buf.writeInt(message.potionType);
        buf.writeInt(message.duration);
        buf.writeBoolean(message.remove);
    }

    public static void handleClient(UpdateEffectVisualityEntityMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                Entity entity = player.level().getEntity(message.entityID);
                if (entity instanceof LivingEntity living) {
                    Holder<MobEffect> effect = null;
                    if (message.potionType == 0) {
                        effect = ACEffectRegistry.IRRADIATED;
                    } else if (message.potionType == 1) {
                        effect = ACEffectRegistry.BUBBLED;
                    } else if (message.potionType == 2) {
                        effect = ACEffectRegistry.DARKNESS_INCARNATE;
                    }
                    if (effect != null) {
                        if (message.remove) {
                            living.removeEffect(effect);
                        } else {
                            living.addEffect(new MobEffectInstance(effect, message.duration, 0, false, true));
                        }
                    }
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
