package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.Оружие;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/**
 * Когда у Бори открыта ветка боя, он сам ищет оружие и патроны в сундуках,
 * а если не нашёл — мастерит их из ресурсов. Ничего у игрока не просит,
 * пока не обшарил сундуки.
 */
public final class Оружейник implements Task {
    static final int RANK = 3;
    private static final double РЯДОМ = 2.5;
    private static final int ДОЙТИ = 900;

    private BlockPos сундук;
    private long идтиДо = -1L;
    private int послан = -1000;
    private boolean открыт;
    private boolean кончил;

    public Оружейник() {
    }

    @Override
    public String name() {
        return this.сундук == null ? "мастерит оружие" : "идёт за оружием в сундук";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!Оружие.есть()
            || !OpenSkills.открыт("fight", "м4")
            || who.getWorld().isClient
            || who.погиб()
            || who.isSleeping()
            || who.вОбмороке()
            || who.ordered()) {
            return false;
        }

        if (who.age % 40 != 0) {
            return false;
        }

        Task сейчас = who.tasks().current();
        if (сейчас != null && !(сейчас instanceof NothingToDo) && !(сейчас instanceof HomeIdle) && !(сейчас instanceof УВхода)) {
            return false;
        }

        boolean нужноОружие = Оружие.оружиеВ(who).isEmpty();
        boolean нужныПатроны = !нужноОружие && Оружие.патронов(who) < 8;
        if (!нужноОружие && !нужныПатроны) {
            return false;
        }

        if (who.getWorld() instanceof ServerWorld мир) {
            if (this.найтиСундук(who, мир) != null) {
                return Оружие.пораКрафтить(who);
            }
        }

        boolean хватает = нужноОружие
            ? who.howMany(Items.IRON_INGOT) >= 3 && who.howMany(Items.GUNPOWDER) >= 1
            : who.howMany(Items.IRON_INGOT) >= 1 && who.howMany(Items.GUNPOWDER) >= 1;
        return хватает && Оружие.пораКрафтить(who);
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кончил = false;
        this.открыт = false;
        this.идтиДо = -1L;
        this.послан = -1000;
        this.сундук = who.getWorld() instanceof ServerWorld мир ? this.найтиСундук(who, мир) : null;
        if (this.сундук == null) {
            Оружие.скрафтить(who);
            this.кончил = true;
        } else {
            who.hurry(true);
            McFriend.LOGGER.info("Боря: оружие — иду к сундуку {}", this.сундук.toShortString());
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.кончил || !(who.getWorld() instanceof ServerWorld мир)) {
            this.кончил = true;
            return;
        }

        if (this.идтиДо < 0L) {
            this.идтиДо = мир.getTime() + ДОЙТИ;
        }

        if (this.сундук == null || !(мир.getBlockState(this.сундук).getBlock() instanceof net.minecraft.block.ChestBlock)) {
            this.кончил = true;
            return;
        }

        if (who.getBlockPos().getSquaredDistance(this.сундук) <= РЯДОМ * РЯДОМ) {
            who.stop();
            who.hurry(false);
            Gaze.глазами(who, net.minecraft.util.math.Vec3d.ofCenter(this.сундук));
            Inventory ящик = Box.at(мир, this.сундук);
            if (ящик != null) {
                Box.open(мир, this.сундук);
                this.открыт = true;
                int взято = Оружие.взятьИзЯщика(who, ящик);
                McFriend.LOGGER.info("Боря: оружие — взял из сундука {} предметов", взято);
            }

            this.кончил = true;
        } else if (мир.getTime() > this.идтиДо) {
            McFriend.LOGGER.info("Боря: оружие — до сундука не дошёл, мастерю сам");
            this.сундук = null;
            Оружие.скрафтить(who);
            this.кончил = true;
        } else if (who.age - this.послан >= 10) {
            who.hurry(true);
            who.sendTo(this.сундук);
            this.послан = who.age;
        }
    }

    @Override
    public void end(BoryaEntity who) {
        who.hurry(false);
        who.stop();
        if (this.открыт && this.сундук != null && who.getWorld() instanceof ServerWorld мир) {
            Box.close(мир, this.сундук);
        }

        this.открыт = false;
        this.сундук = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил;
    }

    private BlockPos найтиСундук(BoryaEntity who, ServerWorld мир) {
        for (BlockPos p : ДеревянныеВещи.сундукиДома(who, мир)) {
            Inventory ящик = Box.at(мир, p);
            if (ящик == null) {
                continue;
            }

            for (int i = 0; i < ящик.size(); i++) {
                ItemStack s = ящик.getStack(i);
                if (Оружие.оружие(s) || Оружие.патрон(s)) {
                    return p;
                }
            }
        }

        return null;
    }
}
