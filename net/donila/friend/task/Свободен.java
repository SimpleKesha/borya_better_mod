package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.util.math.BlockPos;

/**
 * «Можешь делать что хочешь»: Боря гуляет сам по себе в радиусе прогрузки,
 * не липнет к игроку и по пути может заняться своими делами.
 */
public final class Свободен implements Task {
    private BlockPos цель;
    private long следующая = -1L;
    private int попыток;

    public Свободен() {
    }

    @Override
    public String name() {
        return "гуляет сам по себе";
    }

    @Override
    public int rank() {
        return 2;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!who.switched("сам по себе") || who.ordered() || who.погиб() || who.isSleeping() || who.вОбмороке()) {
            return false;
        }

        if (who.age % 20 != 0) {
            return false;
        }

        Task сейчас = who.tasks().current();
        return сейчас == null || сейчас instanceof NothingToDo || сейчас instanceof HomeIdle || сейчас instanceof Follow || сейчас instanceof Свободен;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.цель = null;
        this.следующая = 0L;
        this.попыток = 0;
    }

    @Override
    public void tick(BoryaEntity who) {
        long сейчас = who.getWorld().getTime();
        if (this.цель != null && who.getBlockPos().getSquaredDistance(this.цель) > 9.0 && сейчас < this.следующая) {
            return;
        }

        if (this.цель != null && сейчас < this.следующая && this.попыток < 40) {
            this.попыток++;
            return;
        }

        this.попыток = 0;
        this.цель = this.куда(who);
        this.следующая = сейчас + 200L + who.getRandom().nextInt(400);
        if (this.цель != null) {
            who.hurry(false);
            who.sendTo(this.цель);
        }
    }

    private BlockPos куда(BoryaEntity who) {
        BlockPos от = who.getBlockPos();
        for (int i = 0; i < 20; i++) {
            int dx = who.getRandom().nextInt(65) - 32;
            int dz = who.getRandom().nextInt(65) - 32;
            if (dx * dx + dz * dz < 36) {
                continue;
            }

            BlockPos к = от.add(dx, 0, dz);
            if (who.getWorld().getBlockState(к).isAir() && who.getWorld().getBlockState(к.up()).isAir()) {
                return к;
            }
        }

        return от.add(who.getRandom().nextInt(33) - 16, 0, who.getRandom().nextInt(33) - 16);
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        this.цель = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.switched("сам по себе");
    }
}
