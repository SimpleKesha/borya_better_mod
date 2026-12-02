package net.donila.friend.owner;

import java.util.Locale;

/** Разбор цвета ошейника: по-русски, по-английски, RGB и #RRGGBB. */
public final class Цвета {
    private Цвета() {
    }

    /**
     * @return цвет 0xRRGGBB или null, если строку не поняли.
     */
    public static Integer разобрать(String сырое) {
        if (сырое == null) {
            return null;
        }

        String с = сырое.trim().toLowerCase(Locale.ROOT);
        if (с.isEmpty()) {
            return null;
        }

        Integer именем = поИмени(с);
        if (именем != null) {
            return именем;
        }

        if (с.startsWith("#")) {
            return шестнадцать(с.substring(1));
        }

        if (с.startsWith("0x")) {
            return шестнадцать(с.substring(2));
        }

        String[] части = с.split("[,;\\s]+");
        if (части.length == 3) {
            try {
                int r = Integer.parseInt(части[0]);
                int g = Integer.parseInt(части[1]);
                int b = Integer.parseInt(части[2]);
                if (вГраницах(r) && вГраницах(g) && вГраницах(b)) {
                    return r << 16 | g << 8 | b;
                }
            } catch (NumberFormatException ошибка) {
                return null;
            }
        }

        if (части.length == 1) {
            try {
                long число = Long.parseLong(части[0]);
                if (число >= 0L && число <= 0xFFFFFFL) {
                    return (int)число;
                }
            } catch (NumberFormatException ошибка) {
                return null;
            }
        }

        return null;
    }

    public static String вКод(int цвет) {
        return String.format("#%06X", цвет & 0xFFFFFF);
    }

    public static int красный(int цвет) {
        return цвет >> 16 & 0xFF;
    }

    public static int зелёный(int цвет) {
        return цвет >> 8 & 0xFF;
    }

    public static int синий(int цвет) {
        return цвет & 0xFF;
    }

    private static Integer шестнадцать(String строка) {
        if (строка.length() != 3 && строка.length() != 6) {
            return null;
        }

        try {
            if (строка.length() == 3) {
                int r = Integer.parseInt(строка.substring(0, 1), 16);
                int g = Integer.parseInt(строка.substring(1, 2), 16);
                int b = Integer.parseInt(строка.substring(2, 3), 16);
                return (r * 17) << 16 | (g * 17) << 8 | b * 17;
            }

            return Integer.parseInt(строка, 16) & 0xFFFFFF;
        } catch (NumberFormatException ошибка) {
            return null;
        }
    }

    private static boolean вГраницах(int число) {
        return число >= 0 && число <= 255;
    }

    private static Integer поИмени(String с) {
        return switch (с) {
            case "красный", "красная", "красное", "red" -> 0xFF3B30;
            case "оранжевый", "оранжевая", "orange" -> 0xFF9500;
            case "жёлтый", "желтый", "жёлтая", "желтая", "yellow" -> 0xFFE14D;
            case "зелёный", "зеленый", "зелёная", "зеленая", "green" -> 0x34C759;
            case "лаймовый", "лайм", "lime" -> 0x7CFC00;
            case "голубой", "cyan" -> 0x32D7E8;
            case "бирюзовый", "turquoise" -> 0x40E0D0;
            case "синий", "синяя", "blue" -> 0x2F6BFF;
            case "фиолетовый", "фиолетовая", "purple" -> 0x9B5CFF;
            case "розовый", "розовая", "pink" -> 0xFF6FB5;
            case "малиновый", "crimson" -> 0xD7264A;
            case "белый", "белая", "white" -> 0xFFFFFF;
            case "чёрный", "черный", "чёрная", "черная", "black" -> 0x1C1C1C;
            case "серый", "серая", "gray", "grey" -> 0x8A8F98;
            case "коричневый", "brown" -> 0x8B5A2B;
            case "золотой", "gold" -> 0xFFD700;
            case "серебряный", "silver" -> 0xC0C0C0;
            default -> null;
        };
    }
}
