package net.donila.friend.entity;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.donila.friend.McFriend;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * Имена Бори. Список лежит в config/mcfriend/names.json и читается на лету:
 * файл можно менять прямо во время игры, новые имена подхватятся сами.
 */
public final class Имена {
    private static final Object ЗАМОК = new Object();
    private static final long ПРОВЕРЯТЬ_МС = 2000L;
    private static final List<String> ПО_УМОЛЧАНИЮ = List.of(
        "Боря",
        "Кеша",
        "Рыжик",
        "Шмыг",
        "Пух",
        "Бублик",
        "Клякса",
        "Тюбик",
        "Гром",
        "Пиксель",
        "Чижик",
        "Барсик",
        "Мурзик",
        "Фунтик",
        "Шуруп",
        "Гвоздик",
        "Пельмень",
        "Вафля",
        "Кактус",
        "Гремлин",
        "Байт",
        "Крош",
        "Нюх",
        "Хрум",
        "Зяблик",
        "Спам",
        "Торч",
        "Дымок",
        "Кубик",
        "Лютик"
    );

    private static final List<String> СТАРЫЕ_ИМЕНА = List.of(
        "Гоша", "Тоша", "Миша", "Паша", "Саша", "Лёша", "Сеня", "Женя",
        "Витя", "Петя", "Вася", "Дима", "Коля", "Слава", "Толя", "Юра", "Стёпа", "Федя"
    );

    private static volatile List<String> имена = ПО_УМОЛЧАНИЮ;
    private static volatile long проверено = -1L;
    private static volatile long изменён = -1L;

    private Имена() {
    }

    public static Path файл() {
        return FabricLoader.getInstance().getConfigDir().resolve("mcfriend").resolve("names.json");
    }

    /**
     * Вызывается раз в секунду из BoryaEntity. Даёт безымянной Боре свободное имя,
     * а если два Бори назвались одинаково — оставляет имя только одному.
     */
    public static void обеспечить(BoryaEntity who) {
        if (who.getWorld().isClient || !who.isAlive() || !(who.getWorld() instanceof ServerWorld мир)) {
            return;
        }

        MinecraftServer сервер = мир.getServer();
        if (сервер == null) {
            return;
        }

        String уже = своё(who);
        if (уже != null && !уже.isEmpty() && !старое(уже)) {
            return;
        }

        List<BoryaEntity> все = new ArrayList<>();
        for (ServerWorld другойМир : сервер.getWorlds()) {
            все.addAll(другойМир.getEntitiesByType(ModEntities.BORYA, LivingEntity::isAlive));
        }

        synchronized (ЗАМОК) {
            обновить();
            String своё = своё(who);
            if (своё != null && !своё.isEmpty() && !повтор(who, все, своё) && !старое(своё)) {
                return;
            }

            if (своё == null || своё.isEmpty()) {
                for (BoryaEntity другой : все) {
                    String чужое = своё(другой);
                    if (другой != who && (чужое == null || чужое.isEmpty()) && другой.age > who.age) {
                        return;
                    }
                }
            }

            Set<String> занятые = new HashSet<>();
            for (BoryaEntity другой : все) {
                if (другой == who) {
                    continue;
                }

                String имя = своё(другой);
                if (имя != null && !имя.isEmpty()) {
                    занятые.add(имя.toLowerCase(Locale.ROOT));
                }
            }

            String имя = свободное(занятые);
            who.setCustomName(Text.literal(имя));
            who.setCustomNameVisible(true);
            McFriend.LOGGER.info("Боря: имя — {} ({})", имя, who.getBlockPos().toShortString());
        }
    }

    private static String своё(BoryaEntity who) {
        return who.getCustomName() == null ? null : who.getCustomName().getString().trim();
    }

    private static boolean повтор(BoryaEntity who, List<BoryaEntity> все, String имя) {
        for (BoryaEntity другой : все) {
            if (другой == who) {
                continue;
            }

            String чужое = своё(другой);
            if (чужое != null
                && чужое.equalsIgnoreCase(имя)
                && другой.getUuid().compareTo(who.getUuid()) < 0) {
                return true;
            }
        }

        return false;
    }

    private static boolean старое(String имя) {
        return СТАРЫЕ_ИМЕНА.stream().anyMatch(с -> с.equalsIgnoreCase(имя));
    }

    private static String свободное(Set<String> занятые) {
        for (String сырое : имена) {
            String имя = сырое == null ? "" : сырое.trim();
            if (!имя.isEmpty() && !занятые.contains(имя.toLowerCase(Locale.ROOT))) {
                return имя;
            }
        }

        for (int номер = 2; номер < 100000; номер++) {
            String имя = "Боря " + номер;
            if (!занятые.contains(имя.toLowerCase(Locale.ROOT))) {
                return имя;
            }
        }

        return "Боря " + System.nanoTime();
    }

    private static void обновить() {
        long сейчас = System.currentTimeMillis();
        if (проверено >= 0L && сейчас - проверено < ПРОВЕРЯТЬ_МС) {
            return;
        }

        проверено = сейчас;
        Path файл = файл();
        try {
            if (!Files.exists(файл)) {
                Files.createDirectories(файл.getParent());
                записать(файл, ПО_УМОЛЧАНИЮ);
                имена = ПО_УМОЛЧАНИЮ;
                изменён = Files.getLastModifiedTime(файл).toMillis();
                return;
            }

            long метка = Files.getLastModifiedTime(файл).toMillis();
            if (метка == изменён) {
                return;
            }

            List<String> прочитанные = прочитать(Files.readString(файл, StandardCharsets.UTF_8));
            имена = прочитанные.isEmpty() ? ПО_УМОЛЧАНИЮ : List.copyOf(прочитанные);
            изменён = метка;
        } catch (Exception ошибка) {
            McFriend.LOGGER.warn("Боря: не смог прочитать имена из {} — беру стандартные", файл, ошибка);
        }
    }

    private static void записать(Path файл, List<String> список) throws Exception {
        JsonObject корень = new JsonObject();
        корень.addProperty(
            "_подсказка",
            "Имена Бори по порядку. Новый Боря берёт первое свободное имя. Можно добавлять, убирать и менять имена."
        );
        JsonArray массив = new JsonArray();
        for (String имя : список) {
            массив.add(имя);
        }

        корень.add("names", массив);
        String текст = new GsonBuilder().setPrettyPrinting().create().toJson(корень);
        Files.writeString(файл, текст, StandardCharsets.UTF_8);
    }

    private static List<String> прочитать(String текст) {
        try {
            JsonElement корень = JsonParser.parseString(текст);
            JsonArray массив = null;
            if (корень.isJsonArray()) {
                массив = корень.getAsJsonArray();
            } else if (корень.isJsonObject()) {
                JsonObject объект = корень.getAsJsonObject();
                if (объект.has("names") && объект.get("names").isJsonArray()) {
                    массив = объект.getAsJsonArray("names");
                }
            }

            if (массив == null) {
                return List.of();
            }

            List<String> список = new ArrayList<>();
            for (JsonElement элемент : массив) {
                if (элемент.isJsonPrimitive()) {
                    String имя = элемент.getAsString().trim();
                    if (!имя.isEmpty() && !содержит(список, имя) && !старое(имя)) {
                        список.add(имя);
                    }
                }
            }

            return список;
        } catch (Exception неJson) {
            String начало = текст.stripLeading();
            if (начало.startsWith("{") || начало.startsWith("[")) {
                return List.of();
            }

            List<String> список = new ArrayList<>();
            for (String строка : текст.split("\\R")) {
                String имя = строка.trim();
                if (!имя.isEmpty() && !имя.startsWith("#") && !содержит(список, имя) && !старое(имя)) {
                    список.add(имя);
                }
            }

            return список;
        }
    }

    private static boolean содержит(List<String> список, String имя) {
        for (String было : список) {
            if (было.equalsIgnoreCase(имя)) {
                return true;
            }
        }

        return false;
    }
}
