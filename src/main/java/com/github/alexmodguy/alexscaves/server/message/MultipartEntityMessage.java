package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;


public class MultipartEntityMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MultipartEntityMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "multipart_entity_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MultipartEntityMessage> STREAM_CODEC = StreamCodec.of(MultipartEntityMessage::write, MultipartEntityMessage::read);


    public int parentId;
    public int playerId;
    public int type;
    public double damage;

    public MultipartEntityMessage(int parentId, int playerId, int type, double damage) {
        this.parentId = parentId;
        this.playerId = playerId;
        this.type = type;
        this.damage = damage;
    }


    public MultipartEntityMessage() {
    }

    public static MultipartEntityMessage read(RegistryFriendlyByteBuf buf) {
        return new MultipartEntityMessage(buf.readInt(), buf.readInt(), buf.readInt(), buf.readDouble());
    }

    public static void write(RegistryFriendlyByteBuf buf, MultipartEntityMessage message) {
        buf.writeInt(message.parentId);
        buf.writeInt(message.playerId);
        buf.writeInt(message.type);
        buf.writeDouble(message.damage);
    }

    public static void handle(MultipartEntityMessage message, IPayloadContext context) {
        // TODO: Implement handler for NeoForge 1.21
        context.enqueueWork(() -> {
            // Handler logic goes here
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}