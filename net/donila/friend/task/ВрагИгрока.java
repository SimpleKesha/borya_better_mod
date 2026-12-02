package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.owner.Владение;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

/**
 * Игрок, которого хозяин записал в враги, получает от Бори по шапке.
 * Боря догоняет его и бьёт, но никогда не трогает хозяина и управляющих.
 */
public final class ВрагИгрока implements Task {
    static final int RANK = 57;
    private static final double ЗАМЕТИТЬ = 24.0;
    private static final double БИТЬ = 2.6;

    private PlayerEntity кто;
    private BlockPos куда;
    private int шёлВ = -1000;

    public ВрагИгрока() {
    }

    @Override
    public String name() {
        return "гонится за врагом";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (who.getWorld().isClient || who.погиб() || who.isSleeping() || who.вОбмороке()) {
            return false;
        }

        return this.найти(who) != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.кто = this.найти(who);
        this.куда = null;
        this.шёлВ = -1000;
        who.hurry(true);
    }

    @Override
    public void tick(BoryaEntity who) {
        PlayerEntity враг = this.найти(who);
        if (враг == null) {
            this.кто = null;
            return;
        }

        this.кто = враг;
        Gaze.глазами(who, враг);
        double близко = who.squaredDistanceTo(враг);
        if (близко <= БИТЬ * БИТЬ) {
            who.stop();
            who.hurry(false);
            if (who.age % 20 == 0) {
                who.swingHand(Hand.MAIN_HAND);
                if (!who.ударь(враг)) {
                    враг.damage(who.getDamageSources().mobAttack(who), 3.0F);
                }
            }
        } else {
            BlockPos где = враг.getBlockPos();
            if (this.куда == null || who.age - this.шёлВ >= 10 || где.getSquaredDistance(this.куда) > 4.0) {
                who.hurry(true);
                who.sendTo(где);
                this.куда = где;
                this.шёлВ = who.age;
            }
        }
    }

    @Override
    public void end(BoryaEntity who) {
        who.hurry(false);
        who.stop();
        Gaze.отпустить(who, this.кто);
        this.кто = null;
        this.куда = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.найти(who) == null;
    }

    private PlayerEntity найти(BoryaEntity who) {
        Владение владение = who.владение();
        if (владение.враги().isEmpty()) {
            return null;
        }

        PlayerEntity лучший = null;
        double ближе = ЗАМЕТИТЬ * ЗАМЕТИТЬ;

        for (PlayerEntity игрок : who.getWorld().getPlayers()) {
            if (!игрок.isAlive() || игрок.isSpectator() || !владение.враг(игрок)) {
                continue;
            }

            if (владение.хозяин(игрок) || владение.управляющий(игрок.getUuid())) {
                continue;
            }

            double д = who.squaredDistanceTo(игрок);
            if (д < ближе) {
                ближе = д;
                лучший = игрок;
            }
        }

        return лучший;
    }
}
