package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.inventory.SpelunkeryTableMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;


public class SpelunkeryTableChangeMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SpelunkeryTableChangeMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "spelunkery_table_change_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpelunkeryTableChangeMessage> STREAM_CODEC = StreamCodec.of(SpelunkeryTableChangeMessage::write, SpelunkeryTableChangeMessage::read);


    public boolean pass;

    public SpelunkeryTableChangeMessage(boolean pass) {
        this.pass = pass;
    }


    public SpelunkeryTableChangeMessage() {
    }

    public static SpelunkeryTableChangeMessage read(RegistryFriendlyByteBuf buf) {
        return new SpelunkeryTableChangeMessage(buf.readBoolean());
    }

    public static void write(RegistryFriendlyByteBuf buf, SpelunkeryTableChangeMessage message) {
        buf.writeBoolean(message.pass);
    }

    public static void handle(SpelunkeryTableChangeMessage message, IPayloadContext context) {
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