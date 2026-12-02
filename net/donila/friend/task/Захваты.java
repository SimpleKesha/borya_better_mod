package net.donila.friend.task;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;

/**
 * Короткие заявки Бори на цель: дерево, жилу, моба.
 * Не даёт всем Борям одной команды бежать к одному и тому же дереву.
 */
public final class Захваты {
    private static final long ДЕРЖАТЬ = 600L;
    private static final Map<String, Захваты.Заявка> ЗАНЯТО = new HashMap<>();
    private static long чистилиВ = -1000L;

    private Захваты() {
    }

    public static boolean свободно(String вид, Object цель, BoryaEntity кто) {
        if (кто == null || кто.getWorld().isClient) {
            return true;
        }

        Заявка з = ЗАНЯТО.get(ключ(вид, цель));
        return з == null || з.кто.equals(кто.getUuid()) || з.до <= кто.getWorld().getTime();
    }

    public static void занять(String вид, Object цель, BoryaEntity кто) {
        if (кто == null || кто.getWorld().isClient) {
            return;
        }

        long сейчас = кто.getWorld().getTime();
        if (сейчас - чистилиВ > 200L) {
            чистить(сейчас);
            чистилиВ = сейчас;
        }

        ЗАНЯТО.put(ключ(вид, цель), new Заявка(кто.getUuid(), сейчас + ДЕРЖАТЬ));
    }

    public static void держать(String вид, Object цель, BoryaEntity кто) {
        занять(вид, цель, кто);
    }

    public static void освободить(String вид, Object цель) {
        ЗАНЯТО.remove(ключ(вид, цель));
    }

    public static void отпустить(BoryaEntity кто) {
        if (кто == null) {
            return;
        }

        UUID чей = кто.getUuid();
        ЗАНЯТО.values().removeIf(з -> з.кто.equals(чей));
    }

    public static void отпуститьВид(BoryaEntity кто, String вид) {
        if (кто == null) {
            return;
        }

        UUID чей = кто.getUuid();
        String начало = вид + ":";
        ЗАНЯТО.entrySet().removeIf(е -> е.getKey().startsWith(начало) && е.getValue().кто.equals(чей));
    }

    private static void чистить(long сейчас) {
        Iterator<Map.Entry<String, Заявка>> и = ЗАНЯТО.entrySet().iterator();
        while (и.hasNext()) {
            if (и.next().getValue().до <= сейчас) {
                и.remove();
            }
        }
    }

    private static String ключ(String вид, Object цель) {
        return вид + ":" + String.valueOf(цель);
    }

    private record Заявка(UUID кто, long до) {
    }
}
