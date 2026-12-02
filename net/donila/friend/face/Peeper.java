package net.donila.friend.face;

import java.util.List;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.world.World;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.entity.data.DataTracker.Builder;

public class Peeper extends PathAwareEntity implements Faced {
    private static final TrackedData<NbtCompound> FACE = DataTracker.registerData(Peeper.class, TrackedDataHandlerRegistry.NBT_COMPOUND);
    private final Eyes eyes = new Eyes(this, FACE);

    public Peeper(EntityType<? extends PathAwareEntity> type, World level) {
        super(type, level);
        this.setCustomName(Text.literal("Лупоглазыч"));
        this.setCustomNameVisible(true);
    }

    public static net.minecraft.entity.attribute.DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes().add(EntityAttributes.field_23716, 20.0).add(EntityAttributes.field_23719, 0.0);
    }

    @Override
    public Eyes eyes() {
        return this.eyes;
    }

    protected void initDataTracker(Builder builder) {
        super.initDataTracker(builder);
        builder.add(FACE, Eyes.начало());
    }

    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
    }

    public void tick() {
        super.tick();
        this.eyes.tick();
    }

    public boolean damage(DamageSource откуда, float сколько) {
        boolean больно = super.damage(откуда, сколько);
        if (больно && !this.getWorld().isClient) {
            this.eyes.ударили(откуда);
        }

        return больно;
    }

    public int getMaxLookYawChange() {
        return this.eyes.getHeadRotSpeed();
    }

    public int getMaxHeadRotation() {
        return this.eyes.getMaxHeadYRot();
    }

    public void onTrackedDataSet(TrackedData<?> ключ) {
        super.onTrackedDataSet(ключ);
        if (this.eyes != null) {
            this.eyes.число(ключ);
        }
    }

    public void onDataTrackerUpdate(List<SerializedEntry<?>> список) {
        super.onDataTrackerUpdate(список);
        if (this.eyes != null) {
            this.eyes.числа(список);
        }
    }

    public boolean isPushable() {
        return false;
    }
}
