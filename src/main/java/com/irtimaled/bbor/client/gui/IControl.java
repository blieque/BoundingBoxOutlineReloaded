package com.irtimaled.bbor.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;

interface IControl extends IFocusableControl, GuiEventListener {
    void render(GuiGraphics ctx, int mouseX, int mouseY);

    default void update() {
    }

    boolean isVisible();
}
