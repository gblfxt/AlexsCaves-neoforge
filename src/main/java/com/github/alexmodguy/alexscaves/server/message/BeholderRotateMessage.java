package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.item.BeholderEyeEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;


public class BeholderRotateMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BeholderRotateMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "beholder_rotate_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BeholderRotateMessage> STREAM_CODEC = StreamCodec.of(BeholderRotateMessage::write, BeholderRotateMessage::read);

    public int beholderId;
    public float rotX;
    public float rotY;

    public BeholderRotateMessage(int beholderId, float rotX, float rotY) {
        this.beholderId = beholderId;
        this.rotX = rotX;
        this.rotY = rotY;
    }

    public static BeholderRotateMessage read(RegistryFriendlyByteBuf buf) {
        return new BeholderRotateMessage(buf.readInt(), buf.readFloat(), buf.readFloat());
    }

    public static void write(RegistryFriendlyByteBuf buf, BeholderRotateMessage message) {
        buf.writeInt(message.beholderId);
        buf.writeFloat(message.rotX);
        buf.writeFloat(message.rotY);
    }

    public static void handleServer(BeholderRotateMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                Entity entity = player.level().getEntity(message.beholderId);
                if (entity instanceof BeholderEyeEntity beholder) {
                    beholder.setEyeXRot(message.rotX);
                    beholder.setEyeYRot(message.rotY);
                }
            }
        });
    }

    public static void handleClient(BeholderRotateMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                Entity entity = player.level().getEntity(message.beholderId);
                if (entity instanceof BeholderEyeEntity beholder) {
                    beholder.setEyeXRot(message.rotX);
                    beholder.setEyeYRot(message.rotY);
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}