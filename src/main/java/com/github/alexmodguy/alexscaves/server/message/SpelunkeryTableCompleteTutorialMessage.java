package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.world.entity.player.Player;


public class SpelunkeryTableCompleteTutorialMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SpelunkeryTableCompleteTutorialMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "spelunkery_table_complete_tutorial_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpelunkeryTableCompleteTutorialMessage> STREAM_CODEC = StreamCodec.of(SpelunkeryTableCompleteTutorialMessage::write, SpelunkeryTableCompleteTutorialMessage::read);

    public boolean completedTutorial;

    public SpelunkeryTableCompleteTutorialMessage(boolean completedTutorial) {
        this.completedTutorial = completedTutorial;
    }

    public static SpelunkeryTableCompleteTutorialMessage read(RegistryFriendlyByteBuf buf) {
        return new SpelunkeryTableCompleteTutorialMessage(buf.readBoolean());
    }

    public static void write(RegistryFriendlyByteBuf buf, SpelunkeryTableCompleteTutorialMessage message) {
        buf.writeBoolean(message.completedTutorial);
    }

    public static void handleServer(SpelunkeryTableCompleteTutorialMessage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            AlexsCaves.PROXY.setSpelunkeryTutorialComplete(message.completedTutorial);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}