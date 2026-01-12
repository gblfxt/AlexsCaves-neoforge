package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.util.PossessesCamera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;


public class PossessionKeyMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PossessionKeyMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "possession_key_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PossessionKeyMessage> STREAM_CODEC = StreamCodec.of(PossessionKeyMessage::write, PossessionKeyMessage::read);

    public int watcher;
    public int playerId;
    public int type;

    public PossessionKeyMessage(int watcher, int playerId, int type) {
        this.watcher = watcher;
        this.playerId = playerId;
        this.type = type;
    }

    public static PossessionKeyMessage read(RegistryFriendlyByteBuf buf) {
        return new PossessionKeyMessage(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void write(RegistryFriendlyByteBuf buf, PossessionKeyMessage message) {
        buf.writeInt(message.watcher);
        buf.writeInt(message.playerId);
        buf.writeInt(message.type);
    }

    public static void handleServer(PossessionKeyMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                Level level = player.level();
                Entity watcher = level.getEntity(message.watcher);
                Entity keyPresser = level.getEntity(message.playerId);
                if (watcher instanceof PossessesCamera possessesCamera && keyPresser != null) {
                    possessesCamera.onPossessionKeyPacket(keyPresser, message.type);
                }
            }
        });
    }

    public static void handleClient(PossessionKeyMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                Level level = player.level();
                Entity watcher = level.getEntity(message.watcher);
                Entity keyPresser = level.getEntity(message.playerId);
                if (watcher instanceof PossessesCamera possessesCamera && keyPresser != null) {
                    possessesCamera.onPossessionKeyPacket(keyPresser, message.type);
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}