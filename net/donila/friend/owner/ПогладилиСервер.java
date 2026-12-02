package net.donila.friend.owner;

import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

/** Приём «меня погладили» и реакция Бори. */
public final class ПогладилиСервер {
    private ПогладилиСервер() {
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(Погладили.TYPE, Погладили.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(
            Погладили.TYPE,
            (пакет, context) -> context.server().execute(() -> {
                ServerPlayerEntity игрок = context.player();
                if (игрок.getServerWorld().getEntityById(пакет.кто()) instanceof BoryaEntity боря
                    && боря.владение().можетУправлять(игрок)) {
                    боря.погладили();
                }
            })
        );
    }
}
