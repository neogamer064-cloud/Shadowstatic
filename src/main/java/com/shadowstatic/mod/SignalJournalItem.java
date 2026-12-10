package com.shadowstatic.mod;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class SignalJournalItem extends Item {
    public SignalJournalItem(Properties properties) { super(properties.stacksTo(1)); }

    public static void syncPagesToItem(ItemStack journalStack, ServerPlayer player) {
        List<Integer> order = JournalArchiveData.getDecodedOrder(player);
        CompoundTag tag = journalStack.getOrCreateTag();
        tag.putString("title", "Бортовой журнал");
        tag.putString("author", "Оператор Сектора-4");
        ListTag pages = new ListTag();
        String intro = "{\"text\":\"БОРТОВОЙ ЖУРНАЛ\\nСектор Hills-4\\n\\nВосстановлено записей: " + order.size() + "\\n\\nВставляйте Чипы Памяти в Считыватель для записи данных.\"}";
        pages.add(StringTag.valueOf(intro));
        for (int chipId : order) {
            String pageJson = Component.Serializer.toJson(
                Component.literal(JournalArchiveData.getEntryTitle(chipId) + "\n\n").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD)
                    .append(Component.literal(JournalArchiveData.getEntryBody(chipId)).withStyle(ChatFormatting.BLACK))
            );
            pages.add(StringTag.valueOf(pageJson));
        }
        tag.put("pages", pages);
        player.containerMenu.broadcastChanges();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && entity instanceof ServerPlayer sp && !stack.hasTag()) {
            syncPagesToItem(stack, sp);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            syncPagesToItem(stack, sp);
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
        } else if (level.isClientSide) {
            if (!stack.hasTag() || !stack.getTag().contains("pages")) {
                CompoundTag t = stack.getOrCreateTag();
                t.putString("title", "Бортовой журнал");
                t.putString("author", "Оператор Сектора-4");
                ListTag p = new ListTag();
                p.add(StringTag.valueOf("{\"text\":\"БОРТОВОЙ ЖУРНАЛ\\nСектор Hills-4\\n\\nЗаписей пока нет.\"}"));
                t.put("pages", p);
            }
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Minecraft.getInstance().setScreen(new BookViewScreen(new BookViewScreen.WrittenBookAccess(stack))));
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int count = (stack.hasTag() && stack.getTag().contains("pages")) ? Math.max(0, stack.getTag().getList("pages", 8).size() - 1) : 0;
        tooltip.add(Component.literal("Носитель синхронизации Цитадели").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.literal("Восстановлено записей: " + count).withStyle(ChatFormatting.GRAY));
    }
}
