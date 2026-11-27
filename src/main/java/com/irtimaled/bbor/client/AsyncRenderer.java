package com.irtimaled.bbor.client;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.irtimaled.bbor.client.config.ConfigManager;
import com.irtimaled.bbor.client.renderers.AbstractRenderer;
import com.irtimaled.bbor.client.renderers.RenderHelper;
import com.irtimaled.bbor.client.renderers.RenderingContext;
import com.irtimaled.bbor.common.models.AbstractBoundingBox;
import com.irtimaled.bbor.common.models.DimensionId;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

public class AsyncRenderer {

    private static final Logger LOGGER = LoggerFactory.getLogger("BBOR AsyncRenderer");

    private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(
            new ThreadFactoryBuilder().setNameFormat("BBOR Building Thread").setDaemon(true).build()
    );

    private static final RenderingContext DEFAULT = new RenderingContext();

    private static final RenderingContext[] asyncContexts = new RenderingContext[] {
            new RenderingContext(),
            new RenderingContext(),
    };
    private static int currentAsyncContext = -1;
    private static CompletableFuture<Void> buildingFuture = null;
    private static boolean lastActive = false;
    private static boolean toDiscardBuild = false;
    private static long lastBuildTime = System.currentTimeMillis();
    private static AtomicLong lastDurationNanos = new AtomicLong(0L);
    private static DimensionId lastDimID = null;
    private static RenderingContext lastCtx;
    private static volatile List<AbstractBoundingBox> syncRenders = List.of();
    private static final AtomicInteger runningBuilds = new AtomicInteger();

    static void render(PoseStack matrixStack, DimensionId dimensionId) {
        runCleanup();

        if (!ClientRenderer.getActive()) {
            if (lastActive) {
                lastActive = false;
                DEFAULT.hardReset();
                // invalidate async things
                if (buildingFuture != null || currentAsyncContext != -1) {
                    currentAsyncContext = -1;
                    toDiscardBuild = true;
                }
                if (buildingFuture == null) {
                    for (RenderingContext context : asyncContexts) {
                        context.hardReset();
                    }
                }
            }
            if (runningBuilds.get() == 0) {
                ClientRenderer.doCleanup();
            }
            return;
        }

        lastActive = true;

        long startTime = System.nanoTime();
        RenderHelper.beforeRender();

        final Boolean useAsync = ConfigManager.asyncBuilding.get();
        if (useAsync) {
            final int i = getNextAsyncContext(dimensionId);
            if (i != -1) {
                final RenderingContext ctx = asyncContexts[i];
                draw(matrixStack, ctx);

                buildSyncs(DEFAULT);
                draw(matrixStack, DEFAULT);

                lastCtx = ctx;
            } else {
                lastCtx = null;
            }
        } else {
            // invalidate async things
            currentAsyncContext = -1;
            toDiscardBuild = true;

            final RenderingContext ctx = DEFAULT;

            build0(dimensionId, ctx, true);

            draw(matrixStack, ctx);

            RenderCulling.flushRendering();

            lastCtx = ctx;
        }
        RenderHelper.afterRender();

        lastDurationNanos.set(System.nanoTime() - startTime);
    }

    private static void draw(PoseStack matrixStack, RenderingContext ctx) {
        matrixStack.pushPose();
        matrixStack.translate(
                ctx.getBaseX() - Camera.getX(),
                ctx.getBaseY() - Camera.getY(),
                ctx.getBaseZ() - Camera.getZ()
        );
        ctx.doDrawing(matrixStack);
        matrixStack.popPose();
    }

    private static int getNextAsyncContext(DimensionId dimensionId) {
        if (dimensionId != lastDimID) {
            currentAsyncContext = -1;
            lastDimID = dimensionId;
            toDiscardBuild = true;
        }
        if ((buildingFuture == null || buildingFuture.isDone()) && lastBuildTime + 2000 < System.currentTimeMillis()) {
            lastBuildTime = System.currentTimeMillis();
            RenderingContext ctx = asyncContexts[(currentAsyncContext + 1) % asyncContexts.length];
            buildingFuture = CompletableFuture.runAsync(() -> build0(dimensionId, ctx, false), EXECUTOR)
                    .exceptionallyAsync(throwable -> {
                        LOGGER.error("Error occurred while building buffers async", throwable);
                        Minecraft.getInstance().gui.getChat().addMessage(
                                Component.nullToEmpty("[BBOR] Error occurred while building buffers async, check logs and try re-enabling rendering: " + throwable.toString())
                                        .copy().withStyle(style -> style.withBold(true).withColor(TextColor.fromLegacyFormat(ChatFormatting.RED))));
                        return null;
                    }, Minecraft.getInstance());
        }
        return currentAsyncContext;
    }

    private static void runCleanup() {
        if (buildingFuture != null && buildingFuture.isDone()) {
            if (!toDiscardBuild) {
                currentAsyncContext = (currentAsyncContext + 1) % asyncContexts.length;
            } else {
                toDiscardBuild = false;
            }
            buildingFuture = null;
        }
    }

    private static void build0(DimensionId dimensionId, RenderingContext ctx, boolean onRenderThread) {
        ctx.reset();
        ctx.beginBatch();
        runningBuilds.incrementAndGet();

        try {
            final List<AbstractBoundingBox> boundingBoxes = ClientRenderer.getBoundingBoxes(dimensionId);
            final List<AbstractBoundingBox> syncs = new ObjectArrayList<>();
            RenderCulling.flushPreRendering();
            for (AbstractBoundingBox key : boundingBoxes) {
                AbstractRenderer renderer = key.getRenderer();
                if (renderer != null) {
                    renderer.render(ctx, key);
                    if (key.needSyncRendering()) {
                        if (onRenderThread) renderer.renderSync(ctx, key);
                        else syncs.add(key);
                    }
                }
            }
            syncRenders = syncs;
        } finally {
            runningBuilds.decrementAndGet();
            ctx.endBatch();
        }
    }

    private static void buildSyncs(RenderingContext ctx) {
        ctx.reset();
        ctx.beginBatch();

        try {
            for (AbstractBoundingBox key : syncRenders) {
                AbstractRenderer renderer = key.getRenderer();
                if (renderer != null) {
                    renderer.renderSync(ctx, key);
                }
            }
        } finally {
            ctx.endBatch();
        }
    }

    public static long getLastDurationNanos() {
        return lastDurationNanos.get();
    }

    public static List<String> renderingDebugStrings() {
        final RenderingContext ctx = lastCtx;
        if (ctx == null) {
            return List.of("[BBOR] Preparing rendering...");
        } else {
            if (currentAsyncContext != -1) {
                return List.of("[BBOR] Async: " + ctx.debugString(), "[BBOR] Sync: " + DEFAULT.debugString());
            } else {
                return List.of("[BBOR] " + ctx.debugString());
            }
        }
    }

}
