package com.github.alexmodguy.alexscaves.server.message;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.item.UpdatesStackTags;
import com.github.alexthe666.citadel.server.message.PacketBufferUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;


public class UpdateItemTagMessage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateItemTagMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AlexsCaves.MODID, "update_item_tag_message"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateItemTagMessage> STREAM_CODEC = StreamCodec.of(UpdateItemTagMessage::write, UpdateItemTagMessage::read);


    private int entityId;
    private ItemStack itemStackFrom;

    public UpdateItemTagMessage(int entityId, ItemStack itemStackFrom) {
        this.entityId = entityId;
        this.itemStackFrom = itemStackFrom;
    }


    public static UpdateItemTagMessage read(RegistryFriendlyByteBuf buf) {
        return new UpdateItemTagMessage(buf.readInt(), PacketBufferUtils.readItemStack(buf));
    }

    public static void write(RegistryFriendlyByteBuf buf, UpdateItemTagMessage message) {
        buf.writeInt(message.entityId);
        PacketBufferUtils.writeItemStack(buf, message.itemStackFrom);
    }

    public static void handle(UpdateItemTagMessage message, IPayloadContext context) {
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
