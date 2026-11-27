package com.irtimaled.bbor.mixin.client;

import com.irtimaled.bbor.client.ClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft extends ReentrantBlockableEventLoop<Runnable> {
    public MixinMinecraft(String string) {
        super(string);
    }

    @Inject(method = "<init>", at = @At(value = "RETURN"))
    private void constructor(GameConfig configuration, CallbackInfo ci) {
        new ClientProxy().init();
    }

//    @Inject(method = "joinWorld", at = @At("RETURN"))
//    private void onJoinWorld(ClientWorld world, CallbackInfo ci) {
//        this.send(() -> CommonInterop.loadWorldStructures(world));
//    }

}
