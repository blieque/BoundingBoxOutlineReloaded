package com.irtimaled.bbor.mixin.client.gui.screen;

import com.irtimaled.bbor.client.config.ConfigManager;
import com.irtimaled.bbor.client.gui.SettingsScreen;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

@Mixin(OptionsScreen.class)
public abstract class MixinOptionsScreen extends Screen {

    @Shadow
    protected abstract Button openScreenButton(Component message, Supplier<Screen> screenSupplier);

    private MixinOptionsScreen() {
        super(null);
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;"))
    private void addSettingsButton(CallbackInfo ci, @Local GridLayout gridWidget, @Local GridLayout.RowHelper adder) {
        if (ConfigManager.showSettingsButton.get()) {
            adder.addChild(this.openScreenButton(Component.nullToEmpty("BBOR"), () -> new SettingsScreen(this)));
        }
    }
}
