package de.maxhenkel.voicechat.net;

import de.maxhenkel.voicechat.plugins.impl.VolumeCategoryImpl;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.Identifier;

public class AddCategoryPacket implements Packet<AddCategoryPacket> {

    public static final Identifier ADD_CATEGORY = new Identifier(NetManager.CHANNEL, "add_category");

    private VolumeCategoryImpl category;

    public AddCategoryPacket() {

    }

    public AddCategoryPacket(VolumeCategoryImpl category) {
        this.category = category;
    }

    public VolumeCategoryImpl getCategory() {
        return category;
    }

    @Override
    public Identifier getIdentifier() {
        return ADD_CATEGORY;
    }

    @Override
    public AddCategoryPacket fromBytes(PacketByteBuf buf) {
        category = VolumeCategoryImpl.fromBytes(buf);
        return this;
    }

    @Override
    public void toBytes(PacketByteBuf buf) {
        category.toBytes(buf);
    }

}
