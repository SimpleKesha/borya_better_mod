package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;

/** Просьба открыть мешок (инвентарь) той Бори, чьё окно сейчас открыто. */
public record ОкноБориМешок() implements CustomPayload {
    public static final Id<ОкноБориМешок> TYPE = new Id(McFriend.id("borya_window_bag"));
    public static final PacketCodec<RegistryByteBuf, ОкноБориМешок> CODEC = PacketCodec.unit(new ОкноБориМешок());

    public Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}
