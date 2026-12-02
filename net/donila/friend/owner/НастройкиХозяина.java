package net.donila.friend.owner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.Load;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentState.Type;
import net.minecraft.world.World;

/**
 * Помнит выбранный игроком цвет ошейника, чтобы все его новые Бори
 * рождались уже с нужным ошейником.
 */
public final class НастройкиХозяина extends PersistentState {
    private static final String ИМЯ = "mcfriend_owner_settings";
    private static final Type<НастройкиХозяина> FACTORY = new Type<>(НастройкиХозяина::new, НастройкиХозяина::load, null);
    private static volatile НастройкиХозяина сейчас = new НастройкиХозяина();

    private final Map<UUID, Integer> цвета = new HashMap<>();
    private final Set<UUID> выбрали = new HashSet<>();

    private НастройкиХозяина() {
    }

    public static void register() {
        ServerWorldEvents.LOAD.register((Load)(сервер, мир) -> {
            if (мир.getRegistryKey() == World.OVERWORLD) {
                сейчас = (НастройкиХозяина)мир.getPersistentStateManager().getOrCreate(FACTORY, ИМЯ);
            }
        });
    }

    public static НастройкиХозяина get() {
        return сейчас;
    }

    public static int цвет(UUID кто) {
        if (кто == null) {
            return Владение.ЦВЕТ_ПО_УМОЛЧАНИЮ;
        }

        return сейчас.цвета.getOrDefault(кто, Владение.ЦВЕТ_ПО_УМОЛЧАНИЮ);
    }

    public static void задатьЦвет(UUID кто, int цвет) {
        if (кто != null) {
            сейчас.цвета.put(кто, цвет & 0xFFFFFF);
            сейчас.выбрали.add(кто);
            сейчас.markDirty();
        }
    }

    public static boolean выбран(UUID кто) {
        return кто != null && сейчас.выбрали.contains(кто);
    }

    public static void отметитьВыбор(UUID кто) {
        if (кто != null) {
            сейчас.выбрали.add(кто);
            сейчас.markDirty();
        }
    }

    private static НастройкиХозяина load(NbtCompound tag, WrapperLookup реестры) {
        НастройкиХозяина п = new НастройкиХозяина();
        NbtCompound цвета = tag.getCompound("Цвета");

        for (String ключ : цвета.getKeys()) {
            try {
                п.цвета.put(UUID.fromString(ключ), цвета.getInt(ключ) & 0xFFFFFF);
            } catch (IllegalArgumentException ошибка) {
                // битый ключ — просто пропускаем
            }
        }

        NbtCompound выбрали = tag.getCompound("Выбрали");
        for (String ключ : выбрали.getKeys()) {
            try {
                if (выбрали.getBoolean(ключ)) {
                    п.выбрали.add(UUID.fromString(ключ));
                }
            } catch (IllegalArgumentException ошибка) {
                // битый ключ — пропускаем
            }
        }

        return п;
    }

    public NbtCompound writeNbt(NbtCompound tag, WrapperLookup реестры) {
        NbtCompound цвета = new NbtCompound();

        for (Map.Entry<UUID, Integer> один : this.цвета.entrySet()) {
            цвета.putInt(один.getKey().toString(), один.getValue());
        }

        tag.put("Цвета", цвета);
        NbtCompound выбрали = new NbtCompound();

        for (UUID кто : this.выбрали) {
            выбрали.putBoolean(кто.toString(), true);
        }

        tag.put("Выбрали", выбрали);
        return tag;
    }

    /** На всякий случай: сервер остановлен — забываем состояние. */
    public static void forget() {
        сейчас = new НастройкиХозяина();
    }

    static void мирЗагружен(ServerWorld мир) {
        if (мир.getRegistryKey() == World.OVERWORLD) {
            сейчас = (НастройкиХозяина)мир.getPersistentStateManager().getOrCreate(FACTORY, ИМЯ);
        }
    }
}
