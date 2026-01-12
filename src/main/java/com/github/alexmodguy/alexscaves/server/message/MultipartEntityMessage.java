package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;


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

    public static MultipartEntityMessage read(RegistryFriendlyByteBuf buf) {
        return new MultipartEntityMessage(buf.readInt(), buf.readInt(), buf.readInt(), buf.readDouble());
    }

    public static void write(RegistryFriendlyByteBuf buf, MultipartEntityMessage message) {
        buf.writeInt(message.parentId);
        buf.writeInt(message.playerId);
        buf.writeInt(message.type);
        buf.writeDouble(message.damage);
    }

    private static void handleInternal(MultipartEntityMessage message, Level level) {
        Entity parent = level.getEntity(message.parentId);
        Entity attacker = level.getEntity(message.playerId);
        if (parent != null && attacker instanceof Player player) {
            if (message.type == 0) {
                // Interact
                parent.interact(player, InteractionHand.MAIN_HAND);
            } else if (message.type == 1) {
                // Attack/hurt
                player.attack(parent);
            }
        }
    }

    public static void handleServer(MultipartEntityMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                handleInternal(message, player.level());
            }
        });
    }

    public static void handleClient(MultipartEntityMessage message, IPayloadContext context) {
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