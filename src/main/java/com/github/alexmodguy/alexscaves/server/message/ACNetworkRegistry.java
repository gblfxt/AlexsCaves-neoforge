package com.github.alexmodguy.alexscaves.server.message;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = AlexsCaves.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ACNetworkRegistry {

    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(AlexsCaves.MODID).versioned("1.0");

        // Bidirectional payloads (can be sent both ways)
        registrar.playBidirectional(
            PossessionKeyMessage.TYPE,
            PossessionKeyMessage.STREAM_CODEC,
            new DirectionalPayloadHandler<>(
                PossessionKeyMessage::handleClient,
                PossessionKeyMessage::handleServer
            )
        );

        registrar.playBidirectional(
            ArmorKeyMessage.TYPE,
            ArmorKeyMessage.STREAM_CODEC,
            new DirectionalPayloadHandler<>(
                ArmorKeyMessage::handleClient,
                ArmorKeyMessage::handleServer
            )
        );

        registrar.playBidirectional(
            MountedEntityKeyMessage.TYPE,
            MountedEntityKeyMessage.STREAM_CODEC,
            new DirectionalPayloadHandler<>(
                MountedEntityKeyMessage::handleClient,
                MountedEntityKeyMessage::handleServer
            )
        );

        registrar.playBidirectional(
            MultipartEntityMessage.TYPE,
            MultipartEntityMessage.STREAM_CODEC,
            new DirectionalPayloadHandler<>(
                MultipartEntityMessage::handleClient,
                MultipartEntityMessage::handleServer
            )
        );

        registrar.playBidirectional(
            BeholderRotateMessage.TYPE,
            BeholderRotateMessage.STREAM_CODEC,
            new DirectionalPayloadHandler<>(
                BeholderRotateMessage::handleClient,
                BeholderRotateMessage::handleServer
            )
        );

        registrar.playBidirectional(
            BeholderSyncMessage.TYPE,
            BeholderSyncMessage.STREAM_CODEC,
            new DirectionalPayloadHandler<>(
                BeholderSyncMessage::handleClient,
                BeholderSyncMessage::handleServer
            )
        );

        registrar.playBidirectional(
            PlayerJumpFromMagnetMessage.TYPE,
            PlayerJumpFromMagnetMessage.STREAM_CODEC,
            new DirectionalPayloadHandler<>(
                PlayerJumpFromMagnetMessage::handleClient,
                PlayerJumpFromMagnetMessage::handleServer
            )
        );

        // Server-to-client payloads
        registrar.playToClient(
            WorldEventMessage.TYPE,
            WorldEventMessage.STREAM_CODEC,
            WorldEventMessage::handleClient
        );

        registrar.playToClient(
            UpdateBossBarMessage.TYPE,
            UpdateBossBarMessage.STREAM_CODEC,
            UpdateBossBarMessage::handleClient
        );

        registrar.playToClient(
            UpdateEffectVisualityEntityMessage.TYPE,
            UpdateEffectVisualityEntityMessage.STREAM_CODEC,
            UpdateEffectVisualityEntityMessage::handleClient
        );

        registrar.playToClient(
            SundropRainbowMessage.TYPE,
            SundropRainbowMessage.STREAM_CODEC,
            SundropRainbowMessage::handleClient
        );

        registrar.playToClient(
            UpdateCaveBiomeMapTagMessage.TYPE,
            UpdateCaveBiomeMapTagMessage.STREAM_CODEC,
            UpdateCaveBiomeMapTagMessage::handleClient
        );

        registrar.playToClient(
            UpdateItemTagMessage.TYPE,
            UpdateItemTagMessage.STREAM_CODEC,
            UpdateItemTagMessage::handleClient
        );

        registrar.playToClient(
            UpdateBossEruptionStatus.TYPE,
            UpdateBossEruptionStatus.STREAM_CODEC,
            UpdateBossEruptionStatus::handleClient
        );

        // Client-to-server payloads
        registrar.playToServer(
            SpelunkeryTableChangeMessage.TYPE,
            SpelunkeryTableChangeMessage.STREAM_CODEC,
            SpelunkeryTableChangeMessage::handleServer
        );

        registrar.playToServer(
            SpelunkeryTableCompleteTutorialMessage.TYPE,
            SpelunkeryTableCompleteTutorialMessage.STREAM_CODEC,
            SpelunkeryTableCompleteTutorialMessage::handleServer
        );

        AlexsCaves.LOGGER.info("Registered Alex's Caves network payloads");
    }
}
