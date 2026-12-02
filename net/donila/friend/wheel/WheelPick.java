package net.donila.friend.wheel;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload.Id;

public record WheelPick(String id, long кровать, int цель) implements CustomPayload {
    public static final Id<WheelPick> TYPE = new Id(McFriend.id("wheel_pick"));
    public static final PacketCodec<PacketByteBuf, WheelPick> CODEC = CustomPayload.codecOf(WheelPick::write, WheelPick::read);

    public WheelPick(String id, long кровать) {
        this(id, кровать, 0);
    }

    public Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeString(this.id);
        buf.method_52974(this.кровать);
        buf.writeVarInt(this.цель);
    }

    private static WheelPick read(PacketByteBuf buf) {
        return new WheelPick(buf.readString(), buf.readLong(), buf.readVarInt());
    }
}
