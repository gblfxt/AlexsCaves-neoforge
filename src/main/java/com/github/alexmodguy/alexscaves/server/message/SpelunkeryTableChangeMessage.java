package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.inventory.SpelunkeryTableMenu;
import net.minecraft.world.entity.player.Player;


public class SpelunkeryTableChangeMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SpelunkeryTableChangeMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "spelunkery_table_change_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpelunkeryTableChangeMessage> STREAM_CODEC = StreamCodec.of(SpelunkeryTableChangeMessage::write, SpelunkeryTableChangeMessage::read);

    public boolean pass;

    public SpelunkeryTableChangeMessage(boolean pass) {
        this.pass = pass;
    }

    public static SpelunkeryTableChangeMessage read(RegistryFriendlyByteBuf buf) {
        return new SpelunkeryTableChangeMessage(buf.readBoolean());
    }

    public static void write(RegistryFriendlyByteBuf buf, SpelunkeryTableChangeMessage message) {
        buf.writeBoolean(message.pass);
    }

    public static void handleServer(SpelunkeryTableChangeMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player != null && player.containerMenu instanceof SpelunkeryTableMenu spelunkeryTableMenu) {
                // The pass/previous chapter logic is handled client-side in SpelunkeryTableScreen
                // This message is sent to notify the server of the state change
                // The tutorial completion state is tracked per-player
                if (message.pass) {
                    // Chapter passed/completed - could trigger advancements or achievements
                    AlexsCaves.LOGGER.debug("Player {} completed spelunkery chapter", player.getName().getString());
                } else {
                    // Chapter failed/reset
                    AlexsCaves.LOGGER.debug("Player {} reset spelunkery progress", player.getName().getString());
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}