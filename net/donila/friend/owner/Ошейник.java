package net.donila.friend.owner;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;

/** Игрок выбрал цвет ошейника для своих Борь. */
public record Ошейник(int цвет) implements CustomPayload {
    public static final Id<Ошейник> TYPE = new Id(McFriend.id("borya_collar"));
    public static final PacketCodec<PacketByteBuf, Ошейник> CODEC = CustomPayload.codecOf(Ошейник::write, Ошейник::read);

    @Override
    public Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeInt(this.цвет);
    }

    private static Ошейник read(PacketByteBuf buf) {
        return new Ошейник(buf.readInt());
    }
}
