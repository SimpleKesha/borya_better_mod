package net.donila.friend.skills;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.Load;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState.Type;
import net.minecraft.registry.RegistryWrapper.WrapperLookup;

public final class WorldSkills extends PersistentState {
    private static final String ИМЯ = "mcfriend_skills";
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
    private static final Type<WorldSkills> FACTORY = new Type<>(WorldSkills::новая, WorldSkills::load, null);
    /** Общие навыки старого мира — из них один раз выдаём навыки первому хозяину. */
    private static volatile WorldSkills общий = new WorldSkills();
    /** Кто сейчас читает/пишет навыки. Сервер входит в хозяина Бори на время тика. */
    private static final ThreadLocal<Deque<WorldSkills>> стек = ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<WorldSkills> активный = new ThreadLocal<>();
    private static final Map<UUID, WorldSkills> поХозяину = new ConcurrentHashMap<>();
    private static volatile WorldSkills последний = общий;
    private static volatile ServerWorld мир;
    private static volatile Supplier<UUID> клиентКто;
    volatile List<String> открытые = List.of();
    volatile int очкиБоя;
    volatile int уровеньБоя;
    volatile int опытБоя;
    volatile List<Integer> стенкиПоказаны;
    volatile List<String> узлыПоказаны;
    volatile Integer ступеньБояПоказана;
    volatile boolean замокБояСломан;
    volatile long прожито = -1L;
    volatile long часыБыли = -1L;
    volatile int очкиБориВзято;
    volatile int очкиБориБонус;
    volatile int очкиБориПоказано;
    volatile Integer ступеньБориПоказана;
    volatile int очкиШахты;
    volatile int уровеньШахты;
    volatile int опытШахты;
    volatile List<Integer> стенкиШахтыПоказаны;
    volatile List<String> узлыШахтыПоказаны;
    volatile Integer ступеньШахтыПоказана;
    volatile boolean киркаШахтыПоказана;
    volatile long вместеВШахте;
    volatile List<String> рудыУчёбы = List.of();
    volatile boolean первыйУголь;
    volatile boolean первоеЖелезо;
    volatile boolean первыйЛазурит;
    volatile List<String> первыеРуды = List.of();
    volatile boolean первоеКопаниеЖдёт;
    volatile boolean перенесено;
    volatile long окноШахтыОткрылосьМс;
    volatile boolean вернулсяВИгру;
    volatile long первоеКопаниеЖдётСМс;

    private WorldSkills() {
    }

    private static WorldSkills новая() {
        WorldSkills п = new WorldSkills();
        if (СТЕНД) {
            п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
        }

        return п;
    }

    public static WorldSkills get() {
        WorldSkills сейчас = активный.get();
        if (сейчас != null) {
            return сейчас;
        }

        Supplier<UUID> клиент = клиентКто;
        if (клиент != null) {
            UUID кто = клиент.get();
            if (кто != null) {
                WorldSkills свои = поХозяину.get(кто);
                if (свои != null) {
                    return свои;
                }
            }
        }

        return последний;
    }

    /** Клиент подсказывает, чьи навыки показывать в окнах. */
    public static void клиентКто(Supplier<UUID> кто) {
        клиентКто = кто;
    }

    /** Входит в навыки конкретного хозяина (null — общая ветка). */
    public static void войти(UUID кто) {
        Deque<WorldSkills> прошлые = стек.get();
        прошлые.push(активный.get() == null ? последний : активный.get());
        WorldSkills свои = для(кто);
        активный.set(свои);
        последний = свои;
    }

    public static void выйти() {
        Deque<WorldSkills> прошлые = стек.get();
        WorldSkills было = прошлые.isEmpty() ? null : прошлые.pop();
        if (было == null) {
            активный.remove();
        } else {
            активный.set(было);
        }
    }

    /** Заранее поднимает навыки игрока, чтобы окно прокачки открылось сразу. */
    public static void подключить(UUID кто) {
        if (кто != null) {
            для(кто);
        }
    }

    private static WorldSkills для(UUID кто) {
        if (кто == null) {
            return общий;
        }

        WorldSkills свои = поХозяну_get(кто);
        if (свои != null) {
            return свои;
        }

        ServerWorld где = мир;
        if (где == null) {
            свои = new WorldSkills();
        } else {
            свои = (WorldSkills)где.getPersistentStateManager().getOrCreate(FACTORY, "mcfriend_skills_" + кто);
            if (свои.пусто() && !общий.пусто() && !общий.перенесено) {
                свои.взятьИз(общий);
                общий.перенесено = true;
                общий.изменено();
            }
        }

        поХозяину.put(кто, свои);
        return свои;
    }

    private static WorldSkills поХозяну_get(UUID кто) {
        return поХозяину.get(кто);
    }

    public static void register() {
        ServerWorldEvents.LOAD.register((Load)(сервер, мир) -> {
            if (мир.getRegistryKey() == World.OVERWORLD) {
                открыт(мир);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)сервер -> {
            общий = new WorldSkills();
            последний = общий;
            мир = null;
            поХозяину.clear();
            активный.remove();
            стек.remove();
        });
        ServerTickEvents.END_SERVER_TICK.register((EndTick)сервер -> {
            ServerWorld верх = сервер.getOverworld();
            if (мир != верх) {
                return;
            }

            for (WorldSkills свои : new ArrayList<>(поХозяину.values())) {
                активный.set(свои);
                try {
                    BoryaProgress.тик(верх);
                } finally {
                    активный.remove();
                }
            }

            if (общий.прожито >= 0L) {
                WorldSkills было = активный.get();
                активный.set(общий);
                try {
                    BoryaProgress.тик(верх);
                } finally {
                    if (было == null) {
                        активный.remove();
                    } else {
                        активный.set(было);
                    }
                }
            }
        });
    }

    private static void открыт(ServerWorld мир) {
        WorldSkills.мир = мир;
        общий = (WorldSkills)мир.getPersistentStateManager().getOrCreate(FACTORY, "mcfriend_skills");
        последний = общий;
        поХозяину.clear();
    }

    /** Нет ли тут хоть чего-нибудь, чтобы отличить новый файл от старого. */
    boolean пусто() {
        return this.открытые.isEmpty()
            && this.очкиБоя == 0
            && this.уровеньБоя == 0
            && this.опытБоя == 0
            && this.прожито < 0L
            && this.очкиБориВзято == 0
            && this.очкиШахты == 0
            && this.уровеньШахты == 0
            && this.опытШахты == 0
            && this.вместеВШахте == 0L
            && this.первыйУголь == false
            && this.первоеЖелезо == false
            && this.первыйЛазурит == false;
    }

    /** Переносит старые общие навыки мира в личные навыки хозяина. */
    void взятьИз(WorldSkills старые) {
        this.открытые = List.copyOf(старые.открытые);
        this.очкиБоя = старые.очкиБоя;
        this.уровеньБоя = старые.уровеньБоя;
        this.опытБоя = старые.опытБоя;
        this.стенкиПоказаны = старые.стенкиПоказаны;
        this.узлыПоказаны = старые.узлыПоказаны;
        this.ступеньБояПоказана = старые.ступеньБояПоказана;
        this.замокБояСломан = старые.замокБояСломан;
        this.прожито = старые.прожито;
        this.часыБыли = старые.часыБыли;
        this.очкиБориВзято = старые.очкиБориВзято;
        this.очкиБориБонус = старые.очкиБориБонус;
        this.очкиБориПоказано = старые.очкиБориПоказано;
        this.ступеньБориПоказана = старые.ступеньБориПоказана;
        this.очкиШахты = старые.очкиШахты;
        this.уровеньШахты = старые.уровеньШахты;
        this.опытШахты = старые.опытШахты;
        this.стенкиШахтыПоказаны = старые.стенкиШахтыПоказаны;
        this.узлыШахтыПоказаны = старые.узлыШахтыПоказаны;
        this.ступеньШахтыПоказана = старые.ступеньШахтыПоказана;
        this.киркаШахтыПоказана = старые.киркаШахтыПоказана;
        this.вместеВШахте = старые.вместеВШахте;
        this.рудыУчёбы = старые.рудыУчёбы;
        this.первыйУголь = старые.первыйУголь;
        this.первоеЖелезо = старые.первоеЖелезо;
        this.первыйЛазурит = старые.первыйЛазурит;
        this.первыеРуды = старые.первыеРуды;
        this.первоеКопаниеЖдёт = старые.первоеКопаниеЖдёт;
        this.изменено();
    }

    void изменено() {
        this.markDirty();
    }

    /** Админ: добавить/убрать неистраченные очки в ветке. */
    public static void админОчки(UUID кто, String ветка, int сколько) {
        WorldSkills s = для(кто);
        switch (ветка) {
            case "borya" -> s.очкиБориБонус = Math.max(0, s.очкиБориБонус + сколько);
            case "fight" -> s.очкиБоя = Math.max(0, s.очкиБоя + сколько);
            case "mine" -> s.очкиШахты = Math.max(0, s.очкиШахты + сколько);
            default -> {
                return;
            }
        }

        s.изменено();
    }

    /** Админ: обнулить доступные очки (все ветки или одну). */
    public static void админОчиститьОчки(UUID кто, String ветка) {
        WorldSkills s = для(кто);
        if (ветка.isEmpty() || "borya".equals(ветка)) {
            s.очкиБориБонус = 0;
            s.очкиБориВзято = BoryaProgress.заработано(s);
        }

        if (ветка.isEmpty() || "fight".equals(ветка)) {
            s.очкиБоя = 0;
        }

        if (ветка.isEmpty() || "mine".equals(ветка)) {
            s.очкиШахты = 0;
        }

        s.изменено();
    }

    /** Админ: убрать открытые навыки (все или одной ветки). */
    public static void админОчиститьНавыки(UUID кто, String ветка) {
        WorldSkills s = для(кто);
        if (ветка.isEmpty()) {
            s.открытые = List.of();
        } else {
            List<String> новые = new ArrayList<>(s.открытые);
            новые.removeIf(к -> к.startsWith(ветка + "."));
            s.открытые = List.copyOf(новые);
        }

        s.изменено();
    }

    /** Админ: открыть или закрыть конкретный навык. */
    public static void админНавык(UUID кто, String ветка, String узел, boolean открыть) {
        WorldSkills s = для(кто);
        List<String> новые = new ArrayList<>(s.открытые);
        String ключ = ветка + "." + узел;
        новые.remove(ключ);
        if (открыть) {
            новые.add(ключ);
        }

        s.открытые = List.copyOf(новые);
        s.изменено();
    }

    private static WorldSkills load(NbtCompound тег, WrapperLookup реестры) {
        WorldSkills п = new WorldSkills();
        п.открытые = строки(тег, "открытые");
        п.очкиБоя = тег.getInt("очкиБоя");
        п.уровеньБоя = тег.getInt("уровеньБоя");
        п.опытБоя = тег.getInt("опытБоя");
        п.стенкиПоказаны = тег.contains("стенкиПоказаны") ? числа(тег, "стенкиПоказаны") : null;
        п.узлыПоказаны = тег.contains("узлыПоказаны") ? строки(тег, "узлыПоказаны") : null;
        п.ступеньБояПоказана = тег.contains("ступеньБояПоказана") ? тег.getInt("ступеньБояПоказана") : null;
        п.замокБояСломан = тег.getBoolean("замокБояСломан");
        п.прожито = тег.contains("прожито") ? тег.getLong("прожито") : -1L;
        п.часыБыли = тег.contains("часыБыли") ? тег.getLong("часыБыли") : -1L;
        п.очкиБориВзято = тег.getInt("очкиБориВзято");
        п.очкиБориБонус = тег.getInt("очкиБориБонус");
        п.очкиБориПоказано = тег.getInt("очкиБориПоказано");
        п.ступеньБориПоказана = тег.contains("ступеньБориПоказана") ? тег.getInt("ступеньБориПоказана") : null;
        п.очкиШахты = тег.getInt("очкиШахты");
        п.уровеньШахты = тег.getInt("уровеньШахты");
        п.опытШахты = тег.getInt("опытШахты");
        п.стенкиШахтыПоказаны = тег.contains("стенкиШахтыПоказаны") ? числа(тег, "стенкиШахтыПоказаны") : null;
        п.узлыШахтыПоказаны = тег.contains("узлыШахтыПоказаны") ? строки(тег, "узлыШахтыПоказаны") : null;
        п.ступеньШахтыПоказана = тег.contains("ступеньШахтыПоказана") ? тег.getInt("ступеньШахтыПоказана") : null;
        п.киркаШахтыПоказана = тег.getBoolean("киркаШахтыПоказана");
        п.вместеВШахте = тег.getLong("вместеВШахте");
        п.рудыУчёбы = тег.contains("рудыУчёбы") ? строки(тег, "рудыУчёбы") : List.of();
        п.первыйУголь = тег.getBoolean("первыйУголь");
        п.первоеЖелезо = тег.getBoolean("первоеЖелезо");
        п.первыйЛазурит = тег.getBoolean("первыйЛазурит");
        п.первыеРуды = тег.contains("первыеРуды") ? строки(тег, "первыеРуды") : List.of();
        п.первоеКопаниеЖдёт = тег.getBoolean("первоеКопаниеЖдёт");
        п.перенесено = тег.getBoolean("перенесено");
        return п;
    }

    public NbtCompound writeNbt(NbtCompound тег, WrapperLookup реестры) {
        NbtList открытые = new NbtList();
        this.открытые.forEach(s -> открытые.add(NbtString.of(s)));
        тег.put("открытые", открытые);
        тег.putInt("очкиБоя", this.очкиБоя);
        тег.putInt("уровеньБоя", this.уровеньБоя);
        тег.putInt("опытБоя", this.опытБоя);
        if (this.стенкиПоказаны != null) {
            NbtList стенки = new NbtList();
            this.стенкиПоказаны.forEach(i -> стенки.add(NbtInt.of(i)));
            тег.put("стенкиПоказаны", стенки);
        }

        if (this.узлыПоказаны != null) {
            NbtList узлы = new NbtList();
            this.узлыПоказаны.forEach(s -> узлы.add(NbtString.of(s)));
            тег.put("узлыПоказаны", узлы);
        }

        if (this.ступеньБояПоказана != null) {
            тег.putInt("ступеньБояПоказана", this.ступеньБояПоказана);
        }

        тег.putBoolean("замокБояСломан", this.замокБояСломан);
        тег.putLong("прожито", this.прожито);
        тег.putLong("часыБыли", this.часыБыли);
        тег.putInt("очкиБориВзято", this.очкиБориВзято);
        тег.putInt("очкиБориБонус", this.очкиБориБонус);
        тег.putInt("очкиБориПоказано", this.очкиБориПоказано);
        if (this.ступеньБориПоказана != null) {
            тег.putInt("ступеньБориПоказана", this.ступеньБориПоказана);
        }

        тег.putInt("очкиШахты", this.очкиШахты);
        тег.putInt("уровеньШахты", this.уровеньШахты);
        тег.putInt("опытШахты", this.опытШахты);
        if (this.стенкиШахтыПоказаны != null) {
            NbtList стенки = new NbtList();
            this.стенкиШахтыПоказаны.forEach(i -> стенки.add(NbtInt.of(i)));
            тег.put("стенкиШахтыПоказаны", стенки);
        }

        if (this.узлыШахтыПоказаны != null) {
            NbtList узлы = new NbtList();
            this.узлыШахтыПоказаны.forEach(s -> узлы.add(NbtString.of(s)));
            тег.put("узлыШахтыПоказаны", узлы);
        }

        if (this.ступеньШахтыПоказана != null) {
            тег.putInt("ступеньШахтыПоказана", this.ступеньШахтыПоказана);
        }

        тег.putBoolean("киркаШахтыПоказана", this.киркаШахтыПоказана);
        тег.putLong("вместеВШахте", this.вместеВШахте);
        NbtList руды = new NbtList();
        this.рудыУчёбы.forEach(s -> руды.add(NbtString.of(s)));
        тег.put("рудыУчёбы", руды);
        тег.putBoolean("первыйУголь", this.первыйУголь);
        тег.putBoolean("первоеЖелезо", this.первоеЖелезо);
        тег.putBoolean("первыйЛазурит", this.первыйЛазурит);
        NbtList первые = new NbtList();
        this.первыеРуды.forEach(s -> первые.add(NbtString.of(s)));
        тег.put("первыеРуды", первые);
        тег.putBoolean("первоеКопаниеЖдёт", this.первоеКопаниеЖдёт);
        тег.putBoolean("перенесено", this.перенесено);
        return тег;
    }

    private static List<String> строки(NbtCompound тег, String ключ) {
        List<String> с = new ArrayList<>();
        NbtList список = тег.getList(ключ, 8);

        for (int i = 0; i < список.size(); i++) {
            с.add(список.getString(i));
        }

        return List.copyOf(с);
    }

    private static List<Integer> числа(NbtCompound тег, String ключ) {
        List<Integer> с = new ArrayList<>();
        NbtList список = тег.getList(ключ, 3);

        for (int i = 0; i < список.size(); i++) {
            с.add(список.getInt(i));
        }

        return List.copyOf(с);
    }
}
