package com.shadowstatic.mod;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import java.util.ArrayList;
import java.util.List;

public class JournalArchiveData {
    private static final String TAG_KEY = "ShadowStaticJournal";
    private static final String TAG_ORDER = "DecodedOrder";

    public static List<Integer> getDecodedOrder(ServerPlayer player) {
        int[] arr = player.getPersistentData().getCompound(TAG_KEY).getIntArray(TAG_ORDER);
        List<Integer> list = new ArrayList<>();
        for (int id : arr) list.add(id);
        return list;
    }

    public static boolean hasDecodedChip(ServerPlayer player, int chipId) {
        return getDecodedOrder(player).contains(chipId);
    }

    public static boolean recordChip(ServerPlayer player, int chipId) {
        List<Integer> order = getDecodedOrder(player);
        if (order.contains(chipId)) return false;
        order.add(chipId);
        CompoundTag root = player.getPersistentData().getCompound(TAG_KEY);
        root.put(TAG_ORDER, new IntArrayTag(order));
        player.getPersistentData().put(TAG_KEY, root);
        if (order.size() >= 30) {
            Advancement adv = player.server.getAdvancements().getAdvancement(new ResourceLocation("shadowstatic", "through_the_white_noise"));
            if (adv != null) {
                AdvancementProgress p = player.getAdvancements().getOrStartProgress(adv);
                if (!p.isDone()) for (String c : p.getRemainingCriteria()) player.getAdvancements().award(adv, c);
            }
        }
        return true;
    }

    public static String getEntryTitle(int id) {
        return switch (id) {
            case 1 -> "Архив #01: Прорыв периметра";
            case 2 -> "Архив #02: Протокол эвакуации";
            case 3 -> "Архив #03: Проект «Эгида»";
            default -> String.format("Архив #%02d: Запись Сигнала", id);
        };
    }

    public static String getEntryBody(int id) {
        return switch (id) {
            case 1 -> "Небо раскололось за три минуты. Флот Астро подавил орбитальные ретрансляторы. Выжившим приказано уходить на -3 уровень к Пульту Эвакуации.";
            case 2 -> "Координаты Пустоты Сигнала стабильны. Если кто-то найдёт этот чип — не верьте тишине в главном зале. Колосс ещё дышит.";
            case 3 -> "75-метровый титан подключён к четырём зарядным пилонам. Удерживающие кабели блокируют его волю, но Ядро продолжает трансляцию.";
            default -> "Восстановленный фрагмент телеметрии Сектора-4 [Частота #" + id + "]. Данные подтверждают активность в глубине Пустоты.";
        };
    }
}
