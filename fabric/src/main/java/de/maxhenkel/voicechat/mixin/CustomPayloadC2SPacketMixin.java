package de.maxhenkel.voicechat.mixin;

import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(CustomPayloadC2SPacket.class)
public class CustomPayloadC2SPacketMixin {

    @ModifyConstant(method = "read", constant = @Constant(intValue = 20))
    private int widenChannelLimit(int value) {
        return 64;
    }

}
