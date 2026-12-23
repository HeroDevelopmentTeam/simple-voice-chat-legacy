package de.maxhenkel.voicechat.mixin;

import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(CustomPayloadS2CPacket.class)
public class CustomPayloadS2CPacketMixin {

    @ModifyConstant(method = "read", constant = @Constant(intValue = 20))
    private int widenChannelLimit(int value) {
        return 64;
    }

}
