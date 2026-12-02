package net.donila.friend.entity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Общий прогресс копания одного блока.
 *
 * Если несколько Борь бьют один блок, их удары складываются, и блок ломается
 * быстрее, чем каждым по отдельности.
 */
public final class ОбщаяКопка {
    private static final long ЗАБЫТЬ = 60L;
    private static final Map<String, ОбщаяКопка.Запись> КОПКА = new HashMap<>();
    private static long чистилиВ = -1000L;

    private ОбщаяКопка() {
    }

    public static double добавить(World мир, BlockPos где, int кто, double мой, double прирост) {
        long сейчас = мир.getTime();
        if (сейчас - чистилиВ > 100L) {
            чистить(сейчас);
            чистилиВ = сейчас;
        }

        String ключ = мир.getRegistryKey().getValue() + ":" + где.asLong();
        Запись з = КОПКА.get(ключ);
        if (з == null) {
            з = new Запись(мой, сейчас);
            КОПКА.put(ключ, з);
        }

        double всего = Math.min(1.0, Math.max(з.сколько, мой) + Math.max(0.0, прирост));
        з.сколько = всего;
        з.когда = сейчас;
        return всего;
    }

    public static void убрать(World мир, BlockPos где) {
        КОПКА.remove(мир.getRegistryKey().getValue() + ":" + где.asLong());
    }

    private static void чистить(long сейчас) {
        Iterator<Map.Entry<String, Запись>> и = КОПКА.entrySet().iterator();
        while (и.hasNext()) {
            if (сейчас - и.next().getValue().когда > ЗАБЫТЬ) {
                и.remove();
            }
        }
    }

    private static final class Запись {
        double сколько;
        long когда;

        Запись(double сколько, long когда) {
            this.сколько = сколько;
            this.когда = когда;
        }
    }
}
