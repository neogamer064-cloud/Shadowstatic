package com.shadowstatic.mod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class TacticalFlashlightItem extends Item {
    public TacticalFlashlightItem(Properties properties) { super(properties.stacksTo(1)); }

    public static boolean isTurnedOn(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Active");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            CompoundTag tag = stack.getOrCreateTag();
            boolean next = !tag.getBoolean("Active");
            tag.putBoolean("Active", next);
            level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.8F, next ? 1.4F : 0.9F);
            player.displayClientMessage(Component.literal(next ? "§b[ФОНАРЬ: ВКЛ]" : "§7[ФОНАРЬ: ВЫКЛ]"), true);
            if (!next) clearPreviousLight(level, tag);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player player)) return;
        CompoundTag tag = stack.getOrCreateTag();

        boolean isMain = player.getMainHandItem() == stack;
        boolean isOff = !isMain && player.getOffhandItem() == stack && !(player.getMainHandItem().getItem() instanceof TacticalFlashlightItem);
        if (!isTurnedOn(stack) || (!isMain && !isOff)) { clearPreviousLight(level, tag); return; }

        HitResult hit = player.pick(12.0D, 0.0F, false);
        BlockPos targetPos = hit.getType() == HitResult.Type.BLOCK
            ? ((BlockHitResult) hit).getBlockPos().relative(((BlockHitResult) hit).getDirection())
            : BlockPos.containing(player.getEyePosition().add(player.getLookAngle().scale(6.0D)));

        if (!level.getBlockState(targetPos).isAir() && !level.getBlockState(targetPos).is(Blocks.LIGHT)) {
            if (level.getBlockState(targetPos.above()).isAir()) targetPos = targetPos.above();
            else targetPos = player.blockPosition().above();
        }

        BlockPos oldPos = tag.contains("LightPos") ? BlockPos.of(tag.getLong("LightPos")) : null;
        if (oldPos != null && !oldPos.equals(targetPos)) {
            clearPreviousLight(level, tag);
        }

        if (level.getBlockState(targetPos).isAir() || level.getBlockState(targetPos).is(Blocks.LIGHT)) {
            if (!level.getBlockState(targetPos).is(Blocks.LIGHT)) {
                level.setBlock(targetPos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15), 3);
            }
            tag.putLong("LightPos", targetPos.asLong());
        }
    }

    private void clearPreviousLight(Level level, CompoundTag tag) {
        if (tag.contains("LightPos")) {
            BlockPos oldPos = BlockPos.of(tag.getLong("LightPos"));
            if (level.getBlockState(oldPos).is(Blocks.LIGHT)) {
                level.setBlock(oldPos, Blocks.AIR.defaultBlockState(), 3);
            }
            tag.remove("LightPos");
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean on = isTurnedOn(stack);
        tooltip.add(Component.literal("Статус: " + (on ? "ВКЛЮЧЁН" : "ВЫКЛЮЧЕН")).withStyle(on ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("ПКМ — переключить луч").withStyle(ChatFormatting.GRAY));
    }
}
