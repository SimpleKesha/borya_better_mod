package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.item.Equipment;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.registry.Registries;

public final class ОкноБори extends ScreenHandler {
    public static final ScreenHandlerType<ОкноБори> ТИП = (ScreenHandlerType<ОкноБори>)Registry.register(
        Registries.SCREEN_HANDLER, McFriend.id("borya_window"), new ScreenHandlerType(ОкноБори::new, FeatureFlags.VANILLA_FEATURES)
    );
    public static final int БОРИНЫХ = 12;
    public static final int ПЕРВАЯ_БРОНЯ = 8;
    public static final EquipmentSlot[] БРОНЯ = new EquipmentSlot[]{EquipmentSlot.field_6169, EquipmentSlot.field_6174, EquipmentSlot.field_6172, EquipmentSlot.field_6166};
    private final BoryaEntity чей;
    public final МирВокругБори.Послано мир = new МирВокругБори.Послано();

    public ОкноБори(int id, PlayerInventory твой) {
        this(id, new МешокБори(), new ОкноБори.Броня(null), null);
    }

    public ОкноБори(int id, PlayerInventory твой, BoryaEntity боря) {
        this(id, боря.bag(), new ОкноБори.Броня(боря), боря);
    }

    private ОкноБори(int id, Inventory мешок, Inventory броня, BoryaEntity боря) {
        super(ТИП, id);
        this.чей = боря;

        for (int i = 0; i < МешокБори.В_ОКНЕ.length; i++) {
            this.addSlot(new ОкноБори.Смотреть(мешок, МешокБори.В_ОКНЕ[i]));
        }

        for (int i = 0; i < БРОНЯ.length; i++) {
            this.addSlot(new ОкноБори.Смотреть(броня, i));
        }
    }

    public BoryaEntity чей() {
        return this.чей;
    }

    public ItemStack quickMove(PlayerEntity player, int index) {
        return ItemStack.EMPTY;
    }

    public void onSlotClick(int slot, int button, SlotActionType type, PlayerEntity player) {
    }

    public boolean canUse(PlayerEntity player) {
        return this.чей == null || this.чей.isAlive() && !this.чей.isRemoved();
    }

    public static final class Броня implements Inventory {
        private final BoryaEntity боря;
        private final DefaultedList<ItemStack> у_клиента = DefaultedList.ofSize(4, ItemStack.EMPTY);

        public Броня(BoryaEntity боря) {
            this.боря = боря;
        }

        public int size() {
            return 4;
        }

        public boolean isEmpty() {
            for (int i = 0; i < 4; i++) {
                if (!this.getStack(i).isEmpty()) {
                    return false;
                }
            }

            return true;
        }

        public ItemStack getStack(int i) {
            return this.боря == null ? (ItemStack)this.у_клиента.get(i) : this.боря.getEquippedStack(ОкноБори.БРОНЯ[i]);
        }

        public ItemStack removeStack(int i, int сколько) {
            ItemStack там = this.getStack(i);
            if (!там.isEmpty() && сколько > 0) {
                ItemStack взял = там.split(сколько);
                if (там.isEmpty()) {
                    this.setStack(i, ItemStack.EMPTY);
                }

                return взял;
            } else {
                return ItemStack.EMPTY;
            }
        }

        public ItemStack removeStack(int i) {
            ItemStack там = this.getStack(i);
            this.setStack(i, ItemStack.EMPTY);
            return там;
        }

        public void setStack(int i, ItemStack s) {
            if (this.боря == null) {
                this.у_клиента.set(i, s);
            } else {
                this.боря.equipStack(ОкноБори.БРОНЯ[i], s);
            }
        }

        public boolean isValid(int i, ItemStack s) {
            Equipment в = Equipment.fromStack(s);
            return в != null && в.getSlotType() == ОкноБори.БРОНЯ[i];
        }

        public int getMaxCountPerStack() {
            return 1;
        }

        public void markDirty() {
        }

        public boolean canPlayerUse(PlayerEntity player) {
            return true;
        }

        public void clear() {
            for (int i = 0; i < 4; i++) {
                this.setStack(i, ItemStack.EMPTY);
            }
        }
    }

    private static final class Смотреть extends Slot {
        Смотреть(Inventory ящик, int место) {
            super(ящик, место, 0, 0);
        }

        public boolean canInsert(ItemStack s) {
            return false;
        }

        public boolean canTakeItems(PlayerEntity player) {
            return false;
        }
    }
}
