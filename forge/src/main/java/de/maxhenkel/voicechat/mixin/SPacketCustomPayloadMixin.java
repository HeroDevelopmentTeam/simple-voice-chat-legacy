package de.maxhenkel.voicechat.mixin;

import net.minecraft.network.play.server.S3FPacketCustomPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(S3FPacketCustomPayload.class)
public class SPacketCustomPayloadMixin {

    @ModifyConstant(method = "readPacketData", constant = @Constant(intValue = 20))
    private int injected(int value) {
        return 64;
    }

}
