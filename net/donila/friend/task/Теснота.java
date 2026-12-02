package net.donila.friend.task;

import net.donila.friend.diary.Where;
import net.donila.friend.move.Terrain;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.block.PointedDripstoneBlock;

public final class Теснота {
    static final int ПРОХОДОВ = 3;
    static final int ПОТОЛОК = 4;
    static final int СТАЛАКТИТ_ВЫШЕ = 12;

    private Теснота() {
    }

    public static boolean узко(World мир, BlockPos ноги) {
        int проходов = 0;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx != 0 || dz != 0) {
                    BlockPos к = ноги.method_10069(dx, 0, dz);
                    if (Terrain.passable(мир, к) && Terrain.passable(мир, к.up())) {
                        if (++проходов > 3) {
                            return false;
                        }
                    }
                }
            }
        }

        for (int h = 2; h <= 4; h++) {
            if (!Terrain.passable(мир, ноги.up(h))) {
                return true;
            }
        }

        return false;
    }

    public static boolean подСталактитом(World мир, BlockPos ноги) {
        for (int h = 2; h <= 12; h++) {
            BlockState что = мир.getBlockState(ноги.up(h));
            if (!что.isAir()) {
                return что.isOf(Blocks.field_28048) && что.get(PointedDripstoneBlock.VERTICAL_DIRECTION) == Direction.field_11033;
            }
        }

        return false;
    }

    public static boolean подЗемлёй(World мир, BlockPos ноги) {
        return !OpenSkills.шахта() ? false : мир instanceof ServerWorld сервер && Where.подЗемлёй(сервер, ноги);
    }
}
