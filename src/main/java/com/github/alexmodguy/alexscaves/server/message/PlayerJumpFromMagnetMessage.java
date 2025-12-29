package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.github.alexmodguy.alexscaves.AlexsCaves;

import com.github.alexmodguy.alexscaves.server.entity.util.MagnetUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;


public class PlayerJumpFromMagnetMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayerJumpFromMagnetMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "player_jump_from_magnet_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerJumpFromMagnetMessage> STREAM_CODEC = StreamCodec.of(PlayerJumpFromMagnetMessage::write, PlayerJumpFromMagnetMessage::read);


    private int entityID;
    private boolean jumping;

    public PlayerJumpFromMagnetMessage(int entityID, boolean jumping) {
        this.entityID = entityID;
        this.jumping = jumping;
    }


    public static PlayerJumpFromMagnetMessage read(RegistryFriendlyByteBuf buf) {
        return new PlayerJumpFromMagnetMessage(buf.readInt(), buf.readBoolean());
    }

    public static void write(RegistryFriendlyByteBuf buf, PlayerJumpFromMagnetMessage message) {
        buf.writeInt(message.entityID);
        buf.writeBoolean(message.jumping);
    }

    public static void handle(PlayerJumpFromMagnetMessage message, IPayloadContext context) {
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
