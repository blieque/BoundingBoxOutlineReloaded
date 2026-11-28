package com.irtimaled.bbor.client.gui;

import com.irtimaled.bbor.Versions;
import com.irtimaled.bbor.client.interop.ClientInterop;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class ListScreen extends Screen {
    private final Screen lastScreen;
    private static final String version = Versions.build;

    private Button doneButton;
    private ControlList controlList;
    private SearchField searchField;

    ListScreen(Screen lastScreen) {
        super(Component.literal("Bounding Box Outline Reloaded"));
        this.lastScreen = lastScreen;
    }

    protected void onDoneClicked() {
        ClientInterop.displayScreen(lastScreen);
    }

    @Override
    protected void init() {
        this.controlList = this.buildList(48, this.height - 28);
        this.searchField = new SearchField(this.font, this.width / 2 - 100, 22, 200, 20, this.controlList);
//        this.doneButton = new ButtonWidget(this.width / 2 - 100, this.height - 24, 200, 20, Text.translatable("gui.done"), buttonWidget -> onDoneClicked(), Supplier::get);
        this.doneButton = Button
                .builder(Component.translatable("gui.done"), button -> onDoneClicked())
                .bounds(this.width / 2 - 100, this.height - 24, 200, 20)
                .build();

        this.addRenderableWidget(this.searchField);
        ((List<GuiEventListener>) this.children()).add(this.controlList);
        this.addRenderableWidget(this.doneButton);
    }

    protected abstract ControlList buildList(int top, int bottom);

    @Override
    public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float unknown) {
        extractRenderState(ctx, mouseX, mouseY);
    }


    protected void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY) {
        RenderSystem.assertOnRenderThread();
        this.renderBackground(ctx, mouseX, mouseY, 0);
        this.controlList.render(ctx, mouseX, mouseY);

        ctx.drawCenteredString(this.font, this.title, this.width / 2, 8, 16777215);
        this.searchField.render(ctx, mouseX, mouseY);
        this.doneButton.render(ctx, mouseX, mouseY, 0f);

        int left = this.width - this.font.width(version) - 2;
        int top = this.height - 10;
        ctx.drawString(this.font, version, left, top, -10658467);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return super.keyPressed(key, scanCode, modifiers) || this.searchField.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return this.searchField.charTyped(character, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollAmount, double verticalAmount) {
        return this.controlList.mouseScrolled(mouseX, mouseY, scrollAmount, verticalAmount);
    }

    @Override
    public void removed() {
        this.controlList.close();
    }

    protected void setCanExit(boolean canExit) {
        this.doneButton.active = canExit;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (GuiEventListener control : this.children()) {
            if (control.mouseClicked(mouseX, mouseY, button)) {
                GuiEventListener focused = getFocused();
                if (focused instanceof IFocusableControl && focused != control) {
                    ((IFocusableControl) focused).clearFocus();
                }
                this.setFocused(control);
                if (button == 0) this.setDragging(true);
                return true;
            }
        }
        return false;
    }
}
