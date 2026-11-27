package com.irtimaled.bbor.client.interop;

import com.irtimaled.bbor.client.config.ConfigManager;
import com.irtimaled.bbor.client.config.HexColor;
import com.irtimaled.bbor.client.config.Setting;
import com.irtimaled.bbor.common.models.Coords;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class FlowerForestHelper {

    private static final Map<BlockState, Setting<HexColor>> flowerColorMap = new HashMap<>();

    private static BlockStateProvider blockStateProvider;

    private static volatile long seed = 0;

    static {
        flowerColorMap.put(Blocks.DANDELION.defaultBlockState(), ConfigManager.colorFlowerForestDandelion);
        flowerColorMap.put(Blocks.POPPY.defaultBlockState(), ConfigManager.colorFlowerForestPoppy);
        flowerColorMap.put(Blocks.ALLIUM.defaultBlockState(), ConfigManager.colorFlowerForestAllium);
        flowerColorMap.put(Blocks.AZURE_BLUET.defaultBlockState(), ConfigManager.colorFlowerForestAzureBluet);
        flowerColorMap.put(Blocks.RED_TULIP.defaultBlockState(), ConfigManager.colorFlowerForestRedTulip);
        flowerColorMap.put(Blocks.ORANGE_TULIP.defaultBlockState(), ConfigManager.colorFlowerForestOrangeTulip);
        flowerColorMap.put(Blocks.WHITE_TULIP.defaultBlockState(), ConfigManager.colorFlowerForestWhiteTulip);
        flowerColorMap.put(Blocks.PINK_TULIP.defaultBlockState(), ConfigManager.colorFlowerForestPinkTulip);
        flowerColorMap.put(Blocks.OXEYE_DAISY.defaultBlockState(), ConfigManager.colorFlowerForestOxeyeDaisy);
        flowerColorMap.put(Blocks.CORNFLOWER.defaultBlockState(), ConfigManager.colorFlowerForestCornflower);
        flowerColorMap.put(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), ConfigManager.colorFlowerForestLilyOfTheValley);

        // TODO [VanillaCopy] net.minecraft.world.gen.feature.VegetationConfiguredFeatures.FLOWER_FLOWER_FOREST
        final PlacedFeature placedFeature = new RandomPatchConfiguration(
                96,
                6,
                2,
                PlacementUtils.onlyWhenEmpty(
                        Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(
                                new NoiseProvider(
                                        2345L,
                                        new NormalNoise.NoiseParameters(0, 1.0),
                                        0.020833334F,
                                        List.of(
                                                Blocks.DANDELION.defaultBlockState(),
                                                Blocks.POPPY.defaultBlockState(),
                                                Blocks.ALLIUM.defaultBlockState(),
                                                Blocks.AZURE_BLUET.defaultBlockState(),
                                                Blocks.RED_TULIP.defaultBlockState(),
                                                Blocks.ORANGE_TULIP.defaultBlockState(),
                                                Blocks.WHITE_TULIP.defaultBlockState(),
                                                Blocks.PINK_TULIP.defaultBlockState(),
                                                Blocks.OXEYE_DAISY.defaultBlockState(),
                                                Blocks.CORNFLOWER.defaultBlockState(),
                                                Blocks.LILY_OF_THE_VALLEY.defaultBlockState()
                                        )
                                )
                        )
                )
        ).feature().value();
        final var configuredFeature = (ConfiguredFeature<SimpleBlockConfiguration, SimpleBlockFeature>) placedFeature.feature().value();
        blockStateProvider = configuredFeature.config().toPlace();
    }

    public static Setting<HexColor> getFlowerColorAtPos(Coords coords) {
        int x = coords.getX();
        int z = coords.getZ();
        BlockState blockState = blockStateProvider.getState(new SingleThreadedRandomSource(seed), new BlockPos(x, coords.getY(), z));
        return flowerColorMap.get(blockState);
    }

    public static boolean canGrowFlower(int x, int y, int z) {
        return Minecraft.getInstance().level.getBlockState(new BlockPos(x, y, z)).getBlock() == Blocks.GRASS_BLOCK;
    }
}
