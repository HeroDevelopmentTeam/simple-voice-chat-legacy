package de.maxhenkel.voicechat.net;

import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

public interface Packet<T extends Packet<T>> {

    Identifier getIdentifier();

    T fromBytes(PacketByteBuf buf);

    void toBytes(PacketByteBuf buf);

}
