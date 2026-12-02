package net.donila.friend.item;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

/**
 * Мост к Timeless and Classics Guns (TaCZ).
 *
 * Мод не является обязательной зависимостью: класс не ссылается на его типы
 * напрямую, а узнаёт оружие и патроны по пространству имён tacz. Стрельба
 * сделана как хитскан: Боря держит настоящее оружие, тратит настоящий патрон
 * и наносит урон. Если TaCZ не установлен, все проверки просто false.
 */
public final class Оружие {
    private static final String[] МОДЫ = {"tacz", "timelessandclassics", "timeless_and_classics_guns"};
    private static final String[] ОРУЖИЕ_СЛОВА = {
        "gun", "pistol", "rifle", "shotgun", "sniper", "carbine", "smg", "machinegun", "revolver"
    };
    private static final String[] ПАТРОН_СЛОВА = {"ammo", "bullet", "cartridge", "round"};
    private static final Map<UUID, Long> КОГДА = new HashMap<>();
    private static final Map<UUID, Оружие.Магазин> МАГАЗИНЫ = new HashMap<>();
    private static final int В_МАГАЗИНЕ = 12;
    private static Boolean естьМод;
    private static Method getIGunOrNull;
    private static Method getGunId;
    private static Method getRPM;
    private static Method getCommonGunIndex;
    private static Method getGunData;
    private static Method getAmmoAmount;
    private static Method getBulletData;
    private static Method getDamageAmount;
    private static boolean искалиТац;

    private Оружие() {
    }

    public static boolean есть() {
        if (естьМод == null) {
            boolean да = false;

            for (String мод : МОДЫ) {
                if (FabricLoader.getInstance().isModLoaded(мод)) {
                    да = true;
                    break;
                }
            }

            if (!да) {
                for (Item предмет : Registries.ITEM) {
                    if (пространство(предмет).equals("tacz")) {
                        да = true;
                        break;
                    }
                }
            }

            естьМод = да;
        }

        return естьМод;
    }

    public static boolean оружие(ItemStack stack) {
        if (stack.isEmpty() || !есть()) {
            return false;
        }

        if (патрон(stack)) {
            return false;
        }

        Identifier id = Registries.ITEM.getId(stack.getItem());
        if (!этоНаш(id)) {
            return false;
        }

        String путь = id.getPath().toLowerCase();
        for (String слово : ОРУЖИЕ_СЛОВА) {
            if (путь.contains(слово)) {
                return true;
            }
        }

        return stack.getItem().getClass().getSimpleName().toLowerCase().contains("gun");
    }

    public static boolean патрон(ItemStack stack) {
        if (stack.isEmpty() || !есть()) {
            return false;
        }

        Identifier id = Registries.ITEM.getId(stack.getItem());
        if (!этоНаш(id)) {
            return false;
        }

        String путь = id.getPath().toLowerCase();
        for (String слово : ПАТРОН_СЛОВА) {
            if (путь.contains(слово)) {
                return true;
            }
        }

        return stack.getItem().getClass().getSimpleName().toLowerCase().contains("ammo");
    }

    public static ItemStack оружиеВ(BoryaEntity who) {
        if (оружие(who.getMainHandStack())) {
            return who.getMainHandStack();
        }

        if (оружие(who.getOffHandStack())) {
            return who.getOffHandStack();
        }

        Inventory мешок = who.bag();
        for (int i = 0; i < мешок.size(); i++) {
            ItemStack s = мешок.getStack(i);
            if (оружие(s)) {
                return s;
            }
        }

        return ItemStack.EMPTY;
    }

    public static ItemStack патронВ(BoryaEntity who) {
        if (патрон(who.getMainHandStack())) {
            return who.getMainHandStack();
        }

        if (патрон(who.getOffHandStack())) {
            return who.getOffHandStack();
        }

        Inventory мешок = who.bag();
        for (int i = 0; i < мешок.size(); i++) {
            ItemStack s = мешок.getStack(i);
            if (патрон(s)) {
                return s;
            }
        }

        return ItemStack.EMPTY;
    }

    public static int патронов(BoryaEntity who) {
        int всего = 0;

        if (патрон(who.getMainHandStack())) {
            всего += who.getMainHandStack().getCount();
        }

        if (патрон(who.getOffHandStack())) {
            всего += who.getOffHandStack().getCount();
        }

        Inventory мешок = who.bag();
        for (int i = 0; i < мешок.size(); i++) {
            ItemStack s = мешок.getStack(i);
            if (патрон(s)) {
                всего += s.getCount();
            }
        }

        return всего;
    }

    /** Перекладывает оружие из мешка в правую руку, старое убирает в мешок. */
    public static boolean вРуки(BoryaEntity who) {
        if (оружие(who.getMainHandStack())) {
            return true;
        }

        ItemStack взятое = вынуть(who, Оружие::оружие);
        if (взятое.isEmpty()) {
            return false;
        }

        ItemStack было = who.getMainHandStack();
        who.setStackInHand(Hand.MAIN_HAND, взятое);
        if (!было.isEmpty()) {
            ItemStack остаток = who.stow(было);
            if (!остаток.isEmpty()) {
                who.dropStack(остаток);
            }
        }

        return true;
    }

    public static Оружие.Статы статы(ItemStack ствол) {
        Оружие.Статы с = new Оружие.Статы(6.0F, 600, 12);
        if (ствол.isEmpty() || !есть()) {
            return с;
        }

        try {
            if (!искалиТац) {
                искалиТац = true;
                Class<?> igun = Class.forName("com.tacz.guns.api.item.IGun");
                getIGunOrNull = igun.getMethod("getIGunOrNull", ItemStack.class);
                getGunId = igun.getMethod("getGunId", ItemStack.class);
                getRPM = igun.getMethod("getRPM", ItemStack.class);
                Class<?> api = Class.forName("com.tacz.guns.api.TimelessAPI");
                getCommonGunIndex = api.getMethod("getCommonGunIndex", Identifier.class);
                Class<?> index = Class.forName("com.tacz.guns.resource.index.CommonGunIndex");
                getGunData = index.getMethod("getGunData");
                Class<?> data = Class.forName("com.tacz.guns.resource.pojo.data.gun.GunData");
                getAmmoAmount = data.getMethod("getAmmoAmount");
                getBulletData = data.getMethod("getBulletData");
                Class<?> bullet = Class.forName("com.tacz.guns.resource.pojo.data.gun.BulletData");
                getDamageAmount = bullet.getMethod("getDamageAmount");
            }

            Object gun = getIGunOrNull.invoke(null, ствол);
            if (gun == null) {
                return с;
            }

            Identifier id = (Identifier)getGunId.invoke(gun, ствол);
            Optional<?> индекс = (Optional<?>)getCommonGunIndex.invoke(null, id);
            if (индекс == null || индекс.isEmpty()) {
                return с;
            }

            Object данные = getGunData.invoke(индекс.get());
            if (данные == null) {
                return с;
            }

            int rpm = (Integer)getRPM.invoke(gun, ствол);
            int магазин = (Integer)getAmmoAmount.invoke(данные);
            Object пуля = getBulletData.invoke(данные);
            float урон = пуля == null ? 6.0F : (Float)getDamageAmount.invoke(пуля);
            return new Оружие.Статы(Math.max(0.5F, урон), Math.max(60, rpm), Math.max(1, магазин));
        } catch (Throwable ошибка) {
            return с;
        }
    }

    public static long интервал(BoryaEntity who) {
        Оружие.Статы с = статы(оружиеВ(who));
        return Math.max(2L, 1200L / Math.max(60, с.rpm()));
    }

    public record Статы(float урон, int rpm, int магазин) {
    }

    /** Один выстрел по цели. Возвращает false, если нет оружия или патрона. */
    public static boolean выстрел(BoryaEntity who, LivingEntity цель) {        if (!есть() || цель == null || !цель.isAlive() || !(who.getWorld() instanceof ServerWorld мир)) {
            return false;
        }

        long сейчас = мир.getTime();
        ItemStack ствол = оружиеВ(who);
        Оружие.Статы статы = статы(ствол);
        Магазин магазин = МАГАЗИНЫ.computeIfAbsent(who.getUuid(), к -> new Магазин(статы.магазин(), 0L));
        магазин.макс = статы.магазин();
        if (сейчас < магазин.перезарядкаДо) {
            return false;
        }

        if (магазин.патроны <= 0) {
            перезарядить(who, магазин, сейчас, статы);
            return false;
        }

        if (!вРуки(who) || !отнятьПатрон(who)) {
            return false;
        }

        магазин.патроны--;
        who.swingHand(Hand.MAIN_HAND);
        Vec3d от = who.getEyePos();
        Vec3d куда = цель.getEyePos();
        Vec3d шаг = куда.subtract(от);

        for (int i = 1; i <= 8; i++) {
            Vec3d точка = от.add(шаг.multiply(i / 9.0));
            мир.spawnParticles(ParticleTypes.SMOKE, точка.x, точка.y, точка.z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        мир.playSound(null, who.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 1.0F, 1.35F);
        мир.playSound(null, who.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.comp_349(), SoundCategory.PLAYERS, 0.35F, 1.8F);
        цель.damage(who.getDamageSources().mobAttack(who), статы.урон());
        return true;
    }

    private static void перезарядить(BoryaEntity who, Магазин магазин, long сейчас, Оружие.Статы статы) {
        if (патронов(who) <= 0) {
            return;
        }

        магазин.перезарядкаДо = сейчас + 40L;
        магазин.макс = статы.магазин();
        магазин.патроны = магазин.макс;
        if (who.getWorld() instanceof ServerWorld мир) {
            мир.playSound(null, who.getBlockPos(), SoundEvents.ITEM_CROSSBOW_LOADING_MIDDLE.comp_349(), SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
    }

    public static boolean перезаряжается(BoryaEntity who) {
        Магазин м = МАГАЗИНЫ.get(who.getUuid());
        return м != null && who.getWorld().getTime() < м.перезарядкаДо;
    }

    public static int вМагазине(BoryaEntity who) {
        Магазин м = МАГАЗИНЫ.get(who.getUuid());
        return м == null ? 0 : м.патроны;
    }

    private static final class Магазин {
        int патроны;
        int макс;
        long перезарядкаДо;

        Магазин(int патроны, long перезарядкаДо) {
            this.патроны = патроны;
            this.макс = патроны;
            this.перезарядкаДо = перезарядкаДо;
        }
    }

    public static boolean пораКрафтить(BoryaEntity who) {
        long сейчас = who.getWorld().getTime();
        long было = КОГДА.getOrDefault(who.getUuid(), -100000L);
        if (сейчас - было < 1200L) {
            return false;
        }

        КОГДА.put(who.getUuid(), сейчас);
        return true;
    }

    /**
     * Пытается сделать патроны (если оружие есть) или само оружие.
     * Тратит настоящие ресурсы из мешка.
     */
    public static boolean скрафтить(BoryaEntity who) {
        ItemStack образецОружия = оружиеВ(who);
        ItemStack образецПатрона = патронВ(who);

        if (!образецОружия.isEmpty()) {
            if (образецПатрона.isEmpty()) {
                образецПатрона = найтиВРеестре(true);
            }

            if (образецПатрона.isEmpty()) {
                return false;
            }

            if (!отнять(who, Items.IRON_INGOT, 1) || !отнять(who, Items.GUNPOWDER, 1)) {
                return false;
            }

            ItemStack готовые = образецПатрона.copyWithCount(8);
            ItemStack остаток = who.stow(готовые);
            if (!остаток.isEmpty()) {
                who.dropStack(остаток);
            }

            McFriend.LOGGER.info("Боря: оружие — сделал патроны {} x8", готовые.getItem());
            return true;
        }

        ItemStack образец = найтиВРеестре(false);
        if (образец.isEmpty()) {
            return false;
        }

        if (!отнять(who, Items.IRON_INGOT, 3) || !отнять(who, Items.GUNPOWDER, 1)) {
            return false;
        }

        ItemStack готовое = образец.copyWithCount(1);
        ItemStack остаток = who.stow(готовое);
        if (!остаток.isEmpty()) {
            who.dropStack(остаток);
        }

        McFriend.LOGGER.info("Боря: оружие — сделал {}", готовое.getItem());
        return true;
    }

    /** Забирает оружие и патроны из открытого сундука в мешок. */
    public static int взятьИзЯщика(BoryaEntity who, Inventory ящик) {
        int взято = 0;

        for (int i = 0; i < ящик.size(); i++) {
            ItemStack s = ящик.getStack(i);
            if ((оружие(s) || патрон(s)) && !s.isEmpty()) {
                ItemStack копия = s.copy();
                ItemStack остаток = who.stow(копия);
                int взяли = копия.getCount() - остаток.getCount();
                if (взяли > 0) {
                    s.decrement(взяли);
                    взято += взяли;
                }
            }
        }

        if (взято > 0) {
            ящик.markDirty();
        }

        return взято;
    }

    private static ItemStack найтиВРеестре(boolean ищуПатрон) {
        for (Item предмет : Registries.ITEM) {
            Identifier id = Registries.ITEM.getId(предмет);
            if (!этоНаш(id)) {
                continue;
            }

            ItemStack проба = new ItemStack(предмет);
            if (ищуПатрон ? патрон(проба) : оружие(проба)) {
                return проба;
            }
        }

        return ItemStack.EMPTY;
    }

    private static boolean отнятьПатрон(BoryaEntity who) {
        if (патрон(who.getMainHandStack()) && who.getMainHandStack().getCount() > 0) {
            who.getMainHandStack().decrement(1);
            return true;
        }

        if (патрон(who.getOffHandStack()) && who.getOffHandStack().getCount() > 0) {
            who.getOffHandStack().decrement(1);
            return true;
        }

        Inventory мешок = who.bag();
        for (int i = 0; i < мешок.size(); i++) {
            ItemStack s = мешок.getStack(i);
            if (патрон(s) && s.getCount() > 0) {
                s.decrement(1);
                return true;
            }
        }

        return false;
    }

    private static boolean отнять(BoryaEntity who, Item что, int сколько) {
        if (сколько(who, что) < сколько) {
            return false;
        }

        Inventory мешок = who.bag();
        int осталось = сколько;

        for (int i = 0; i < мешок.size() && осталось > 0; i++) {
            ItemStack s = мешок.getStack(i);
            if (s.isOf(что)) {
                int взять = Math.min(осталось, s.getCount());
                s.decrement(взять);
                осталось -= взять;
            }
        }

        return осталось == 0;
    }

    private static int сколько(BoryaEntity who, Item что) {
        int всего = who.getMainHandStack().isOf(что) ? who.getMainHandStack().getCount() : 0;
        Inventory мешок = who.bag();

        for (int i = 0; i < мешок.size(); i++) {
            ItemStack s = мешок.getStack(i);
            if (s.isOf(что)) {
                всего += s.getCount();
            }
        }

        return всего;
    }

    private static ItemStack вынуть(BoryaEntity who, java.util.function.Predicate<ItemStack> что) {
        Inventory мешок = who.bag();

        for (int i = 0; i < мешок.size(); i++) {
            ItemStack s = мешок.getStack(i);
            if (что.test(s)) {
                ItemStack взятое = s.copy();
                мешок.setStack(i, ItemStack.EMPTY);
                return взятое;
            }
        }

        return ItemStack.EMPTY;
    }

    private static boolean этоНаш(Identifier id) {
        String ns = id.getNamespace();
        return "tacz".equals(ns) || "timelessandclassics".equals(ns) || "timeless_and_classics_guns".equals(ns);
    }

    private static String пространство(Item предмет) {
        return Registries.ITEM.getId(предмет).getNamespace();
    }
}
