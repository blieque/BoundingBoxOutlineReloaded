package com.irtimaled.bbor.client.renderers;

import com.irtimaled.bbor.client.Camera;
import com.irtimaled.bbor.client.models.Point;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.world.phys.AABB;

/**
 * Intended to be reused. This class is not thread-safe.
 */
public class RenderingContext {

    private final ByteBufferBuilder quadBuffAllocatorNonMasked = new ByteBufferBuilder(2097152);
    private final ByteBufferBuilder quadBuffAllocatorMasked = new ByteBufferBuilder(2097152);
    private final ByteBufferBuilder lineBuffAllocator = new ByteBufferBuilder(2097152);

    private BufferBuilder quadBufferBuilderNonMasked;
    private BufferBuilder quadBufferBuilderMasked;
    private BufferBuilder lineBufferBuilder;

    private boolean isFreshBuffers = true;
    private VertexBuffer quadBufferNonMaskedUploaded = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
    private boolean quadBufferNonMaskedUploadedEmpty = true;
    private VertexBuffer quadBufferMaskedUploaded = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
    private boolean quadBufferMaskedUploadedEmpty = true;
    private VertexBuffer lineBufferUploaded = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
    private boolean lineBufferUploadedEmpty = true;

    private long quadNonMaskedCount;
    private long quadMaskedCount;
    private long lineCount;

    private long lastBuildStartTime = System.nanoTime();
    private long lastBuildDurationNanos;
    private long lastRenderDurationNanos;

    private volatile double baseX;
    private volatile double baseY;
    private volatile double baseZ;

    public RenderingContext() {
        reset();
    }

    public void reset() {
        this.baseX = Camera.getX();
        this.baseY = Camera.getY();
        this.baseZ = Camera.getZ();

        this.quadNonMaskedCount = 0;
        this.quadMaskedCount = 0;
        this.lineCount = 0;
    }

    public void hardReset() {
        reset();
        if (!isFreshBuffers) {
            this.lineBufferUploaded.close();
            this.quadBufferMaskedUploaded.close();
            this.quadBufferNonMaskedUploaded.close();
            this.lineBufferUploaded = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
            this.quadBufferMaskedUploaded = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
            this.quadBufferNonMaskedUploaded = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
        }
    }

    public double getBaseX() {
        return this.baseX;
    }

    public double getBaseY() {
        return this.baseY;
    }

    public double getBaseZ() {
        return this.baseZ;
    }

    public void beginBatch() {
        lastBuildStartTime = System.nanoTime();
        quadBufferBuilderMasked = new BufferBuilder(quadBuffAllocatorMasked, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        quadBufferBuilderNonMasked = new BufferBuilder(quadBuffAllocatorNonMasked, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        lineBufferBuilder = new BufferBuilder(lineBuffAllocator, VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
    }

    public void drawSolidBox(AABB box, Color color, int alpha, boolean mask, boolean sameX, boolean sameY, boolean sameZ) {
        final float minX = (float) (box.minX - baseX);
        final float minY = (float) (box.minY - baseY);
        final float minZ = (float) (box.minZ - baseZ);
        final float maxX = (float) (box.maxX - baseX);
        final float maxY = (float) (box.maxY - baseY);
        final float maxZ = (float) (box.maxZ - baseZ);
        final int red = color.getRed();
        final int green = color.getGreen();
        final int blue = color.getBlue();

        final BufferBuilder bufferBuilder = mask ? quadBufferBuilderMasked : quadBufferBuilderNonMasked;

        if (!sameX && !sameZ) {
            if (mask) quadMaskedCount++;
            else quadNonMaskedCount++;
            bufferBuilder.addVertex(minX, minY, minZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(maxX, minY, minZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(maxX, minY, maxZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(minX, minY, maxZ).setColor(red, green, blue, alpha);
            if (!sameY) {
                if (mask) quadMaskedCount++;
                else quadNonMaskedCount++;
                bufferBuilder.addVertex(minX, maxY, minZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(minX, maxY, maxZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(maxX, maxY, maxZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(maxX, maxY, minZ).setColor(red, green, blue, alpha);
            }
        }

        if (!sameX && !sameY) {
            if (mask) quadMaskedCount++;
            else quadNonMaskedCount++;
            bufferBuilder.addVertex(minX, minY, minZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(minX, maxY, minZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(maxX, maxY, minZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(maxX, minY, minZ).setColor(red, green, blue, alpha);
            if (!sameZ) {
                if (mask) quadMaskedCount++;
                else quadNonMaskedCount++;
                bufferBuilder.addVertex(minX, minY, maxZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(maxX, minY, maxZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(maxX, maxY, maxZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(minX, maxY, maxZ).setColor(red, green, blue, alpha);
            }
        }

        if (!sameY && !sameZ) {
            if (mask) quadMaskedCount++;
            else quadNonMaskedCount++;
            bufferBuilder.addVertex(minX, minY, minZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(minX, minY, maxZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(minX, maxY, maxZ).setColor(red, green, blue, alpha);
            bufferBuilder.addVertex(minX, maxY, minZ).setColor(red, green, blue, alpha);
            if (!sameX) {
                if (mask) quadMaskedCount++;
                else quadNonMaskedCount++;
                bufferBuilder.addVertex(maxX, minY, minZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(maxX, maxY, minZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(maxX, maxY, maxZ).setColor(red, green, blue, alpha);
                bufferBuilder.addVertex(maxX, minY, maxZ).setColor(red, green, blue, alpha);
            }
        }
    }

    public void drawFilledFace(Point point1, Point point2, Point point3, Point point4, Color color, int alpha, boolean mask) {
        if (mask) quadMaskedCount++;
        else quadNonMaskedCount++;

        final BufferBuilder bufferBuilder = mask ? quadBufferBuilderMasked : quadBufferBuilderNonMasked;

        final float x1 = (float) (point1.getX() - baseX);
        final float y1 = (float) (point1.getY() - baseY);
        final float z1 = (float) (point1.getZ() - baseZ);
        bufferBuilder.addVertex(x1, y1, z1).setColor(color.getRed(), color.getGreen(), color.getBlue(), alpha);

        final float x2 = (float) (point2.getX() - baseX);
        final float y2 = (float) (point2.getY() - baseY);
        final float z2 = (float) (point2.getZ() - baseZ);
        bufferBuilder.addVertex(x2, y2, z2).setColor(color.getRed(), color.getGreen(), color.getBlue(), alpha);

        final float x3 = (float) (point3.getX() - baseX);
        final float y3 = (float) (point3.getY() - baseY);
        final float z3 = (float) (point3.getZ() - baseZ);
        bufferBuilder.addVertex(x3, y3, z3).setColor(color.getRed(), color.getGreen(), color.getBlue(), alpha);

        final float x4 = (float) (point4.getX() - baseX);
        final float y4 = (float) (point4.getY() - baseY);
        final float z4 = (float) (point4.getZ() - baseZ);
        bufferBuilder.addVertex(x4, y4, z4).setColor(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    public void drawLine(Point startPoint, Point endPoint, Color color, int alpha) {
        lineCount++;

        lineBufferBuilder
                .addVertex((float) (startPoint.getX() - baseX),
                        (float) (startPoint.getY() - baseY),
                        (float) (startPoint.getZ() - baseZ))
                .setColor(color.getRed(), color.getGreen(), color.getBlue(), alpha)
        ;
        lineBufferBuilder
                .addVertex((float) (endPoint.getX() - baseX),
                        (float) (endPoint.getY() - baseY),
                        (float) (endPoint.getZ() - baseZ))
                .setColor(color.getRed(), color.getGreen(), color.getBlue(), alpha)
        ;
    }

    public void endBatch() {
        isFreshBuffers = false;

        CompletableFuture<?>[] futures = new CompletableFuture[3];

        final Executor executor = command -> {
            if (RenderSystem.isOnRenderThread()) command.run();
            else RenderSystem.recordRenderCall(command::run);
        };

        final MeshData quadBufferMasked = this.quadBufferBuilderMasked.build();
        quadBufferMaskedUploadedEmpty = quadBufferMasked == null;
        futures[0] = CompletableFuture.runAsync(() -> {
            if (!quadBufferMaskedUploadedEmpty) {
                quadBufferMaskedUploaded.bind();
                quadBufferMaskedUploaded.upload(quadBufferMasked);
                VertexBuffer.unbind();
            }
        }, executor);

        final MeshData quadBufferNonMasked = this.quadBufferBuilderNonMasked.build();
        quadBufferNonMaskedUploadedEmpty = quadBufferNonMasked == null;
        futures[1] = CompletableFuture.runAsync(() -> {
            if (!quadBufferNonMaskedUploadedEmpty) {
                quadBufferNonMaskedUploaded.bind();
                quadBufferNonMaskedUploaded.upload(quadBufferNonMasked);
                VertexBuffer.unbind();
            }
        }, executor);

        final MeshData lineBuffer = this.lineBufferBuilder.build();
        lineBufferUploadedEmpty = lineBuffer == null;
        futures[2] = CompletableFuture.runAsync(() -> {
            if (!lineBufferUploadedEmpty) {
                lineBufferUploaded.bind();
                lineBufferUploaded.upload(lineBuffer);
                VertexBuffer.unbind();
            }
        }, executor);

        CompletableFuture.allOf(futures).join();
        lastBuildDurationNanos = System.nanoTime() - lastBuildStartTime;
    }

    public void doDrawing(PoseStack stack) {
        long startTime = System.nanoTime();

        final PoseStack.Pose top = stack.last();
        System.out.println("BBOR: doDrawing()");

        RenderSystem.depthMask(true);
        if (!lineBufferUploadedEmpty) {
            lineBufferUploaded.bind();
            // MAYBE
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
            lineBufferUploaded.drawWithShader(
                top.pose(),
                RenderSystem.getProjectionMatrix(),
                null
            );
        }
        if (!quadBufferMaskedUploadedEmpty) {
            quadBufferMaskedUploaded.bind();
            // MAYBE
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
            quadBufferMaskedUploaded.drawWithShader(
                top.pose(),
                RenderSystem.getProjectionMatrix(),
                null
            );
        }

        RenderSystem.depthMask(false);
        if (!quadBufferNonMaskedUploadedEmpty) {
            quadBufferNonMaskedUploaded.bind();
            // MAYBE
            RenderSystem.setShader(CoreShaders.POSITION_COLOR);
            quadBufferNonMaskedUploaded.drawWithShader(
                top.pose(),
                RenderSystem.getProjectionMatrix(),
                null
            );
        }

        VertexBuffer.unbind();
        RenderSystem.depthMask(true);

        this.lastRenderDurationNanos = System.nanoTime() - startTime;
    }

    public String debugString() {
        return String.format("Statistics: Filled faces: %d+%d Lines: %d @ (%.2fms Build, %.2fms Draw)",
                quadMaskedCount, quadNonMaskedCount, lineCount,
                lastBuildDurationNanos / 1_000_000.0, lastRenderDurationNanos / 1_000_000.0);
    }

}
