package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.util.MagneticEntityAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;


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

    private static void handleInternal(PlayerJumpFromMagnetMessage message, Level level) {
        Entity entity = level.getEntity(message.entityID);
        if (entity instanceof LivingEntity living) {
            // Jump state is handled by MagneticEntityAccessor mixin and processed in MagnetUtil.tickMagnetism
            // The postMagnetJump() method is called when the entity jumps off a magnet
            if (living instanceof MagneticEntityAccessor accessor) {
                if (message.jumping) {
                    accessor.postMagnetJump();
                }
            }
        }
    }

    public static void handleServer(PlayerJumpFromMagnetMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null) {
                handleInternal(message, player.level());
            }
        });
    }

    public static void handleClient(PlayerJumpFromMagnetMessage message, IPayloadContext context) {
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
