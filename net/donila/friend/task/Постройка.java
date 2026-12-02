package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.block.BlockState;

public final class Постройка {
    static final int ПОМНИТ = 512;
    private final List<BlockPos> блоки = new ArrayList<>();

    public Постройка() {
    }

    public void положил(BlockPos где) {
        this.блоки.remove(где);
        this.блоки.add(где.toImmutable());

        while (this.блоки.size() > 512) {
            this.блоки.remove(0);
        }
    }

    public List<BlockPos> блоки() {
        return Collections.unmodifiableList(this.блоки);
    }

    void забыть(BlockPos где) {
        this.блоки.remove(где);
    }

    static boolean стоит(World мир, BlockPos где) {
        BlockState s = мир.getBlockState(где);
        return s.isOf(Blocks.field_10445) || s.isOf(Blocks.field_10566);
    }

    public void save(NbtCompound tag) {
        long[] всё = new long[this.блоки.size()];

        for (int i = 0; i < всё.length; i++) {
            всё[i] = this.блоки.get(i).asLong();
        }

        tag.putLongArray("Постройка", всё);
    }

    public void load(NbtCompound tag) {
        this.блоки.clear();

        for (long где : tag.getLongArray("Постройка")) {
            this.блоки.add(BlockPos.fromLong(где));
        }
    }
}
