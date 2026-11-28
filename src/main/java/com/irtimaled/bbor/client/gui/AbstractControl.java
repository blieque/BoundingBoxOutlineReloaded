package com.irtimaled.bbor.client.gui;

import java.awt.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;

abstract class AbstractControl extends AbstractButton implements IControl {
    private static final int PADDING = 4;
    protected final Minecraft minecraft;

    AbstractControl(int x, int y, int width, String name) {
        super(x, y, width, 20, Component.literal(name));
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(GuiGraphicsExtractor ctx, int mouseX, int mouseY) {
        super.extractRenderState(ctx, mouseX, mouseY, 0f);
    }

    public int getControlHeight() {
        return this.height + PADDING;
    }

    public int getControlWidth() {
        return this.width + PADDING;
    }

    public void renderString(GuiGraphicsExtractor ctx, Font textRenderer, int color) {
        if (active) renderBackground(ctx);
        super.renderString(ctx, textRenderer, color);
    }

    protected void renderBackground(GuiGraphicsExtractor ctx) {
    }

    @Override
    public boolean isVisible() {
        return this.visible;
    }

    public void filter(String lowerValue) {
        String lowerString = this.getMessage().getString().toLowerCase();
        this.visible = lowerValue.equals("") ||
                lowerString.startsWith(lowerValue) ||
                lowerString.contains(" " + lowerValue);
    }

    void drawRectangle(GuiGraphicsExtractor ctx, int left, int top, int right, int bottom, Color color) {
        ctx.fill(left, top, right, bottom, color.getRGB());
    }

    @Override
    public void clearFocus() {
        this.setFocused(false);
    }

    @Override
    public void press() {
    }
}
