package net.donila.friend.talk;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.Identifier;

/**
 * Общий голос всех Борь: не даёт им одновременно говорить одну и ту же
 * реплику про кота, сон, удар и прочие события.
 */
public final class ОбщийГолос {
    private static final Map<String, Long> БЫЛО = new HashMap<>();
    private static long чистилиВ = -1000L;

    private ОбщийГолос() {
    }

    public static boolean можно(Identifier вид, long сейчас, long пауза) {
        return можно("вид:" + вид, сейчас, пауза);
    }

    public static boolean можно(String ключ, long сейчас, long пауза) {
        if (сейчас - чистилиВ > 400L) {
            чистить(сейчас);
            чистилиВ = сейчас;
        }

        Long было = БЫЛО.get(ключ);
        return было == null || сейчас - было >= пауза;
    }

    public static void занял(Identifier вид, long сейчас) {
        занял("вид:" + вид, сейчас);
    }

    public static void занял(String ключ, long сейчас) {
        БЫЛО.put(ключ, сейчас);
    }

    private static void чистить(long сейчас) {
        Iterator<Map.Entry<String, Long>> и = БЫЛО.entrySet().iterator();
        while (и.hasNext()) {
            if (сейчас - и.next().getValue() > 12000L) {
                и.remove();
            }
        }
    }
}
