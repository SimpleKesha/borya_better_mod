package net.donila.friend.client;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.owner.Погладили;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

/**
 * Мост к PatPat без жёсткой зависимости.
 * PatPat помечает поглаженную сущность — ловим это через reflection.
 */
@Environment(EnvType.CLIENT)
public final class PatPatМост {
    private static final Map<Integer, Boolean> БЫЛО = new HashMap<>();
    private static Method метод;
    private static boolean искали;

    private PatPatМост() {
    }

    public static void тик(MinecraftClient игра) {
        if (игра.player == null || игра.world == null) {
            БЫЛО.clear();
            return;
        }

        for (BoryaEntity боря : игра.world.getEntitiesByClass(
            BoryaEntity.class, игра.player.getBoundingBox().expand(16.0), б -> б.isAlive()
        )) {
            boolean сейчас = поглажен(боря);
            Boolean было = БЫЛО.put(боря.getId(), сейчас);
            if (сейчас && (было == null || !было) && ClientPlayNetworking.canSend(Погладили.TYPE)) {
                ClientPlayNetworking.send(new Погладили(боря.getId()));
            }
        }
    }

    private static boolean поглажен(BoryaEntity боря) {
        try {
            if (!искали) {
                искали = true;
                Class<?> тип = Class.forName("net.lopymine.patpat.extension.EntityExtension");
                метод = тип.getMethod("isMarked", net.minecraft.entity.Entity.class);
            }

            return метод != null && (Boolean)метод.invoke(null, боря);
        } catch (Throwable ошибка) {
            return false;
        }
    }
}
