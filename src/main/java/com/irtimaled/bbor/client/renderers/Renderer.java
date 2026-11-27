package com.irtimaled.bbor.client.renderers;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.*;

@Deprecated
public class Renderer {
    private final VertexFormat.Mode glMode;

    static Renderer startLines() {
        return new Renderer(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
    }

    static Renderer startLineLoop() {
        return new Renderer(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
    }

    public static Renderer startQuads() {
        return new Renderer(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }

    public static Renderer startTextured() {
        return new Renderer(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
    }

    private static final Tesselator tessellator = Tesselator.getInstance();
    private static BufferBuilder bufferBuilder = null;

    private int red;
    private int green;
    private int blue;
    private int alpha;
    private PoseStack matrixStack;

    private Renderer(VertexFormat.Mode glMode, VertexFormat vertexFormat) {
        bufferBuilder = tessellator.begin(glMode, vertexFormat);
        this.glMode = glMode;
    }

    public Renderer setMatrixStack(PoseStack stack) {
        this.matrixStack = stack;
        matrixStack.pushPose();
        return this;
    }

    public Renderer setColor(Color color) {
        return setColor(color.getRed(), color.getGreen(), color.getBlue())
                .setAlpha(color.getAlpha());
    }

    public Renderer setColor(int red, int green, int blue) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        return this;
    }

    public Renderer setAlpha(int alpha) {
        this.alpha = alpha;
        return this;
    }

    Renderer addPoint(OffsetPoint point) {
        return addPoint(point.getX(), point.getY(), point.getZ());
    }

    public Renderer addPoints(OffsetPoint[] points) {
        Renderer renderer = this;
        for (OffsetPoint point : points) {
            renderer = renderer.addPoint(point);
        }
        return renderer;
    }

    public Renderer addPoint(double x, double y, double z) {
        matrixStack.pushPose();
        pos(x, y, z);
        color();
        end();
        matrixStack.popPose();
        return this;
    }

    public Renderer addPoint(double x, double y, double z, double u, double v) {
        pos(x, y, z);
        tex(u, v);
        color();
        end();
        return this;
    }

    public void render() {
        if (glMode == VertexFormat.Mode.QUADS) {
//            bufferBuilder.sortFrom((float) Camera.getX(), (float) Camera.getY(), (float) Camera.getZ()); // TODO
        }
        BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
        matrixStack.popPose();
    }

    private void pos(double x, double y, double z) {
        bufferBuilder.addVertex(matrixStack.last().pose(), (float) x, (float) y, (float) z);
    }

    private void tex(double u, double v) {
        bufferBuilder.setUv((float) u, (float) v);
    }

    private void color() {
        bufferBuilder.setColor(red / 255F, green / 255F, blue / 255F, alpha / 255F);
    }

    private void end() {
        // bufferBuilder.next();
    }
}
