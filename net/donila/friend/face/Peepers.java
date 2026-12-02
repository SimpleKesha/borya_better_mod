package net.donila.friend.face;

import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntries;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.entity.EntityType.Builder;
import net.minecraft.item.Item.Settings;

public final class Peepers {
    public static final EntityType<Peeper> PEEPER = (EntityType<Peeper>)Registry.register(
        Registries.ENTITY_TYPE,
        McFriend.id("lupoglazych"),
        Builder.create(Peeper::new, SpawnGroup.field_6294).dimensions(0.6F, 1.8F).build("lupoglazych")
    );
    public static final Item GAZE = (Item)Registry.register(
        Registries.ITEM, McFriend.id("gaze"), new EyeWand(new Settings().maxCount(1))
    );
    private static final RegistryKey<ItemGroup> TOOLS = RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.ofVanilla("tools_and_utilities"));

    private Peepers() {
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(PEEPER, Peeper.createAttributes());
        ItemGroupEvents.modifyEntriesEvent(TOOLS).register((ModifyEntries)entries -> entries.add(GAZE));
        FacePanel.start();
    }
}
