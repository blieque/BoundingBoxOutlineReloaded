package com.irtimaled.bbor.client.gui;

import com.google.common.hash.Hashing;
import com.irtimaled.bbor.client.interop.ClientInterop;
import com.irtimaled.bbor.client.renderers.RenderHelper;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Consumer;

public class WorldSaveRow extends ControlListEntry implements Comparable<WorldSaveRow> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat();
    private static final ResourceLocation ICON_MISSING = ResourceLocation.withDefaultNamespace("textures/misc/unknown_server.png");
    private static final int ICON_SIZE = 20;
    private final Minecraft client;
    private final LevelSummary worldSummary;
    private final LevelStorageSource saveLoader;
    private final Consumer<ControlListEntry> setSelectedEntry;
    private final ResourceLocation iconLocation;
    private final DynamicTexture icon;

    private File iconFile;
    private long lastClickTime;

    private boolean isFocused;

    WorldSaveRow(LevelSummary worldSummary, LevelStorageSource saveLoader, Consumer<ControlListEntry> setSelectedEntry) {
        this.worldSummary = worldSummary;
        this.saveLoader = saveLoader;
        this.setSelectedEntry = setSelectedEntry;
        this.client = Minecraft.getInstance();
        this.iconLocation = ResourceLocation.withDefaultNamespace("worlds/" + Hashing.sha1().hashUnencodedChars(worldSummary.getLevelId()) + "/icon");
        this.iconFile = worldSummary.getIcon().toFile();
        if (!this.iconFile.isFile()) {
            this.iconFile = null;
        }

        this.icon = this.loadIcon();
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX > this.getX() &&
                mouseX < this.getX() + ControlList.CONTROLS_WIDTH &&
                mouseY > this.getY() &&
                mouseY < this.getY() + this.getControlHeight();
    }

    @Override
    public void setFocused(boolean focused) {
        this.isFocused = focused;
    }

    @Override
    public boolean isFocused() {
        return this.isFocused;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isMouseOver(mouseX, mouseY)) return false;

        this.setSelectedEntry.accept(this);
        if (Util.getMillis() - this.lastClickTime < 250L) {
            done();
        } else {
            this.lastClickTime = Util.getMillis();
        }
        return true;
    }

    @Override
    public void done() {
        String fileName = this.worldSummary.getLevelId();
        LevelStorageSource.LevelStorageAccess worldInfo = null;
        try {
            worldInfo = saveLoader.createAccess(fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            long seed = NbtIo.readCompressed(worldInfo.getLevelPath(LevelResource.LEVEL_DATA_FILE), NbtAccounter.unlimitedHeap())
                    .getCompound("Data")
                    .getCompound("WorldGenSettings").getLong("seed");
            worldInfo.close();
            ClientInterop.saveLoaded(fileName, seed);
        } catch (IOException ignored) {
        }
    }

    private DynamicTexture loadIcon() {
        if (this.iconFile == null || !this.iconFile.isFile()) {
            this.client.getTextureManager().release(this.iconLocation);
            return null;
        }

        try (InputStream stream = new FileInputStream(this.iconFile)) {
            DynamicTexture texture = new DynamicTexture(NativeImage.read(stream));
            this.client.getTextureManager().register(this.iconLocation, texture);
            return texture;
        } catch (Throwable exception) {
            LOGGER.error("Invalid icon for world {}", this.worldSummary.getLevelId(), exception);
            this.iconFile = null;
            return null;
        }
    }

    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY) {
        String displayName = this.worldSummary.getLevelName();
        String details = this.worldSummary.getLevelId() + " (" + DATE_FORMAT.format(new Date(this.worldSummary.getLastPlayed())) + ")";

        int x = this.getX();
        int y = this.getY();
        ctx.drawString(this.client.font, displayName, (int) (x + ICON_SIZE + 3), (int) (y + 1), 16777215, false);
        ctx.drawString(this.client.font, details, (int) (x + ICON_SIZE + 3), (int) (y + 1 + this.client.font.lineHeight + 1), 8421504, false);
//        this.client.getTextureManager().bindTexture(this.icon != null ? this.iconLocation : ICON_MISSING);
        RenderHelper.enableBlend();
        ctx.blit(
            RenderType::guiTextured,
            this.icon != null ? this.iconLocation : ICON_MISSING,
            x,
            y,
            0.0F,
            0.0F,
            ICON_SIZE,
            ICON_SIZE,
            32,
            32
        );
        RenderHelper.disableBlend();
    }

    @Override
    public void filter(String lowerValue) {
        super.setVisible(lowerValue.isEmpty() ||
                this.worldSummary.getLevelName().toLowerCase().contains(lowerValue) ||
                this.worldSummary.getLevelId().toLowerCase().contains(lowerValue));
    }

    @Override
    public void close() {
        if (this.icon != null) {
            this.icon.close();
        }
    }

    @Override
    public int compareTo(WorldSaveRow other) {
        return this.worldSummary.compareTo(other.worldSummary);
    }
}
