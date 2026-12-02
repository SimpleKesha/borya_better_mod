package net.donila.friend.owner;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;

/** Клиент заметил, что PatPat погладил Борю. */
public record Погладили(int кто) implements CustomPayload {
    public static final Id<Погладили> TYPE = new Id(McFriend.id("borya_patted"));
    public static final PacketCodec<PacketByteBuf, Погладили> CODEC = CustomPayload.codecOf(Погладили::write, Погладили::read);

    @Override
    public Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeVarInt(this.кто);
    }

    private static Погладили read(PacketByteBuf buf) {
        return new Погладили(buf.readVarInt());
    }
}
