package net.donila.friend.owner;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

/**
 * Кому принадлежит Боря, кто им может командовать, кого он считает врагом
 * и кому он говорит в чат.
 *
 * Всё это лежит прямо в сущности Бори, поэтому переживает перезапуск мира.
 */
public final class Владение {
    public static final int ЦВЕТ_ПО_УМОЛЧАНИЮ = 0xC8641E;

    public enum Чат {
        ХОЗЯИН,
        ИЗБРАННЫЕ,
        ВСЕ
    }

    public enum Имена {
        ХОЗЯИН,
        ДРУЗЬЯ,
        ВСЕ
    }

    public enum Атака {
        ВСЕХ,
        ОПАСНОСТЬ,
        УДАРИЛ_ИГРОКА,
        УДАРИЛ_ИГРОКА_ОТВЕТ,
        АГРИТСЯ_НА_ИГРОКА
    }

    private UUID хозяин;
    private String имяХозяина = "";
    private final Set<UUID> управляющие = new LinkedHashSet<>();
    private final Set<UUID> враги = new LinkedHashSet<>();
    private final Set<UUID> слышат = new LinkedHashSet<>();
    private Чат чат = Чат.ХОЗЯИН;
    private Имена именаКому = Имена.ХОЗЯИН;
    private Атака атака = Атака.ВСЕХ;
    private int цвет = ЦВЕТ_ПО_УМОЛЧАНИЮ;
    private long последнийЧат = -1000L;

    public UUID хозяин() {
        return this.хозяин;
    }

    public String имяХозяина() {
        return this.имяХозяина;
    }

    public boolean безХозяина() {
        return this.хозяин == null;
    }

    /** Назначает хозяина, только если Боря ещё ничей. */
    public boolean назначить(PlayerEntity игрок) {
        if (игрок == null) {
            return false;
        }

        if (this.хозяин == null) {
            this.хозяин = игрок.getUuid();
            this.имяХозяина = игрок.getGameProfile().getName();
            return true;
        }

        return false;
    }

    public boolean хозяин(PlayerEntity игрок) {
        return игрок != null && this.хозяин != null && this.хозяин.equals(игрок.getUuid());
    }

    /**
     * Может ли игрок командовать Борей.
     * Бесхозный Боря слушается первого, кто к нему обратился.
     */
    public boolean можетУправлять(PlayerEntity игрок) {
        if (игрок == null || !игрок.isAlive() || игрок.isSpectator()) {
            return false;
        }

        return this.хозяин == null
            || this.хозяин.equals(игрок.getUuid())
            || this.управляющие.contains(игрок.getUuid());
    }

    public boolean управляющий(UUID кто) {
        return кто != null && (кто.equals(this.хозяин) || this.управляющие.contains(кто));
    }

    public Set<UUID> управляющие() {
        return Set.copyOf(this.управляющие);
    }

    public boolean разрешить(PlayerEntity игрок) {
        return игрок != null && this.управляющие.add(игрок.getUuid());
    }

    public boolean запретить(PlayerEntity игрок) {
        return игрок != null && this.управляющие.remove(игрок.getUuid());
    }

    public boolean враг(PlayerEntity игрок) {
        return игрок != null && this.враги.contains(игрок.getUuid());
    }

    public boolean враг(UUID кто) {
        return кто != null && this.враги.contains(кто);
    }

    public Set<UUID> враги() {
        return Set.copyOf(this.враги);
    }

    /** Возвращает true, если после вызова игрок стал врагом. */
    public boolean отметитьВрагом(PlayerEntity игрок) {
        if (игрок == null || this.хозяин(игрок) || this.управляющие.contains(игрок.getUuid())) {
            return false;
        }

        return this.враги.add(игрок.getUuid());
    }

    public boolean простить(PlayerEntity игрок) {
        return игрок != null && this.враги.remove(игрок.getUuid());
    }

    public boolean слышит(PlayerEntity игрок) {
        if (игрок == null) {
            return false;
        }

        UUID кто = игрок.getUuid();
        return switch (this.чат) {
            case ХОЗЯИН -> кто.equals(this.хозяин);
            case ИЗБРАННЫЕ -> кто.equals(this.хозяин) || this.слышат.contains(кто);
            case ВСЕ -> true;
        };
    }

    public boolean добавитьСлушателя(PlayerEntity игрок) {
        return игрок != null && this.слышат.add(игрок.getUuid());
    }

    public boolean убратьСлушателя(PlayerEntity игрок) {
        return игрок != null && this.слышат.remove(игрок.getUuid());
    }

    public Set<UUID> слушатели() {
        return Set.copyOf(this.слышат);
    }

    public Чат чат() {
        return this.чат;
    }

    public void чат(Чат какой) {
        this.чат = какой == null ? Чат.ХОЗЯИН : какой;
    }

    public Имена именаКому() {
        return this.именаКому;
    }

    public void именаКому(Имена кому) {
        this.именаКому = кому == null ? Имена.ХОЗЯИН : кому;
    }

    public Атака атака() {
        return this.атака;
    }

    public void атака(Атака какая) {
        this.атака = какая == null ? Атака.ВСЕХ : какая;
    }

    /** Кто вообще видит имя этого Бори над головой. */
    public boolean видитИмя(java.util.UUID кто) {
        if (кто == null) {
            return false;
        }

        if (кто.equals(this.хозяин)) {
            return true;
        }

        return switch (this.именаКому) {
            case ХОЗЯИН -> false;
            case ДРУЗЬЯ -> this.управляющие.contains(кто);
            case ВСЕ -> true;
        };
    }

    public int цвет() {
        return this.цвет;
    }

    /** Не даёт Боре засыпать чат каждой репликой: не чаще раза в 5 секунд. */
    public boolean пораВЧат(long сейчас) {
        if (сейчас - this.последнийЧат < 100L) {
            return false;
        }

        this.последнийЧат = сейчас;
        return true;
    }

    public void цвет(int цвет) {
        this.цвет = цвет & 0xFFFFFF;
    }

    public void load(NbtCompound tag) {
        this.хозяин = прочитатьUuid(tag.getString("Хозяин"));
        this.имяХозяина = tag.getString("ИмяХозяина");
        this.управляющие.clear();
        this.управляющие.addAll(прочитатьСписок(tag, "Управляющие"));
        this.враги.clear();
        this.враги.addAll(прочитатьСписок(tag, "Враги"));
        this.слышат.clear();
        this.слышат.addAll(прочитатьСписок(tag, "Слышат"));
        this.чат = прочитатьЧат(tag.getString("КомуГоворить"));
        this.именаКому = прочитатьИмена(tag.getString("КомуИмя"));
        this.атака = прочитатьАтаку(tag.getString("Кого Бить"));
        this.цвет = tag.contains("ЦветОшейника") ? tag.getInt("ЦветОшейника") & 0xFFFFFF : ЦВЕТ_ПО_УМОЛЧАНИЮ;
    }

    public void save(NbtCompound tag) {
        tag.putString("Хозяин", this.хозяин == null ? "" : this.хозяин.toString());
        tag.putString("ИмяХозяина", this.имяХозяина == null ? "" : this.имяХозяина);
        tag.put("Управляющие", записатьСписок(this.управляющие));
        tag.put("Враги", записатьСписок(this.враги));
        tag.put("Слышат", записатьСписок(this.слышат));
        tag.putString("КомуГоворить", this.чат.name());
        tag.putString("КомуИмя", this.именаКому.name());
        tag.putString("Кого Бить", this.атака.name());
        tag.putInt("ЦветОшейника", this.цвет);
    }

    private static UUID прочитатьUuid(String строка) {
        if (строка == null || строка.isEmpty()) {
            return null;
        }

        try {
            return UUID.fromString(строка);
        } catch (IllegalArgumentException ошибка) {
            return null;
        }
    }

    private static Set<UUID> прочитатьСписок(NbtCompound tag, String ключ) {
        Set<UUID> кто = new LinkedHashSet<>();
        NbtList список = tag.getList(ключ, 8);

        for (int i = 0; i < список.size(); i++) {
            UUID один = прочитатьUuid(список.getString(i));
            if (один != null) {
                кто.add(один);
            }
        }

        return кто;
    }

    private static NbtList записатьСписок(Set<UUID> кто) {
        NbtList список = new NbtList();

        for (UUID один : кто) {
            список.add(NbtString.of(один.toString()));
        }

        return список;
    }

    private static Чат прочитатьЧат(String имя) {
        try {
            return Чат.valueOf(имя);
        } catch (IllegalArgumentException | NullPointerException ошибка) {
            return Чат.ХОЗЯИН;
        }
    }

    private static Имена прочитатьИмена(String имя) {
        try {
            return Имена.valueOf(имя);
        } catch (IllegalArgumentException | NullPointerException ошибка) {
            return Имена.ХОЗЯИН;
        }
    }

    private static Атака прочитатьАтаку(String имя) {
        try {
            return Атака.valueOf(имя);
        } catch (IllegalArgumentException | NullPointerException ошибка) {
            return Атака.ВСЕХ;
        }
    }
}
