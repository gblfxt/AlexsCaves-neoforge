package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.misc.ACAdvancementTriggerRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
// ForgeChunkManager removed in NeoForge 1.21

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RemoteDetonatorItem extends Item {

    public RemoteDetonatorItem() {
        super(new Item.Properties().stacksTo(1));
    }

    // Helper methods for 1.21 DataComponents API
    private static CompoundTag getTagOrEmpty(ItemStack stack) {
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        return customData != null ? customData.copyTag() : new CompoundTag();
    }

    private static void setTag(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static boolean hasTag(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static boolean isActive(ItemStack itemStack) {
        if (!hasTag(itemStack)) return false;
        CompoundTag compoundtag = getTagOrEmpty(itemStack);
        return compoundtag.contains("BombDimension") || compoundtag.contains("BombPos");
    }

    private static Optional<ResourceKey<Level>> getBombDimension(CompoundTag tag) {
        return Level.RESOURCE_KEY_CODEC.parse(NbtOps.INSTANCE, tag.get("BombDimension")).result();
    }

    @Nullable
    public static GlobalPos getBombPosition(CompoundTag tag) {
        boolean flag = tag.contains("BombPos");
        boolean flag1 = tag.contains("BombDimension");
        if (flag && flag1) {
            Optional<ResourceKey<Level>> optional = getBombDimension(tag);
            if (optional.isPresent()) {
                Optional<BlockPos> blockPosOpt = BlockPos.CODEC.parse(NbtOps.INSTANCE, tag.get("BombPos")).result();
                if (blockPosOpt.isPresent()) {
                    return GlobalPos.of(optional.get(), blockPosOpt.get());
                }
            }
        }

        return null;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (isActive(itemstack)) {
            CompoundTag tag = getTagOrEmpty(itemstack);
            GlobalPos globalPos = getBombPosition(tag);
            if(globalPos != null && globalPos.dimension() != null && !level.isClientSide && level instanceof ServerLevel serverLevel){
                ServerLevel dimensionLevel = serverLevel.getServer().getLevel(globalPos.dimension());
                if(dimensionLevel != null){
                    loadChunksAround(dimensionLevel, player.getUUID(), globalPos.pos(), true);
                    BlockState blockState = dimensionLevel.getBlockState(globalPos.pos());
                    if(blockState.is(ACTagRegistry.REMOTE_DETONATOR_ACTIVATES)){
                        blockState.onCaughtFire(dimensionLevel, globalPos.pos(), Direction.UP, player);
                        if(player.distanceToSqr(globalPos.pos().getCenter()) > 1000){
                            ACAdvancementTriggerRegistry.REMOTE_DETONATION.get().triggerForEntity(player);
                        }
                        tag.remove("BombDimension");
                        tag.remove("BombPos");
                        setTag(itemstack, tag);
                        level.setBlockAndUpdate(globalPos.pos(), Blocks.AIR.defaultBlockState());
                    }
                }
            }
            return InteractionResultHolder.success(itemstack);
        }
        return InteractionResultHolder.pass(itemstack);
    }


    private static void loadChunksAround(ServerLevel serverLevel, UUID ticket, BlockPos center, boolean load){
        // TODO: ForgeChunkManager removed in NeoForge 1.21
        // Chunk forcing needs to be reimplemented with new API if needed
    }


    public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int i, boolean b) {
        if (!level.isClientSide) {
            if (isActive(itemStack)) {
                CompoundTag compoundtag = getTagOrEmpty(itemStack);
                if (compoundtag.contains("BombTracked") && !compoundtag.getBoolean("BombTracked")) {
                    return;
                }
                Optional<ResourceKey<Level>> optional = getBombDimension(compoundtag);
                if (optional.isPresent() && optional.get() == level.dimension() && compoundtag.contains("BombPos")) {
                    Optional<BlockPos> blockPosOpt = BlockPos.CODEC.parse(NbtOps.INSTANCE, compoundtag.get("BombPos")).result();
                    if (blockPosOpt.isEmpty()) return;
                    BlockPos blockpos = blockPosOpt.get();
                    boolean flag = false;
                    if((entity.tickCount + entity.getId()) % 20 == 0){
                        if(level.isLoaded(blockpos) && !level.getBlockState(blockpos).is(ACTagRegistry.REMOTE_DETONATOR_ACTIVATES)){
                            flag = true;
                        }
                    }
                    if (!level.isInWorldBounds(blockpos) || flag) {
                        compoundtag.remove("BombPos");
                        compoundtag.remove("BombDimension");
                        setTag(itemStack, compoundtag);
                    }
                }
            }
        }
    }

    public InteractionResult useOn(UseOnContext context) {
        BlockPos blockpos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getBlockState(blockpos).is(ACTagRegistry.REMOTE_DETONATOR_ACTIVATES)) {
            return super.useOn(context);
        } else {
            level.playSound((Player)null, blockpos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
            Player player = context.getPlayer();
            ItemStack itemstack = context.getItemInHand();
            boolean flag = !player.getAbilities().instabuild && itemstack.getCount() == 1;
            if (flag) {
                CompoundTag tag = getTagOrEmpty(itemstack);
                this.addBombTags(level.dimension(), blockpos, tag);
                setTag(itemstack, tag);
            } else {
                ItemStack itemstack1 = new ItemStack(ACItemRegistry.REMOTE_DETONATOR.get(), 1);
                CompoundTag compoundtag = hasTag(itemstack) ? getTagOrEmpty(itemstack) : new CompoundTag();
                itemstack.shrink(1);
                this.addBombTags(level.dimension(), blockpos, compoundtag);
                setTag(itemstack1, compoundtag);
                if (!player.getInventory().add(itemstack1)) {
                    player.drop(itemstack1, false);
                }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    private void addBombTags(ResourceKey<Level> levelResourceKey, BlockPos blockPos, CompoundTag tag) {
        BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, blockPos).result().ifPresent(encoded -> {
            tag.put("BombPos", encoded);
        });
        Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, levelResourceKey).result().ifPresent((p_40731_) -> {
            tag.put("BombDimension", p_40731_);
        });
        tag.putBoolean("BombTracked", true);
    }


    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (hasTag(stack)) {
            CompoundTag tag = getTagOrEmpty(stack);
            if (tag.contains("BombPos")) {
                Optional<ResourceKey<Level>> optional = getBombDimension(tag);
                Optional<BlockPos> blockPosOpt = BlockPos.CODEC.parse(NbtOps.INSTANCE, tag.get("BombPos")).result();
                if (optional.isPresent() && blockPosOpt.isPresent()) {
                    BlockPos blockpos = blockPosOpt.get();
                    Component untranslated = Component.translatable("item.alexscaves.remote_detonator.desc", blockpos.getX(), blockpos.getY(), blockpos.getZ()).withStyle(ChatFormatting.GRAY);
                    tooltip.add(untranslated);
                }
            }
        }
        super.appendHoverText(stack, context, tooltip, flagIn);
    }
}
