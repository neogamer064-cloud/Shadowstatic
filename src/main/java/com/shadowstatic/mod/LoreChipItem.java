package com.shadowstatic.mod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class LoreChipItem extends Item {
    public LoreChipItem(Properties properties) { super(properties.stacksTo(1)); }

    public static ItemStack createChip(Item item, int chipId) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putInt("ChipId", chipId);
        return stack;
    }

    public static int getChipId(ItemStack stack) {
        return (stack.hasTag() && stack.getTag().getInt("ChipId") > 0) ? stack.getTag().getInt("ChipId") : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int id = getChipId(stack);
        if (id > 0) {
            tooltip.add(Component.literal(String.format("Архивный носитель №%02d", id)).withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.literal("Вставьте в Считыватель (ПКМ)").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.literal("[ПОВРЕЖДЁННЫЙ НОСИТЕЛЬ]").withStyle(ChatFormatting.RED));
        }
    }
}
