package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.util.KeybindUsingMount;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;


public class MountedEntityKeyMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MountedEntityKeyMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "mounted_entity_key_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MountedEntityKeyMessage> STREAM_CODEC = StreamCodec.of(MountedEntityKeyMessage::write, MountedEntityKeyMessage::read);

    public int mountId;
    public int playerId;
    public int type;

    public MountedEntityKeyMessage(int mountId, int playerId, int type) {
        this.mountId = mountId;
        this.playerId = playerId;
        this.type = type;
    }

    public static MountedEntityKeyMessage read(RegistryFriendlyByteBuf buf) {
        return new MountedEntityKeyMessage(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void write(RegistryFriendlyByteBuf buf, MountedEntityKeyMessage message) {
        buf.writeInt(message.mountId);
        buf.writeInt(message.playerId);
        buf.writeInt(message.type);
    }

    private static void handleInternal(MountedEntityKeyMessage message, Level level) {
        Entity mount = level.getEntity(message.mountId);
        Entity keyPresser = level.getEntity(message.playerId);
        if (mount instanceof KeybindUsingMount keybindUsingMount && keyPresser != null) {
            keybindUsingMount.onKeyPacket(keyPresser, message.type);
        }
    }

    public static void handleServer(MountedEntityKeyMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                handleInternal(message, player.level());
            }
        });
    }

    public static void handleClient(MountedEntityKeyMessage message, IPayloadContext context) {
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