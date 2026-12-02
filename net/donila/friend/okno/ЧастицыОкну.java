package net.donila.friend.okno;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ЧастицыОкну {
    static final double У_БОРИ = 30.0;
    static final double ИГРА_ЧАСТИЦЫ = 32.0;
    static final double ИГРА_СОБЫТИЯ = 64.0;

    private ЧастицыОкну() {
    }

    public static <T extends ParticleEffect> void частицы(
        ServerWorld мир, T что, double x, double y, double z, int сколько, double dx, double dy, double dz, double скорость
    ) {
        for (ServerPlayerEntity игрок : мир.getPlayers()) {
            if (смотрит(игрок, мир, x, y, z, 32.0)) {
                игрок.networkHandler.sendPacket(new ParticleS2CPacket(что, true, x, y, z, (float)dx, (float)dy, (float)dz, (float)скорость, сколько));
            }
        }
    }

    public static void событие(ServerWorld мир, int вид, BlockPos где, int данные) {
        for (ServerPlayerEntity игрок : мир.getPlayers()) {
            if (смотрит(игрок, мир, где.getX() + 0.5, где.getY() + 0.5, где.getZ() + 0.5, 64.0)) {
                игрок.networkHandler.sendPacket(new WorldEventS2CPacket(вид, где, данные, false));
            }
        }
    }

    private static boolean смотрит(ServerPlayerEntity игрок, ServerWorld мир, double x, double y, double z, double играШлёт) {
        if (игрок.currentScreenHandler instanceof ОкноБори окно) {
            BoryaEntity var13 = окно.чей();
            if (var13 instanceof BoryaEntity && var13.getWorld() == мир) {
                return var13.squaredDistanceTo(x, y, z) <= 900.0 && игрок.squaredDistanceTo(x, y, z) > играШлёт * играШлёт && МирВокругБори.видноБоре(var13, x, y, z);
            }
        }

        return false;
    }
}
