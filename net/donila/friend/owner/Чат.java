package net.donila.friend.owner;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/** Отправка реплик Бори в обычный чат с учётом того, кому он говорит. */
public final class Чат {
    private Чат() {
    }

    public static void сказал(BoryaEntity боря, String текст) {
        if (боря == null || текст == null || текст.isBlank() || боря.getWorld().isClient) {
            return;
        }

        if (!(боря.getWorld() instanceof ServerWorld мир)) {
            return;
        }

        MinecraftServer сервер = мир.getServer();
        if (сервер == null) {
            return;
        }

        String строка = боря.getName().getString() + ": " + текст.trim();
        Text сообщение = Text.literal(строка);
        Владение владение = боря.владение();

        for (ServerPlayerEntity игрок : сервер.getPlayerManager().getPlayerList()) {
            if (владение.слышит(игрок)) {
                игрок.sendMessage(сообщение, false);
            }
        }
    }
}
