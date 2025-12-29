package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexthe666.citadel.server.message.PacketBufferUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public class UpdateCaveBiomeMapTagMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateCaveBiomeMapTagMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "update_cave_biome_map_tag_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateCaveBiomeMapTagMessage> STREAM_CODEC = StreamCodec.of(UpdateCaveBiomeMapTagMessage::write, UpdateCaveBiomeMapTagMessage::read);


    private UUID userUUID;
    private UUID caveBiomeMapUUID;
    private CompoundTag tag;

    public UpdateCaveBiomeMapTagMessage(UUID userUUID, UUID caveBiomeMapUUID, CompoundTag tag) {
        this.userUUID = userUUID;
        this.caveBiomeMapUUID = caveBiomeMapUUID;
        this.tag = tag;
    }


    public static UpdateCaveBiomeMapTagMessage read(RegistryFriendlyByteBuf buf) {
        return new UpdateCaveBiomeMapTagMessage(buf.readUUID(), buf.readUUID(), PacketBufferUtils.readTag(buf));
    }

    public static void write(RegistryFriendlyByteBuf buf, UpdateCaveBiomeMapTagMessage message) {
        buf.writeUUID(message.userUUID);
        buf.writeUUID(message.caveBiomeMapUUID);
        PacketBufferUtils.writeTag(buf, message.tag);
    }

    public static void handle(UpdateCaveBiomeMapTagMessage message, IPayloadContext context) {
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
