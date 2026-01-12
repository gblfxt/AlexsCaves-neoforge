package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.world.entity.player.Player;


public class UpdateBossEruptionStatus implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateBossEruptionStatus> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "update_boss_eruption_status"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateBossEruptionStatus> STREAM_CODEC = StreamCodec.of(UpdateBossEruptionStatus::write, UpdateBossEruptionStatus::read);

    private int entityId;
    private boolean erupting;

    public UpdateBossEruptionStatus(int entityId, boolean erupting) {
        this.entityId = entityId;
        this.erupting = erupting;
    }

    public static UpdateBossEruptionStatus read(RegistryFriendlyByteBuf buf) {
        return new UpdateBossEruptionStatus(buf.readInt(), buf.readBoolean());
    }

    public static void write(RegistryFriendlyByteBuf buf, UpdateBossEruptionStatus message) {
        buf.writeInt(message.entityId);
        buf.writeBoolean(message.erupting);
    }

    public static void handleClient(UpdateBossEruptionStatus message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                AlexsCaves.PROXY.setPrimordialBossActive(player.level(), message.entityId, message.erupting);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
