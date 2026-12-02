package net.donila.friend.client.okno;

import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.donila.friend.okno.ОкноБориМир;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.LightType;
import net.minecraft.world.biome.Biome;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.registry.Registry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.chunk.light.LightingProvider;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.biome.ColorResolver;
import net.minecraft.registry.RegistryKeys;

@Environment(EnvType.CLIENT)
public final class МирКопия implements BlockRenderView {
    public static final МирКопия ОН = new МирКопия();
    private final Long2ObjectOpenHashMap<МирКопия.Кусок> куски = new Long2ObjectOpenHashMap();
    final LongOpenHashSet грязные = new LongOpenHashSet();
    final LongArrayList убранные = new LongArrayList();
    private final Long2IntOpenHashMap верхи = new Long2IntOpenHashMap();
    private int боря = -1;
    private long последнийГде = Long.MIN_VALUE;
    private МирКопия.Кусок последний;

    private МирКопия() {
    }

    static void принять(ОкноБориМир м) {
        MinecraftClient игра = MinecraftClient.getInstance();
        if (игра.world != null && игра.currentScreen instanceof ОкноБориScreen) {
            ОН.взять(м, игра.world.getRegistryManager().get(RegistryKeys.BIOME));
        }
    }

    void взять(ОкноБориМир м, Registry<Biome> места) {
        if (м.боря() != this.боря) {
            this.очистить();
            this.боря = м.боря();
        }

        for (long где : м.убрать()) {
            if (this.куски.remove(где) != null) {
                this.убранные.add(где);
                this.грязные.remove(где);
                this.соседи(где);
            }
        }

        for (ОкноБориМир.Кусок к : м.куски()) {
            ChunkSection секция = new ChunkSection(места);

            try {
                секция.readDataPacket(new PacketByteBuf(Unpooled.wrappedBuffer(к.блоки())));
            } catch (RuntimeException var8) {
                continue;
            }

            this.куски.put(к.где(), new МирКопия.Кусок(секция, слой(к.небо()), слой(к.свет())));
            this.грязные.add(к.где());
            this.соседи(к.где());
        }

        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
        this.верхи.clear();
    }

    private void соседи(long где) {
        for (Direction d : Direction.values()) {
            long сосед = ChunkSectionPos.offset(где, d);
            if (this.куски.containsKey(сосед)) {
                this.грязные.add(сосед);
            }
        }
    }

    private static ChunkNibbleArray слой(byte[] б) {
        return б.length == 2048 ? new ChunkNibbleArray(б) : new ChunkNibbleArray(б.length > 0 ? б[0] & 15 : 0);
    }

    void очистить() {
        this.убранные.addAll(this.куски.keySet());
        this.куски.clear();
        this.грязные.clear();
        this.боря = -1;
        this.верхи.clear();
        this.последнийГде = Long.MIN_VALUE;
        this.последний = null;
    }

    boolean есть(long где) {
        return this.куски.containsKey(где);
    }

    ChunkSection секция(long где) {
        МирКопия.Кусок к = (МирКопия.Кусок)this.куски.get(где);
        return к == null ? null : к.блоки;
    }

    private МирКопия.Кусок кусок(int x, int y, int z) {
        long где = ChunkSectionPos.asLong(x >> 4, y >> 4, z >> 4);
        if (где != this.последнийГде) {
            this.последний = (МирКопия.Кусок)this.куски.get(где);
            this.последнийГде = где;
        }

        return this.последний;
    }

    int верх(int x, int z) {
        long ключ = (long)x << 32 ^ z & 4294967295L;
        if (this.верхи.containsKey(ключ)) {
            return this.верхи.get(ключ);
        } else {
            int sx = x >> 4;
            int sz = z >> 4;
            int низ = Integer.MAX_VALUE;
            int верх = Integer.MIN_VALUE;
            LongIterator ответ = this.куски.keySet().iterator();

            while (ответ.hasNext()) {
                long где = (Long)ответ.next();
                if (ChunkSectionPos.unpackX(где) == sx && ChunkSectionPos.unpackZ(где) == sz) {
                    низ = Math.min(низ, ChunkSectionPos.unpackY(где));
                    верх = Math.max(верх, ChunkSectionPos.unpackY(где));
                }
            }

            int ответx = низ == Integer.MAX_VALUE ? Integer.MIN_VALUE : низ << 4;

            label51:
            for (int sy = верх; sy >= низ && низ != Integer.MAX_VALUE; sy--) {
                МирКопия.Кусок к = (МирКопия.Кусок)this.куски.get(ChunkSectionPos.asLong(sx, sy, sz));
                if (к != null) {
                    for (int ly = 15; ly >= 0; ly--) {
                        BlockState блок = к.блоки.getBlockState(x & 15, ly, z & 15);
                        if (блок.blocksMovement() || !блок.getFluidState().isEmpty()) {
                            ответx = (sy << 4) + ly + 1;
                            break label51;
                        }
                    }
                }
            }

            this.верхи.put(ключ, ответx);
            return ответx;
        }
    }

    Biome место(int x, int y, int z) {
        МирКопия.Кусок к = this.кусок(x, y, z);
        return к == null ? null : (Biome)к.блоки.getBiome((x & 15) >> 2, (y & 15) >> 2, (z & 15) >> 2).comp_349();
    }

    public boolean есть(BlockPos p) {
        return this.кусок(p.getX(), p.getY(), p.getZ()) != null;
    }

    public BlockState getBlockState(BlockPos p) {
        МирКопия.Кусок к = this.кусок(p.getX(), p.getY(), p.getZ());
        return к == null ? Blocks.field_10124.getDefaultState() : к.блоки.getBlockState(p.getX() & 15, p.getY() & 15, p.getZ() & 15);
    }

    public FluidState getFluidState(BlockPos p) {
        return this.getBlockState(p).getFluidState();
    }

    public BlockEntity getBlockEntity(BlockPos p) {
        return null;
    }

    public int getHeight() {
        return 4096;
    }

    public int getBottomY() {
        return -2048;
    }

    public float getBrightness(Direction d, boolean тень) {
        if (!тень) {
            return 1.0F;
        } else {
            return switch (d) {
                case field_11033 -> 0.5F;
                case field_11036 -> 1.0F;
                case field_11043, field_11035 -> 0.8F;
                case field_11039, field_11034 -> 0.6F;
                default -> throw new MatchException(null, null);
            };
        }
    }

    public LightingProvider getLightingProvider() {
        MinecraftClient игра = MinecraftClient.getInstance();
        return игра.world != null ? игра.world.getLightingProvider() : null;
    }

    public int getLightLevel(LightType слой, BlockPos p) {
        МирКопия.Кусок к = this.кусок(p.getX(), p.getY(), p.getZ());
        if (к == null) {
            return слой == LightType.field_9284 ? 15 : 0;
        } else {
            return (слой == LightType.field_9284 ? к.небо : к.свет).get(p.getX() & 15, p.getY() & 15, p.getZ() & 15);
        }
    }

    public int getBaseLightLevel(BlockPos p, int темнее) {
        return Math.max(this.getLightLevel(LightType.field_9282, p), this.getLightLevel(LightType.field_9284, p) - темнее);
    }

    public int getColor(BlockPos p, ColorResolver цвет) {
        int r = 0;
        int g = 0;
        int b = 0;
        int n = 0;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                Biome место = this.место(p.getX() + dx, p.getY(), p.getZ() + dz);
                if (место != null) {
                    int c = цвет.getColor(место, p.getX() + dx, p.getZ() + dz);
                    r += c >> 16 & 0xFF;
                    g += c >> 8 & 0xFF;
                    b += c & 0xFF;
                    n++;
                }
            }
        }

        return n == 0 ? 16777215 : r / n << 16 | g / n << 8 | b / n;
    }

    @Environment(EnvType.CLIENT)
    private record Кусок(ChunkSection блоки, ChunkNibbleArray небо, ChunkNibbleArray свет) {
    }
}
