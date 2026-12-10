package com.shadowstatic.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import java.util.UUID;

public class ChipReaderBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final int TOTAL_TICKS = 140; // 7 секунд
    private int progressTicks = 0;
    private int currentChipId = 0;
    private UUID operatorUuid = null;

    public ChipReaderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.CHIP_READER_BE.get(), pos, state);
    }

    public boolean isBusy() { return currentChipId > 0; }

    public static ItemStack findJournalInInventory(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.getItem() instanceof SignalJournalItem) return s;
        }
        return ItemStack.EMPTY;
    }

    public boolean tryInsertChip(ServerPlayer player, ItemStack chipStack) {
        if (isBusy()) {
            player.displayClientMessage(Component.literal("§e[ЗАНЯТО] Считыватель уже обрабатывает носитель..."), true);
            return false;
        }
        int chipId = LoreChipItem.getChipId(chipStack);
        if (chipId <= 0) {
            player.level().playSound(null, worldPosition, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.8F, 0.8F);
            player.displayClientMessage(Component.literal("§c[ОШИБКА] Носитель повреждён или пуст!"), true);
            return false;
        }
        ItemStack journal = findJournalInInventory(player);
        if (journal.isEmpty()) {
            player.level().playSound(null, worldPosition, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.8F, 0.9F);
            player.displayClientMessage(Component.literal("§c[ОШИБКА] Требуется Бортовой журнал для записи!"), true);
            return false;
        }
        if (JournalArchiveData.hasDecodedChip(player, chipId)) {
            player.displayClientMessage(Component.literal(String.format("§7[ИНФО] Чип #%02d уже записан в ваш Журнал.", chipId)), true);
            return false;
        }
        this.currentChipId = chipId;
        this.progressTicks = 0;
        this.operatorUuid = player.getUUID();
        chipStack.shrink(1);
        player.level().playSound(null, worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.6F, 1.6F);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChipReaderBlockEntity be) {
        if (!be.isBusy() || be.operatorUuid == null || level.getServer() == null) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(be.operatorUuid);
        if (player == null) return;

        ItemStack journal = findJournalInInventory(player);
        if (journal.isEmpty()) {
            player.displayClientMessage(Component.literal("§c[ПАУЗА] Верните Бортовой журнал в инвентарь!"), true);
            return;
        }

        be.progressTicks++;
        if (be.progressTicks < TOTAL_TICKS) {
            int percent = (int) ((be.progressTicks / (float) TOTAL_TICKS) * 100);
            int dotPhase = (be.progressTicks / 8) % 3;
            String dots = dotPhase == 0 ? "." : (dotPhase == 1 ? ".." : "...");
            player.displayClientMessage(Component.literal("§bИдёт расшифровка" + dots + " §f[" + percent + "%]"), true);
            if (be.progressTicks % 20 == 0) level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.3F, 1.4F);
        } else {
            JournalArchiveData.recordChip(player, be.currentChipId);
            SignalJournalItem.syncPagesToItem(journal, player);
            level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, 1.5F);
            player.displayClientMessage(Component.literal(String.format("§a[ГОТОВО] Чип #%02d расшифрован! Запись добавлена в Бортовой журнал.", be.currentChipId)), true);
            be.currentChipId = 0;
            be.progressTicks = 0;
            be.operatorUuid = null;
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 0, state -> {
            if (!isBusy()) return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
            if (progressTicks <= 30) return state.setAndContinue(RawAnimation.begin().thenPlayAndHold("feed_chip"));
            return state.setAndContinue(RawAnimation.begin().thenLoop("decrypting"));
        }));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); tag.putInt("Progress", progressTicks); tag.putInt("ChipId", currentChipId); if (operatorUuid != null) tag.putUUID("Operator", operatorUuid); }
    @Override public void load(CompoundTag tag) { super.load(tag); progressTicks = tag.getInt("Progress"); currentChipId = tag.getInt("ChipId"); if (tag.hasUUID("Operator")) operatorUuid = tag.getUUID("Operator"); }
    @Nullable @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
}
