package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class UpdateBossBarMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateBossBarMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "update_boss_bar_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateBossBarMessage> STREAM_CODEC = StreamCodec.of(UpdateBossBarMessage::write, UpdateBossBarMessage::read);

    private UUID bossBar;
    private int renderType;

    public UpdateBossBarMessage(UUID bossBar, int renderType) {
        this.bossBar = bossBar;
        this.renderType = renderType;
    }

    public static UpdateBossBarMessage read(RegistryFriendlyByteBuf buf) {
        return new UpdateBossBarMessage(buf.readUUID(), buf.readInt());
    }

    public static void write(RegistryFriendlyByteBuf buf, UpdateBossBarMessage message) {
        buf.writeUUID(message.bossBar);
        buf.writeInt(message.renderType);
    }

    public static void handleClient(UpdateBossBarMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (message.renderType < 0) {
                AlexsCaves.PROXY.removeBossBarRender(message.bossBar);
            } else {
                AlexsCaves.PROXY.setBossBarRender(message.bossBar, message.renderType);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
