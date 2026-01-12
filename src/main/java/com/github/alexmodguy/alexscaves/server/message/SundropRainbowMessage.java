package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;


public class SundropRainbowMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SundropRainbowMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "sundrop_rainbow_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SundropRainbowMessage> STREAM_CODEC = StreamCodec.of(SundropRainbowMessage::write, SundropRainbowMessage::read);

    public int fromX;
    public int fromY;
    public int fromZ;
    public int toX;
    public int toY;
    public int toZ;

    public SundropRainbowMessage(int fromX, int fromY, int fromZ, int toX, int toY, int toZ) {
        this.fromX = fromX;
        this.fromY = fromY;
        this.fromZ = fromZ;
        this.toX = toX;
        this.toY = toY;
        this.toZ = toZ;
    }

    public static SundropRainbowMessage read(RegistryFriendlyByteBuf buf) {
        return new SundropRainbowMessage(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void write(RegistryFriendlyByteBuf buf, SundropRainbowMessage message) {
        buf.writeInt(message.fromX);
        buf.writeInt(message.fromY);
        buf.writeInt(message.fromZ);
        buf.writeInt(message.toX);
        buf.writeInt(message.toY);
        buf.writeInt(message.toZ);
    }

    public static void handleClient(SundropRainbowMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = AlexsCaves.PROXY.getClientSidePlayer();
            if (player != null) {
                Vec3 from = new Vec3(message.fromX + 0.5, message.fromY + 0.5, message.fromZ + 0.5);
                Vec3 to = new Vec3(message.toX + 0.5, message.toY + 0.5, message.toZ + 0.5);
                player.level().addAlwaysVisibleParticle(ACParticleRegistry.RAINBOW.get(), true, from.x, from.y, from.z, to.x, to.y, to.z);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}