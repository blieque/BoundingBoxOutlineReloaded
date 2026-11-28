package com.irtimaled.bbor.common.messages.servux;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.util.Util;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

public class RegistryUtil {
    static final RegistryAccess.Frozen REGISTRY_MANAGER;

    static {
        final ExecutorService executorService = Executors.newSingleThreadExecutor();

        try {
            PackRepository resourcePackManager = ServerPacksSource.createVanillaTrustedRepository();
            WorldLoader.PackConfig dataPacks = new WorldLoader.PackConfig(resourcePackManager, WorldDataConfiguration.DEFAULT, false, true);
            WorldLoader.InitConfig serverConfig = new WorldLoader.InitConfig(dataPacks, Commands.CommandSelection.INTEGRATED, 2);
            // DO NOT CONVERT THIS TO LAMBDA DUE TO FREEZES
            CompletableFuture<WorldCreationContext> completableFuture = WorldLoader.load(
                    serverConfig,
                    context -> new WorldLoader.DataLoadOutput<>(
                            new WorldCreationSettings(
                                    new WorldGenSettings(WorldOptions.defaultWithRandomSeed(), WorldPresets.createNormalWorldDimensions(context.datapackWorldgen())), context.dataConfiguration()
                            ),
                            context.datapackDimensions()
                    ),
                    new WorldLoader.ResultFactory<WorldCreationSettings, WorldCreationContext>() { // DO NOT CONVERT THIS TO LAMBDA DUE TO FREEZES
                        @Override
                        public WorldCreationContext create(CloseableResourceManager resourceManager, ReloadableServerResources dataPackContents, LayeredRegistryAccess<RegistryLayer> combinedDynamicRegistries, WorldCreationSettings generatorOptions) {
                            resourceManager.close();
                            return new WorldCreationContext(generatorOptions.worldGenSettings(), combinedDynamicRegistries, dataPackContents, generatorOptions.dataConfiguration());
                        }
                    },
                    Util.backgroundExecutor(),
                    executorService
            );
            final WorldCreationContext holder = completableFuture.join();
            REGISTRY_MANAGER = holder.worldgenLoadContext();
        } finally {
            executorService.shutdown();
        }
    }

    record WorldCreationSettings(WorldGenSettings worldGenSettings, WorldDataConfiguration dataConfiguration) {
    }

    public static void init() {
    }

}
