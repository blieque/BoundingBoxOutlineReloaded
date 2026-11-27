package com.irtimaled.bbor.mixin.server.management;

import com.irtimaled.bbor.common.interop.CommonInterop;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class MixinPlayerList {
    @Shadow public abstract MinecraftServer getServer();

    @Inject(method = "placeNewPlayer", at = @At("RETURN"))
    private void playerLoggedIn(Connection connection, ServerPlayer player, CommonListenerCookie clientData, CallbackInfo ci) {
        CommonInterop.playerLoggedIn(player);
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void playerLoggedOut(ServerPlayer player, CallbackInfo ci) {
        CommonInterop.playerLoggedOut(player);
    }

    @Inject(method = "reloadResources", at = @At("RETURN"))
    private void onDataPackReload(CallbackInfo ci) {
        CommonInterop.loadServerStructures(this.getServer());
        CommonInterop.dataPackReloaded();
    }
}
