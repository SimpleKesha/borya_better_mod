package net.donila.friend.owner;

import net.donila.friend.McFriend;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;

/** Сервер говорит клиенту, надо ли показать меню выбора ошейника. */
public record ОшейникМеню(boolean нужно) implements CustomPayload {
    public static final Id<ОшейникМеню> TYPE = new Id(McFriend.id("borya_collar_menu"));
    public static final PacketCodec<PacketByteBuf, ОшейникМеню> CODEC = CustomPayload.codecOf(ОшейникМеню::write, ОшейникМеню::read);

    @Override
    public Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeBoolean(this.нужно);
    }

    private static ОшейникМеню read(PacketByteBuf buf) {
        return new ОшейникМеню(buf.readBoolean());
    }
}
