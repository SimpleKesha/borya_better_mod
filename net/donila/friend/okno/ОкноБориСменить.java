package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;

/** Просьба переключить окно Бори на следующую (шаг 1) или предыдущую (шаг -1) Борю. */
public record ОкноБориСменить(int шаг) implements CustomPayload {
    public static final Id<ОкноБориСменить> TYPE = new Id(McFriend.id("borya_window_switch"));
    public static final PacketCodec<RegistryByteBuf, ОкноБориСменить> CODEC = PacketCodec.ofStatic(
        ОкноБориСменить::записать, ОкноБориСменить::прочитать
    );

    private static void записать(RegistryByteBuf buf, ОкноБориСменить п) {
        buf.writeVarInt(п.шаг);
    }

    private static ОкноБориСменить прочитать(RegistryByteBuf buf) {
        return new ОкноБориСменить(buf.readVarInt());
    }

    public Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}
