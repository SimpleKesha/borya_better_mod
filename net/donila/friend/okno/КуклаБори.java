package net.donila.friend.okno;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.mixin.SynchedEntityDataAccess;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.data.DataTracker.Entry;
import net.minecraft.entity.data.DataTracker.SerializedEntry;

public class КуклаБори extends BoryaEntity {
    private float плавает;
    private float плавалО;
    private boolean вВоде;
    private Direction кровать;
    private boolean приняла;

    public КуклаБори(World мир) {
        super(ModEntities.BORYA, мир);
    }

    public void принять(ОкноБориФигура ф) {
        for (int i = 0; i < ОкноБориФигура.МЕСТА.size() && i < ф.вещи().size(); i++) {
            EquipmentSlot место = ОкноБориФигура.МЕСТА.get(i);
            ItemStack пришла = ф.вещи().get(i);
            if (!ItemStack.areEqual(this.getEquippedStack(место), пришла)) {
                this.equipStack(место, пришла.copy());
            }
        }

        Entry<?>[] мои = ((SynchedEntityDataAccess)this.getDataTracker()).mcfriend$все();
        List<SerializedEntry<?>> новые = new ArrayList<>();

        for (SerializedEntry<?> ч : ф.числа()) {
            Entry<?> моё = ч.comp_1115() >= 0 && ч.comp_1115() < мои.length ? мои[ч.comp_1115()] : null;
            if (моё != null && моё.getData().comp_2328() == ч.comp_1116() && !равны(моё.get(), ч.comp_1117())) {
                новые.add(ч);
            }
        }

        if (!новые.isEmpty()) {
            this.getDataTracker().writeUpdatedEntries(новые);
        }

        if (this.приняла) {
            this.prevX = this.getX();
            this.prevY = this.getY();
            this.prevZ = this.getZ();
        } else {
            this.prevX = ф.x();
            this.prevY = ф.y();
            this.prevZ = ф.z();
        }

        this.setPosition(ф.x(), ф.y(), ф.z());
        this.prevYaw = this.приняла ? this.getYaw() : ф.поворот();
        this.prevPitch = this.приняла ? this.getPitch() : ф.наклон();
        this.prevBodyYaw = this.приняла ? this.bodyYaw : ф.тело();
        this.prevHeadYaw = this.приняла ? this.headYaw : ф.голова();
        this.setYaw(ф.поворот());
        this.setPitch(ф.наклон());
        this.bodyYaw = ф.тело();
        this.headYaw = ф.голова();
        this.updateLimbs(false);
        if (this.приняла && ф.боль() > this.hurtTime) {
            this.limbAnimator.setSpeed(1.5F);
        }

        this.lastHandSwingProgress = this.приняла ? this.handSwingProgress : ф.замах();
        this.handSwingProgress = ф.замах();
        this.preferredHand = ф.правой() ? Hand.field_5808 : Hand.field_5810;
        this.hurtTime = ф.боль();
        this.deathTime = ф.смерть();
        this.плавалО = this.приняла ? this.плавает : ф.плавает();
        this.плавает = ф.плавает();
        this.вВоде = ф.вВоде();
        this.itemUseTimeLeft = ф.тянет();
        this.кровать = ф.кровать() >= 0 ? Direction.fromHorizontal(ф.кровать()) : null;
        this.age = ф.тик();
        this.приняла = true;
        if (this.getWorld().isClient) {
            this.eyes().tick();
        }
    }

    private static boolean равны(Object было, Object пришло) {
        return было instanceof ItemStack а && пришло instanceof ItemStack б ? ItemStack.areEqual(а, б) : Objects.equals(было, пришло);
    }

    public float getLeaningPitch(float доля) {
        return MathHelper.lerp(доля, this.плавалО, this.плавает);
    }

    public boolean isTouchingWater() {
        return this.вВоде;
    }

    @Override
    public Direction getSleepingDirection() {
        return this.кровать;
    }
}
