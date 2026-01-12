package com.github.alexmodguy.alexscaves.server.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.blockentity.BeholderBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockState;
// ForgeChunkManager removed in NeoForge 1.21

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OccultGemItem extends Item {

    public OccultGemItem() {
        super(new Properties());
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
        return compoundtag.contains("BeholderDimension") || compoundtag.contains("BeholderPos");
    }

    private static Optional<ResourceKey<Level>> getBeholderDimension(CompoundTag tag) {
        return Level.RESOURCE_KEY_CODEC.parse(NbtOps.INSTANCE, tag.get("BeholderDimension")).result();
    }

    @Nullable
    public static GlobalPos getBeholderPosition(CompoundTag tag) {
        boolean flag = tag.contains("BeholderPos");
        boolean flag1 = tag.contains("BeholderDimension");
        if (flag && flag1) {
            Optional<ResourceKey<Level>> optional = getBeholderDimension(tag);
            if (optional.isPresent()) {
                // In 1.21, readBlockPos returns Optional<BlockPos> and takes the tag with key
                Optional<BlockPos> blockPosOpt = BlockPos.CODEC.parse(NbtOps.INSTANCE, tag.get("BeholderPos")).result();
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
            GlobalPos globalPos = getBeholderPosition(tag);
            if (globalPos != null && globalPos.dimension() != null && globalPos.dimension().equals(level.dimension()) && !level.isClientSide && level instanceof ServerLevel serverLevel) {
                ServerLevel dimensionLevel = serverLevel.getServer().getLevel(globalPos.dimension());
                if (dimensionLevel != null) {
                    loadChunksAround(dimensionLevel, player.getUUID(), globalPos.pos(), true);
                    BlockState blockState = dimensionLevel.getBlockState(globalPos.pos());
                    if (blockState.is(ACBlockRegistry.BEHOLDER.get())) {
                        if(dimensionLevel.getBlockEntity(globalPos.pos()) instanceof BeholderBlockEntity blockEntity){
                            blockEntity.startObserving(dimensionLevel, player);
                        }
                    }
                }
            }
            return InteractionResultHolder.success(itemstack);
        }
        return InteractionResultHolder.pass(itemstack);
    }


    private static void loadChunksAround(ServerLevel serverLevel, UUID ticket, BlockPos center, boolean load) {
        // TODO: ForgeChunkManager removed in NeoForge 1.21
        // Chunk forcing needs to be reimplemented with new API if needed
    }


    public void inventoryTick(ItemStack itemStack, Level level, Entity entity, int i, boolean b) {
        if (!level.isClientSide) {
            if (isActive(itemStack)) {
                CompoundTag compoundtag = getTagOrEmpty(itemStack);
                if (compoundtag.contains("BeholderTracked") && !compoundtag.getBoolean("BeholderTracked")) {
                    return;
                }
                Optional<ResourceKey<Level>> optional = getBeholderDimension(compoundtag);
                if (optional.isPresent() && optional.get() == level.dimension() && compoundtag.contains("BeholderPos")) {
                    Optional<BlockPos> blockPosOpt = BlockPos.CODEC.parse(NbtOps.INSTANCE, compoundtag.get("BeholderPos")).result();
                    if (blockPosOpt.isEmpty()) return;
                    BlockPos blockpos = blockPosOpt.get();
                    boolean flag = false;
                    if ((entity.tickCount + entity.getId()) % 20 == 0) {
                        if (level.isLoaded(blockpos) && !level.getBlockState(blockpos).is(ACBlockRegistry.BEHOLDER.get())) {
                            flag = true;
                        }
                    }
                    if (!level.isInWorldBounds(blockpos) || flag) {
                        compoundtag.remove("BeholderPos");
                        compoundtag.remove("BeholderDimension");
                        setTag(itemStack, compoundtag);
                    }
                }
            }
        }
    }

    public InteractionResult useOn(UseOnContext context) {
        BlockPos blockpos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getBlockState(blockpos).is(ACBlockRegistry.BEHOLDER.get())) {
            return super.useOn(context);
        } else {
            level.playSound((Player) null, blockpos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
            Player player = context.getPlayer();
            ItemStack itemstack = context.getItemInHand();
            boolean flag = !player.getAbilities().instabuild && itemstack.getCount() == 1;
            if (flag) {
                CompoundTag tag = getTagOrEmpty(itemstack);
                this.addBeholderTags(level.dimension(), blockpos, tag);
                setTag(itemstack, tag);
            } else {
                ItemStack itemstack1 = new ItemStack(ACItemRegistry.OCCULT_GEM.get(), 1);
                CompoundTag compoundtag = hasTag(itemstack) ? getTagOrEmpty(itemstack) : new CompoundTag();
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }

                this.addBeholderTags(level.dimension(), blockpos, compoundtag);
                setTag(itemstack1, compoundtag);
                if (!player.getInventory().add(itemstack1)) {
                    player.drop(itemstack1, false);
                }
            }

            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    private void addBeholderTags(ResourceKey<Level> levelResourceKey, BlockPos blockPos, CompoundTag tag) {
        // In 1.21, use BlockPos.CODEC instead of NbtUtils.writeBlockPos
        BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, blockPos).result().ifPresent(encoded -> {
            tag.put("BeholderPos", encoded);
        });
        Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, levelResourceKey).result().ifPresent((p_40731_) -> {
            tag.put("BeholderDimension", p_40731_);
        });
        tag.putBoolean("BeholderTracked", true);
    }

    public boolean isFoil(ItemStack stack) {
        if (hasTag(stack)) {
            CompoundTag tag = getTagOrEmpty(stack);
            if (tag.contains("BeholderPos")) {
                Optional<ResourceKey<Level>> optional = getBeholderDimension(tag);
                Optional<BlockPos> blockPosOpt = BlockPos.CODEC.parse(NbtOps.INSTANCE, tag.get("BeholderPos")).result();
                return optional.isPresent() && blockPosOpt.isPresent();
            }
        }
        return super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (hasTag(stack)) {
            CompoundTag tag = getTagOrEmpty(stack);
            if (tag.contains("BeholderPos")) {
                Optional<ResourceKey<Level>> optional = getBeholderDimension(tag);
                Optional<BlockPos> blockPosOpt = BlockPos.CODEC.parse(NbtOps.INSTANCE, tag.get("BeholderPos")).result();
                if (optional.isPresent() && blockPosOpt.isPresent()) {
                    BlockPos blockpos = blockPosOpt.get();
                    Component untranslated = Component.translatable("item.alexscaves.occult_gem.desc", blockpos.getX(), blockpos.getY(), blockpos.getZ()).withStyle(ChatFormatting.GRAY);
                    tooltip.add(untranslated);
                }
            }
        }
        super.appendHoverText(stack, context, tooltip, flagIn);
    }
}
