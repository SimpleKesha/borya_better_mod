package net.donila.friend.talk;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.owner.Чат;
import net.donila.friend.task.Gaze;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/**
 * Живые мелочи и редкие события Бори:
 * красивый зверь, драка зверей, оружие у хозяина, енот, поглаживания, урон.
 */
public final class Мелочи {
    private static final long ПАУЗА_ОБЫЧНО = 2400L;
    private static final long ПАУЗА_РЕДКО = 24000L;
    private static final long ОРУЖИЕ_ПАУЗА = 36000L;
    private static final long ЕНОТ_ПАУЗА = 24000L;
    private static final Map<String, Long> БЫЛО = new HashMap<>();
    private static final Map<UUID, Long> БЕГСТВО = new HashMap<>();
    private static final Map<UUID, Мелочи.Смотрит> СМОТРИТ = new HashMap<>();

    private static final List<String> УЖАС = List.of(
        "dweller", "horror", "horror_of_face", "face", "scp", "nightmare", "grim", "goatman",
        "wendigo", "skinwalker", "smiler", "slender", "boogeyman", "jeff", "stalker", "watcher",
        "cave_dweller", "man_from_the_fog", "the_man", "entity_303", "her", "mask", "grin",
        "ужас", "лицо", "кошмар", "тень", "наблюдател", "призрак", "монстр", "оно"
    );
    private static final List<String> ОРУЖИЕ_ФРАЗЫ = List.of(
        "С таким оружием ты вроде уверенно держишься. Мне нравится.",
        "Ого, это уже не палка. С ним ты опасен.",
        "Хорошая штука. Главное — не по мне.",
        "Я бы с таким тоже пошёл в лес.",
        "Смотрится грозно. Мне одобряется.",
        "Это оружие лучше, чем моя кирка. Немного завидую.",
        "Ты с ним как настоящий воин.",
        "А оно не тяжёлое? Выглядит серьёзно.",
        "С таким можно и на медведя. Почти.",
        "Красивое. И опасное. Идеально.",
        "Только не размахивай у меня перед носом.",
        "Я запомню, что у тебя теперь есть это.",
        "Если что, я прикрою спину. Но лучше без проверок.",
        "С ним ты в моих глазах вырос.",
        "Не хочу оказаться с другой стороны этого.",
        "Хороший выбор. Мне нравится, как блестит.",
        "Теперь я за тебя спокойнее.",
        "Оружие что надо. Только держи крепче.",
        "Я бы такое не поднял. А ты молодец.",
        "Смотри, не потеряй. Вещь хорошая.",
        "Внушительно. Даже мне немного не по себе.",
        "Это уже не просто инструмент, а сила.",
        "С таким и ночью не страшно. Наверное.",
        "Ты явно готов к неприятностям.",
        "Одобряю. Только не направляй на меня.",
        "Хорошая вещь. Береги её.",
        "С ним ты выглядишь увереннее. Мне нравится.",
        "А если оно сломается — у меня есть кирка.",
        "Ого. Это правда твоё?",
        "Даже не знаю, что сказать. Впечатляет."
    );

    private static final List<String> МИЛЫЕ = List.of(
        "cat", "rabbit", "fox", "ocelot", "parrot", "goat", "raccoon", "frog", "axolotl",
        "кот", "кошк", "кролик", "лис", "попугай", "коза", "енот", "жаб", "аксолотль"
    );
    private static final List<String> КРУПНЫЕ = List.of(
        "bear", "deer", "elk", "moose", "tiger", "lion", "cheetah", "boar", "elephant", "rhino",
        "медведь", "олень", "лось", "тигр", "лев", "леопард", "кабан", "слон", "носорог"
    );
    private static final List<String> ДРАКОНЫ = List.of(
        "dragon", "drake", "wyvern", "hydra", "amphithere", "дракон", "виверн", "гидр", "дрейк"
    );
    private static final List<String> МИФ = List.of(
        "gorgon", "fairy", "sprite", "cyclops", "troll", "hippogryph", "hippogriff", "sea_serpent",
        "sea serpent", "siren", "myrmex", "death_worm", "death worm", "cockatrice", "stymphalian",
        "горгон", "фея", "циклоп", "тролль", "гиппогриф", "сирена", "морской змей", "мирмекс"
    );
    private static final List<String> ОРУЖИЕ = List.of(
        "sword", "axe", "bow", "crossbow", "trident", "gun", "pistol", "rifle", "shotgun",
        "меч", "топор", "лук", "арбалет", "трезубец", "ружь", "пистолет", "винтовк"
    );

    private Мелочи() {
    }

    public static void tick(BoryaEntity who) {
        if (who.getWorld().isClient || who.погиб() || who.isSleeping() || who.вОбмороке() || who.age < 100) {
            return;
        }

        if (смотритОбработать(who, who.getWorld().getTime())) {
            return;
        }

        // длинный взгляд в Борю
        if (who.age % 100 == 0) {
            if (можно(who, "взгляд", ПАУЗА_РЕДКО) && who.getRandom().nextFloat() < 0.25F) {
                Чат.сказал(who, "Чего смотришь? Говори уже.");
            }
        }

        // звери рядом
        if (who.age % 60 == 0) {
            звери(who);
        }

        if (who.age % 100 == 0) {
            гиганты(who);
        }

        if (who.age % 100 == 0) {
            оружие(who);
        }

        if (who.age % 200 == 0) {
            Беседы.tick(who);
        }

        if (who.age % 20 == 0) {
            ужас(who);
            UUID ключ = who.getUuid();
            Long до = БЕГСТВО.get(ключ);
            if (до != null && who.getWorld().getTime() >= до) {
                БЕГСТВО.remove(ключ);
                who.бежитОтЗлого(false);
            }
        }
    }

    private static void ужас(BoryaEntity who) {
        if (!(who.getWorld() instanceof net.minecraft.server.world.ServerWorld)) {
            return;
        }

        LivingEntity страшный = null;
        double ближе = 24.0 * 24.0;

        for (LivingEntity существо : who.getWorld().getEntitiesByClass(LivingEntity.class, who.getBoundingBox().expand(24.0), ж -> ж.isAlive())) {
            if (существо == who) {
                continue;
            }

            String имя = существо.getName().getString().toLowerCase(Locale.ROOT);
            String вид = существо.getType().getTranslationKey().toLowerCase(Locale.ROOT);
            String всё = имя + " " + вид;

            for (String слово : УЖАС) {
                if (всё.contains(слово)) {
                    double д = who.squaredDistanceTo(существо);
                    if (д < ближе) {
                        ближе = д;
                        страшный = существо;
                    }
                    break;
                }
            }
        }

        if (страшный == null) {
            return;
        }

        if (можно(who, "ужас", 1200L)) {
            сказатьПосле(who, страшный, who.getRandom().nextBoolean() ? "Что это...? Оно смотрит на меня." : "Ты это видишь?! Надо уходить.");
            who.бежитОтЗлого(true);
            БЕГСТВО.put(who.getUuid(), who.getWorld().getTime() + 200L);
            who.hurry(true);
            double dx = who.getX() - страшный.getX();
            double dz = who.getZ() - страшный.getZ();
            double длина = Math.max(0.1, Math.hypot(dx, dz));
            who.sendTo(who.getBlockPos().add((int)Math.round(dx / длина * 8.0), 0, (int)Math.round(dz / длина * 8.0)));
        }
    }

    private static void звери(BoryaEntity who) {
        var мир = who.getWorld();
        var рядом = мир.getEntitiesByClass(
            net.minecraft.entity.passive.PassiveEntity.class,
            who.getBoundingBox().expand(12.0),
            ж -> ж.isAlive()
        );
        if (рядом.isEmpty()) {
            return;
        }

        for (var зверь : рядом) {
            String имя = зверь.getName().getString().toLowerCase(Locale.ROOT);
            String вид = зверь.getType().getTranslationKey().toLowerCase(Locale.ROOT);
            String всё = имя + " " + вид;

            if (енот(всё)) {
                if (можно(who, "енот", ЕНОТ_ПАУЗА)) {
                    сказатьПосле(who, зверь, "Енот! Можно его покормить?");
                }
                return;
            }

            if (крупное(всё)) {
                if (можно(who, "крупный", ПАУЗА_РЕДКО)) {
                    сказатьПосле(who, зверь, "Ого, какой зверь серьёзный. Держусь поближе к тебе.");
                }
                return;
            }

            if (милое(всё) && можно(who, "милый", ПАУЗА_ОБЫЧНО)) {
                сказатьПосле(who, зверь, "Смотри, какой хорошенький!");
                return;
            }
        }
    }

    private static void гиганты(BoryaEntity who) {
        for (LivingEntity существо : who.getWorld().getEntitiesByClass(LivingEntity.class, who.getBoundingBox().expand(20.0), ж -> ж.isAlive())) {
            if (существо == who) {
                continue;
            }

            String имя = существо.getName().getString().toLowerCase(Locale.ROOT);
            String вид = существо.getType().getTranslationKey().toLowerCase(Locale.ROOT);
            String всё = имя + " " + вид;

            if (вСписке(всё, ДРАКОНЫ)) {
                if (можно(who, "дракон", ПАУЗА_РЕДКО)) {
                    String[] фразы = {
                        "Дракон... Настоящий дракон. Я стараюсь не шевелиться.",
                        "Он огромный. Ты видел его крылья?",
                        "Если он посмотрит в нашу сторону — я первый спрячусь.",
                        "Я слышал, драконы чувствуют страх. Надеюсь, я не пахну страхом.",
                        "Это же дракон! А мы всё ещё живы. Пока что.",
                        "Не хочу его злить. Давай отойдём... очень медленно."
                    };
                    сказатьПосле(who, существо, фразы[who.getRandom().nextInt(фразы.length)]);
                }
                return;
            }

            if (вСписке(всё, МИФ)) {
                if (можно(who, "миф", ПАУЗА_РЕДКО)) {
                    String[] фразы = {
                        "Это же... оно из сказок. И оно здесь.",
                        "Я не уверен, что хочу это видеть.",
                        "Такое в легендах описывают. Легенды врут?",
                        "Смотри, какое странное существо. Не подходим.",
                        "У меня от него мурашки. И не только у меня.",
                        "Кажется, нам лучше не привлекать его внимание."
                    };
                    сказатьПосле(who, существо, фразы[who.getRandom().nextInt(фразы.length)]);
                }
                return;
            }
        }
    }

    private static boolean вСписке(String всё, List<String> слова) {
        for (String слово : слова) {
            if (всё.contains(слово)) {
                return true;
            }
        }

        return false;
    }

    public static void бросок(BoryaEntity who) {
        if (!можно(who, "бросок", ПАУЗА_ОБЫЧНО)) {
            return;
        }

        // тихо: чаще всего Боря просто переживает мимо
        String[] фразы = {"Эх, не попал.", "Мимо, ну ладно.", "Почти! Ещё разок.", "А хотелось..."};
        Чат.сказал(who, фразы[who.getRandom().nextInt(фразы.length)]);
    }

    public static void бросокОпасно(BoryaEntity who) {
        if (!можно(who, "бросок", ПАУЗА_ОБЫЧНО)) {
            return;
        }

        Чат.сказал(who, who.getRandom().nextBoolean() ? "Чуть не в голову себе!" : "Так, аккуратнее с этим.");
    }

    public static void поранился(BoryaEntity who) {
        if (!можно(who, "ушибся", ПАУЗА_ОБЫЧНО)) {
            return;
        }

        Чат.сказал(who, who.getRandom().nextBoolean() ? "Ой! Колючка!" : "Ай, кто это сделал?");
    }

    public static void погладили(BoryaEntity who) {
        if (!можно(who, "погладили", ПАУЗА_ОБЫЧНО)) {
            return;
        }

        String[] фразы = {"Мурр.", "Ещё, если можно.", "Я и не против.", "Спасибо... приятно."};
        Чат.сказал(who, фразы[who.getRandom().nextInt(фразы.length)]);
    }

    public static void отказЕноту(BoryaEntity who) {
        if (!можно(who, "отказ", ПАУЗА_ОБЫЧНО)) {
            return;
        }

        Чат.сказал(who, who.getRandom().nextBoolean() ? "Ну и ладно, он не голодный." : "Ладно, не буду его кормить.");
    }

    public static void взялиИзМешка(BoryaEntity who) {
        if (!можно(who, "мешок_взяли", 400L)) {
            return;
        }

        Чат.сказал(who, who.getRandom().nextBoolean() ? "Эй, это моё... ну ладно, бери." : "Забираешь? Ладно, мне не жалко.");
    }

    public static void положилиВМешок(BoryaEntity who) {
        if (!можно(who, "мешок_положили", 400L)) {
            return;
        }

        Чат.сказал(who, who.getRandom().nextBoolean() ? "О, спасибо! Полезная штука." : "Спасибо, пригодится.");
    }

    public static void лодкаПоСуше(BoryaEntity who) {
        if (!можно(who, "лодка_суша", 1200L)) {
            return;
        }

        net.minecraft.server.network.ServerPlayerEntity хозяин = who.владение().хозяин() == null
            ? null
            : who.getWorld().getServer().getPlayerManager().getPlayer(who.владение().хозяин());
        if (хозяин == null) {
            return;
        }

        сказатьПосле(
            who,
            хозяин,
            who.getRandom().nextBoolean()
                ? "Ты катаешься на лодке по земле? Уважаю упорство."
                : "Лодка на суше... Я, конечно, тоже так умею, но зачем?"
        );
    }

    public static void неПоСилам(BoryaEntity who, boolean оружие) {
        Чат.сказал(
            who,
            оружие
                ? (who.getRandom().nextBoolean() ? "Мне рано таким пользоваться. Забери, пока не натворил дел." : "Это оружие не по моим навыкам. Я его трогать не буду.")
                : "Эта кирка мне пока не по зубам. Забери её."
        );
    }

    /** Оценивает оружие в руках хозяина. */
    public static void оружие(BoryaEntity who) {
        if (who.getWorld().isClient || who.age % 100 != 0) {
            return;
        }

        var хозяин = who.владение().хозяин() == null
            ? null
            : who.getWorld().getServer().getPlayerManager().getPlayer(who.владение().хозяин());
        if (хозяин == null || хозяин.distanceTo(who) > 12.0) {
            return;
        }

        ItemStack рука = хозяин.getMainHandStack();
        if (рука.isEmpty() || !Это(рука)) {
            return;
        }

        if (!можно(who, "оружие:" + рука.getItem().getTranslationKey(), 6000L)) {
            return;
        }

        сказатьПосле(who, хозяин, ОРУЖИЕ_ФРАЗЫ.get(who.getRandom().nextInt(ОРУЖИЕ_ФРАЗЫ.size())));
    }

    private static boolean Это(ItemStack s) {
        String имя = s.getName().getString().toLowerCase(Locale.ROOT);
        String вид = s.getItem().getTranslationKey().toLowerCase(Locale.ROOT);
        String всё = имя + " " + вид;

        for (String слово : ОРУЖИЕ) {
            if (всё.contains(слово)) {
                return true;
            }
        }

        return false;
    }

    private static boolean милое(String всё) {
        for (String слово : МИЛЫЕ) {
            if (всё.contains(слово)) {
                return true;
            }
        }

        return false;
    }

    private static boolean крупное(String всё) {
        for (String слово : КРУПНЫЕ) {
            if (всё.contains(слово)) {
                return true;
            }
        }

        return false;
    }

    private static boolean енот(String всё) {
        return всё.contains("raccoon") || всё.contains("енот");
    }

    private static boolean можно(BoryaEntity who, String ключ, long пауза) {
        if (!ОбщийГолос.можно(ключ + ":" + who.владение().хозяин(), who.getWorld().getTime(), пауза)) {
            return false;
        }

        ОбщийГолос.занял(ключ + ":" + who.владение().хозяин(), who.getWorld().getTime());
        return true;
    }

    private static boolean смотритОбработать(BoryaEntity who, long сейчас) {
        Мелочи.Смотрит с = СМОТРИТ.get(who.getUuid());
        if (с == null) {
            return false;
        }

        who.stop();
        if (с.цель() != null && с.цель().isAlive()) {
            Gaze.глазами(who, с.цель());
            who.eyes().смотреть(с.цель());
        }

        if (сейчас < с.до()) {
            return true;
        }

        СМОТРИТ.remove(who.getUuid());
        Чат.сказал(who, с.текст());
        return true;
    }

    private static void сказатьПосле(BoryaEntity who, Entity цель, String текст) {
        if (СМОТРИТ.containsKey(who.getUuid())) {
            return;
        }

        who.stop();
        if (цель != null && цель.isAlive()) {
            Gaze.глазами(who, цель);
            who.eyes().смотреть(цель);
        }

        СМОТРИТ.put(who.getUuid(), new Мелочи.Смотрит(цель, текст, who.getWorld().getTime() + 50L));
    }

    private record Смотрит(Entity цель, String текст, long до) {
    }
}
