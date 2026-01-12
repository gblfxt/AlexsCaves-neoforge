package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.item.KeybindUsingArmor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


public class ArmorKeyMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ArmorKeyMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "armor_key_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorKeyMessage> STREAM_CODEC = StreamCodec.of(ArmorKeyMessage::write, ArmorKeyMessage::read);

    public int equipmentSlot;
    public int playerId;
    public int type;

    public ArmorKeyMessage(int equipmentSlot, int playerId, int type) {
        this.equipmentSlot = equipmentSlot;
        this.playerId = playerId;
        this.type = type;
    }

    public static ArmorKeyMessage read(RegistryFriendlyByteBuf buf) {
        return new ArmorKeyMessage(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void write(RegistryFriendlyByteBuf buf, ArmorKeyMessage message) {
        buf.writeInt(message.equipmentSlot);
        buf.writeInt(message.playerId);
        buf.writeInt(message.type);
    }

    private static void handleInternal(ArmorKeyMessage message, Level level) {
        Entity entity = level.getEntity(message.playerId);
        if (entity instanceof LivingEntity keyPresser) {
            int clampedSlot = Mth.clamp(message.equipmentSlot, 0, EquipmentSlot.values().length - 1);
            EquipmentSlot slot = EquipmentSlot.values()[clampedSlot];
            ItemStack armorStack = keyPresser.getItemBySlot(slot);
            if (armorStack.getItem() instanceof KeybindUsingArmor keybindUsingArmor) {
                keybindUsingArmor.onKeyPacket(keyPresser, armorStack, message.type);
            }
        }
    }

    public static void handleServer(ArmorKeyMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                handleInternal(message, player.level());
            }
        });
    }

    public static void handleClient(ArmorKeyMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                handleInternal(message, player.level());
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}