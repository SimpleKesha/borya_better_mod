package net.donila.friend.owner;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.okno.ОкноБориСервер;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Приём выбранного цвета ошейника и раздача его всем Борям игрока. */
public final class ОшейникСервер {
    private ОшейникСервер() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(Ошейник.TYPE, Ошейник.CODEC);
        PayloadTypeRegistry.playS2C().register(ОшейникМеню.TYPE, ОшейникМеню.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
            Ошейник.TYPE,
            (выбор, context) -> context.server().execute(() -> задать(context.player(), выбор.цвет()))
        );
    }

    /** Показывает меню только если игрок ещё не выбирал цвет в этом мире. */
    public static void показатьМеню(ServerPlayerEntity игрок) {
        показатьМеню(игрок, !НастройкиХозяина.выбран(игрок.getUuid()));
    }

    public static void показатьМеню(ServerPlayerEntity игрок, boolean нужно) {
        if (ServerPlayNetworking.canSend(игрок, ОшейникМеню.TYPE)) {
            ServerPlayNetworking.send(игрок, new ОшейникМеню(нужно));
        }
    }

    public static void задать(ServerPlayerEntity игрок, int цвет) {
        int чистый = цвет & 0xFFFFFF;
        НастройкиХозяина.задатьЦвет(игрок.getUuid(), чистый);
        int сколько = 0;

        for (BoryaEntity боря : ОкноБориСервер.всеБори(игрок.server)) {
            if (боря.владение().хозяин(игрок)) {
                боря.цветОшейника(чистый);
                сколько++;
            }
        }

        игрок.sendMessage(
            Text.literal("Ошейник Бори: " + Цвета.вКод(чистый) + (сколько == 0 ? " (Борь пока нет)" : " — обновлено у " + сколько)),
            true
        );
    }
}
