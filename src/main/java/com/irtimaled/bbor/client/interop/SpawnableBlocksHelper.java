package com.irtimaled.bbor.client.interop;

import com.irtimaled.bbor.client.config.ConfigManager;
import com.irtimaled.bbor.common.models.Coords;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SpawnableBlocksHelper {
//    private static final EntityType entityType = EntityType.Builder.create(SpawnGroup.MONSTER)
//            .setDimensions(0f, 0f).disableSaving().build(null);

    public static void findSpawnableBlocks(Coords coords, int width, int height, BlockProcessor blockProcessor) {
        int blockX = coords.getX();
        int minX = blockX - width;
        int maxX = blockX + width + 1;

        int blockZ = coords.getZ();
        int minZ = blockZ - width;
        int maxZ = blockZ + width + 1;

        int blockY = coords.getY();
        int minY = Math.max(1, blockY - height);
        int maxY = Math.min(255, blockY + height);

        Level world = Minecraft.getInstance().level;
        for (int x = minX; x < maxX; x++) {
            for (int z = minZ; z < maxZ; z++) {
                BlockState upperBlockState = world.getBlockState(new BlockPos(x, minY - 1, z));
                for (int y = Math.max(1, minY); y < maxY; y++) {
                    BlockState spawnBlockState = upperBlockState;
                    BlockPos pos = new BlockPos(x, y, z);
                    upperBlockState = world.getBlockState(pos);
                    if (isSpawnable(world, pos, spawnBlockState, upperBlockState)) {
                        blockProcessor.process(pos);
                    }
                }
            }
        }
    }

    private static final ConcurrentHashMap<Biome, Boolean> isNether = new ConcurrentHashMap<>();

    public static boolean isSpawnable(Level world, BlockPos pos, BlockState spawnBlockState, BlockState upperBlockState) {
        VoxelShape collisionShape = upperBlockState.getCollisionShape(world, pos);
        if (!upperBlockState.isSignalSource() &&
                !upperBlockState.is(BlockTags.RAILS) &&
                collisionShape.max(Direction.Axis.Y) <= 0 &&
                upperBlockState.getFluidState().isEmpty() &&
                (world.getBrightness(LightLayer.BLOCK, pos) <= ConfigManager.spawnableBlocksSafeLight.get()) &&
                !Block.isFaceFull(collisionShape, Direction.UP)
        ) {
            final Holder<Biome> biomeRegistryEntry = world.getBiome(pos);
            Biome biome = biomeRegistryEntry.value();
            final boolean isNether = SpawnableBlocksHelper.isNether.computeIfAbsent(biome, biome1 -> {
                final MobSpawnSettings spawnSettings = biome.getMobSettings();
                final List<MobSpawnSettings.SpawnerData> entries = spawnSettings.getMobs(MobCategory.MONSTER).unwrap();
                for (MobSpawnSettings.SpawnerData entry : entries) {
                    if (entry.type.getBaseClass() == ZombifiedPiglin.class) return true;
                }
                return false;
            });
            final ResourceLocation id = biomeRegistryEntry.unwrapKey().get().location();
            return spawnBlockState.isValidSpawn(world, pos.below(), isNether ? EntityType.ZOMBIFIED_PIGLIN : EntityType.ZOMBIE) &&
                    (id == null || !id.equals(ResourceLocation.withDefaultNamespace("mushroom_fields")) &&
                            !id.equals(ResourceLocation.withDefaultNamespace("deep_dark")));
        }
        return false;
    }
}
