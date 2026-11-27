package com.irtimaled.bbor.mixin.network.common;

import com.irtimaled.bbor.common.BBORCustomPayload;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.network.protocol.common.custom.CustomPacketPayload$1")
public class MixinCustomPayload$1 {

    private static final ResourceLocation BBOR_SERVUX_CHANNEL = ResourceLocation.tryParse("servux:structures");

    @Inject(
            method = "decode(Lnet/minecraft/network/FriendlyByteBuf;)Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$1;findCodec(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/network/codec/StreamCodec;"),
            cancellable = true
    )
    private <B extends FriendlyByteBuf> void onCustomPayloadDecode(B packetByteBuf, CallbackInfoReturnable<CustomPacketPayload> cir, @Local @NotNull ResourceLocation identifier) {
        if (identifier.getNamespace().equals("bbor") || identifier.equals(BBOR_SERVUX_CHANNEL)) {
            cir.setReturnValue(new BBORCustomPayload(identifier, packetByteBuf));
        }
    }

    @Inject(
            method = "writeCap(Lnet/minecraft/network/FriendlyByteBuf;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$Type;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$1;findCodec(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/network/codec/StreamCodec;"),
            cancellable = true
    )
    private <T extends CustomPacketPayload, B extends FriendlyByteBuf> void onCustomPayloadEncode(B value, CustomPacketPayload.Type<T> id, CustomPacketPayload payload, CallbackInfo ci) {
        if (payload instanceof BBORCustomPayload bborCustomPayload) {
            value.writeBytes(bborCustomPayload.byteBuf());
            ci.cancel();
        }
    }
}
