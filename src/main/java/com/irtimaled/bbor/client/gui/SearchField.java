package com.irtimaled.bbor.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class SearchField extends EditBox implements IControl {
    private final ControlList controlList;

    SearchField(Font fontRenderer, int left, int top, int width, int height, ControlList controlList) {
        super(fontRenderer, left, top, width, height, Component.literal(""));

        this.controlList = controlList;
        this.setResponder(text -> this.controlList.filter(removeLeadingSpaces(text.toLowerCase())));
        this.setFormatter((text, id) -> Component.literal(removeLeadingSpaces(text)).getVisualOrderText());
        this.setFocused(true);
    }

    private String removeLeadingSpaces(String text) {
        return text.replaceFirst("^\\s++", "");
    }

    @Override
    public void render(GuiGraphicsExtractor ctx, int mouseX, int mouseY) {
        this.extractRenderState(ctx, mouseX, mouseY, 0f);
    }

    @Override
    public boolean isVisible() {
        return super.isVisible();
    }
}
