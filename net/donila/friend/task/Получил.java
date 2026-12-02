package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Remark;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;

public final class Получил implements Task {
    static final int RANK = 11;
    static final int СМОТРЕТЬ = 10;
    static final int ДОВЕРНУТЬСЯ = 12;
    static final int ЖДЁТ = 60;
    private static final float ВЫПАДЕТ = 0.085F;
    private Получил.Шаг шаг = Получил.Шаг.СМОТРИТ;
    private PlayerEntity ты;
    private Vec3d рука;
    private int взялВ;
    private int смотритС;
    private boolean кончил;

    public Получил() {
    }

    static boolean можно(BoryaEntity who) {
        return Цветы.свободен(who) || Follow.самСтоит(who) || who.tasks().current() instanceof Wood || who.tasks().current() instanceof Получил;
    }

    @Override
    public String name() {
        return "получил";
    }

    @Override
    public int rank() {
        return 11;
    }

    @Override
    public String doing() {
        return this.шаг == Получил.Шаг.СМОТРИТ ? "смотрит, что дали" : "говорит спасибо";
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Снаряжение.Получено дали = who.снаряжение().получено();
        if (дали == null) {
            return false;
        } else if (who.getWorld().getTime() - дали.когда() > 60L) {
            who.снаряжение().забытьПолученное();
            who.ответить(дали.вид(), дали.от(), дали.метки());
            return false;
        } else {
            return можно(who) && !who.bubble().говорит();
        }
    }

    @Override
    public void begin(BoryaEntity who) {
        Снаряжение.Получено дали = who.снаряжение().получено();
        this.шаг = Получил.Шаг.СМОТРИТ;
        this.кончил = дали == null;
        this.ты = null;
        this.рука = null;
        if (дали != null) {
            who.stop();
            this.ты = дали.от();
            this.взялВ = who.age;
            this.смотритС = -1;
            who.equipStack(EquipmentSlot.field_6171, дали.что().copyWithCount(1));
            who.setEquipmentDropChance(EquipmentSlot.field_6171, 0.0F);
            this.рука = гдеРука(who);
            who.eyes().смотреть(this.рука, false);
        }
    }

    private static Vec3d гдеРука(BoryaEntity who) {
        float угол = who.bodyYaw * (float) (Math.PI / 180.0);
        double вперёд = 0.55;
        double влево = 0.3;
        return new Vec3d(
            who.getX() - MathHelper.sin(угол) * вперёд + MathHelper.cos(угол) * влево,
            who.getY() + who.getHeight() * 0.58,
            who.getZ() + MathHelper.cos(угол) * вперёд + MathHelper.sin(угол) * влево
        );
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.шаг == Получил.Шаг.ГОВОРИТ) {
            if (this.ты != null) {
                Gaze.глазами(who, this.ты);
            }
        } else {
            if (this.смотритС < 0) {
                if (!who.eyes().наЦели() && who.age - this.взялВ < 12) {
                    return;
                }

                this.смотритС = who.age;
            }

            if (who.age - this.смотритС >= 10) {
                this.сказать(who);
            }
        }
    }

    private void сказать(BoryaEntity who) {
        Снаряжение.Получено дали = who.снаряжение().получено();
        who.снаряжение().забытьПолученное();
        if (дали == null) {
            this.кончил = true;
        } else {
            if (this.ты != null) {
                who.eyes().смотреть(this.ты);
            }

            if (!Remark.сказать(who, дали.вид(), this, дали.метки())) {
                this.кончил = true;
            } else {
                this.шаг = Получил.Шаг.ГОВОРИТ;
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.кончил || this.шаг == Получил.Шаг.ГОВОРИТ && !who.bubble().моя(this);
    }

    @Override
    public void end(BoryaEntity who) {
        убратьИзРуки(who);
        Gaze.отпустить(who, this.рука);
        Gaze.отпустить(who, this.ты);
        this.ты = null;
        this.рука = null;
    }

    public static void убратьИзРуки(BoryaEntity who) {
        ItemStack в = who.getOffHandStack();
        if (в.isIn(ItemTags.field_42611) || в.isIn(ItemTags.field_42612) || Инструменты.род(в) != null) {
            who.equipStack(EquipmentSlot.field_6171, ItemStack.EMPTY);
            who.setEquipmentDropChance(EquipmentSlot.field_6171, 0.085F);
        }
    }

    private static enum Шаг {
        СМОТРИТ,
        ГОВОРИТ;

        private Шаг() {
        }
    }
}
