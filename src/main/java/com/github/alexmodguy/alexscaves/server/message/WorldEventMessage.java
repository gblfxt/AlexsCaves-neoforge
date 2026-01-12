package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;


public class WorldEventMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<WorldEventMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "world_event_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WorldEventMessage> STREAM_CODEC = StreamCodec.of(WorldEventMessage::write, WorldEventMessage::read);

    public int messageId;
    public int blockX;
    public int blockY;
    public int blockZ;

    public WorldEventMessage(int messageId, int blockX, int blockY, int blockZ) {
        this.messageId = messageId;
        this.blockX = blockX;
        this.blockY = blockY;
        this.blockZ = blockZ;
    }

    public static WorldEventMessage read(RegistryFriendlyByteBuf buf) {
        return new WorldEventMessage(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void write(RegistryFriendlyByteBuf buf, WorldEventMessage message) {
        buf.writeInt(message.messageId);
        buf.writeInt(message.blockX);
        buf.writeInt(message.blockY);
        buf.writeInt(message.blockZ);
    }

    public static void handleClient(WorldEventMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                BlockPos pos = new BlockPos(message.blockX, message.blockY, message.blockZ);
                AlexsCaves.PROXY.playWorldEvent(message.messageId, player.level(), pos);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}