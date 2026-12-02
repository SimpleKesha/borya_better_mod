package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.EntityPose;

public final class Fallen implements Task {
    static final int RANK = 100;

    public Fallen() {
    }

    @Override
    public String name() {
        return "без сознания";
    }

    @Override
    public int rank() {
        return 100;
    }

    @Override
    public String doing() {
        return "лежит, здоровье кончилось";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return who.погиб();
    }

    @Override
    public void begin(BoryaEntity who) {
        who.stop();
        who.bubble().спит(true);
        who.eyes().отпустить();
        who.setPose(EntityPose.field_18078);
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!who.isInPose(EntityPose.field_18078)) {
            who.setPose(EntityPose.field_18078);
        }

        Vec3d v = who.getVelocity();
        who.setVelocity(0.0, v.y, 0.0);
        who.extinguish();
        who.setAir(who.getMaxAir());
    }

    @Override
    public void end(BoryaEntity who) {
        if (!who.погиб()) {
            who.setPose(EntityPose.field_18076);
            who.bubble().спит(false);
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.погиб();
    }
}
