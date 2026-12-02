package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.Оружие;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Box;

/**
 * Стрельба из оружия TaCZ по любым враждебным мобам на дистанции.
 * Если патронов нет — уступает место ближнему бою, оружие остаётся в мешке.
 */
public final class Стрелок implements Task {
    private MobEntity цель;
    private long следующая = -1L;

    public Стрелок() {
    }

    @Override
    public String name() {
        return "стреляет из оружия";
    }

    @Override
    public int rank() {
        return 58;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!Оружие.есть()
            || !OpenSkills.открыт("fight", "м4")
            || who.getWorld().isClient
            || who.погиб()
            || who.isSleeping()
            || who.вОбмороке()
            || who.ordered()
            || Оружие.оружиеВ(who).isEmpty()
            || (Оружие.патронов(who) <= 0 && Оружие.вМагазине(who) <= 0)) {
            return false;
        }

        if (who.age % 10 != 0) {
            return false;
        }

        this.цель = this.найти(who);
        return this.цель != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.следующая = -1L;
        this.цель = this.найти(who);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (Оружие.оружиеВ(who).isEmpty() || (Оружие.патронов(who) <= 0 && Оружие.вМагазине(who) <= 0)) {
            return;
        }

        if (this.цель == null || !this.цель.isAlive() || this.цель.squaredDistanceTo(who) > 40.0 * 40.0) {
            this.цель = this.найти(who);
        }

        if (this.цель == null) {
            return;
        }

        Оружие.вРуки(who);
        who.eyes().смотреть(this.цель);
        who.stop();
        long сейчас = who.getWorld().getTime();
        if (сейчас >= this.следующая) {
            Оружие.выстрел(who, this.цель);
            this.следующая = сейчас + Оружие.интервал(who);
        }
    }

    @Override
    public void end(BoryaEntity who) {
        this.цель = null;
        who.hurry(false);
        who.stop();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.цель == null
            || !this.цель.isAlive()
            || Оружие.оружиеВ(who).isEmpty()
            || (Оружие.патронов(who) <= 0 && Оружие.вМагазине(who) <= 0);
    }

    private MobEntity найти(BoryaEntity who) {
        MobEntity ближе = null;
        double даль = 40.0 * 40.0;
        net.minecraft.server.network.ServerPlayerEntity хозяин = who.владение().хозяин() == null
            ? null
            : who.getWorld().getServer().getPlayerManager().getPlayer(who.владение().хозяин());

        for (MobEntity м : who.getWorld().getEntitiesByClass(MobEntity.class, new Box(who.getBlockPos()).expand(40.0), м -> м.isAlive() && Enemies.злой(м))) {
            if (м == who || !who.canSee(м) || !подходит(who, м, хозяин)) {
                continue;
            }

            double д = who.squaredDistanceTo(м);
            if (д < даль) {
                даль = д;
                ближе = м;
            }
        }

        return ближе;
    }

    private boolean подходит(BoryaEntity who, MobEntity м, net.minecraft.server.network.ServerPlayerEntity хозяин) {
        return switch (who.владение().атака()) {
            case ВСЕХ -> true;
            case ОПАСНОСТЬ -> хозяин != null
                && (м.getAttacker() == хозяин
                    || хозяин.getAttacking() == м
                    || хозяин.getAttacker() == м
                    || м.getTarget() == хозяин);
            case УДАРИЛ_ИГРОКА -> хозяин != null && (м.getAttacker() == хозяин || хозяин.getAttacking() == м);
            case УДАРИЛ_ИГРОКА_ОТВЕТ -> хозяин != null && (хозяин.getAttacker() == м || м.getTarget() == хозяин);
            case АГРИТСЯ_НА_ИГРОКА -> хозяин != null && м.getTarget() == хозяин;
        };
    }
}
