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


public class BeholderSyncMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<BeholderSyncMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "beholder_sync_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BeholderSyncMessage> STREAM_CODEC = StreamCodec.of(BeholderSyncMessage::write, BeholderSyncMessage::read);

    public int beholderId;
    public boolean active;

    public BeholderSyncMessage(int beholderId, boolean active) {
        this.beholderId = beholderId;
        this.active = active;
    }

    public static BeholderSyncMessage read(RegistryFriendlyByteBuf buf) {
        return new BeholderSyncMessage(buf.readInt(), buf.readBoolean());
    }

    public static void write(RegistryFriendlyByteBuf buf, BeholderSyncMessage message) {
        buf.writeInt(message.beholderId);
        buf.writeBoolean(message.active);
    }

    public static void handleServer(BeholderSyncMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                Entity entity = player.level().getEntity(message.beholderId);
                if (entity instanceof BeholderEyeEntity beholder) {
                    beholder.hasTakenFullControlOfCamera = message.active;
                }
            }
        });
    }

    public static void handleClient(BeholderSyncMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                Entity entity = player.level().getEntity(message.beholderId);
                if (entity instanceof BeholderEyeEntity beholder) {
                    beholder.hasTakenFullControlOfCamera = message.active;
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}