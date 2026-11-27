package com.irtimaled.bbor.client.gui;

import com.irtimaled.bbor.client.interop.ClientInterop;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;

public class SettingsScreenButton extends AbstractButton {
    private final SettingsScreen screen;

    public SettingsScreenButton(int x, int y, int width, String label, Screen lastScreen) {
        super(x, y, width, label);
        screen = new SettingsScreen(lastScreen);
    }

    @Override
    public void onPressed() {
        ClientInterop.displayScreen(screen);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
        this.defaultButtonNarrationText(builder);
    }
}
