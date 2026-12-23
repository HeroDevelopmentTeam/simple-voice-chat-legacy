package de.maxhenkel.voicechat.net;

import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

public class RemoveCategoryPacket implements Packet<RemoveCategoryPacket> {

    public static final Identifier REMOVE_CATEGORY = new Identifier(NetManager.CHANNEL, "remove_category");

    private String categoryId;

    public RemoveCategoryPacket() {

    }

    public RemoveCategoryPacket(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    @Override
    public Identifier getIdentifier() {
        return REMOVE_CATEGORY;
    }

    @Override
    public RemoveCategoryPacket fromBytes(PacketByteBuf buf) {
        categoryId = buf.readString(16);
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        buf.writeString(categoryId);
    }

}
