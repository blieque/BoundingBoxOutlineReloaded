package com.irtimaled.bbor.client.interop;

import com.irtimaled.bbor.common.EventBus;
import com.irtimaled.bbor.common.ReflectionHelper;
import com.irtimaled.bbor.common.events.StructuresLoaded;
import com.irtimaled.bbor.common.models.DimensionId;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.LegacyStructureDataHandler;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;

class NBTStructureLoader {
    private final DimensionId dimensionId;
    private final Set<String> loadedChunks = new HashSet<>();

    private LegacyStructureDataHandler legacyStructureDataUtil = null;
    private LevelStorageSource.LevelStorageAccess saveHandler = null;
    private Path chunkSaveLocation = null;
    private ChunkLoader chunkLoader;

    NBTStructureLoader(DimensionId dimensionId, LevelStorageSource.LevelStorageAccess saveHandler, Path worldDirectory) {
        this.dimensionId = dimensionId;
        this.configure(saveHandler, worldDirectory);
    }

    void clear() {
        this.legacyStructureDataUtil = null;
        this.chunkSaveLocation = null;
        this.loadedChunks.clear();
        close(this.saveHandler, this.chunkLoader);
        this.saveHandler = null;
        this.chunkLoader = null;
    }

    private void close(AutoCloseable... closeables) {
        for (AutoCloseable closeable : closeables) {
            if(closeable == null) continue;
            try {
                closeable.close();
            } catch (Exception ignored) {
            }
        }
    }

    void configure(LevelStorageSource.LevelStorageAccess saveHandler, Path worldDirectory) {
        this.saveHandler = saveHandler;
        if (worldDirectory != null) {
            this.chunkSaveLocation = DimensionType.getStorageFolder(this.dimensionId.getDimensionType(), worldDirectory).resolve("region");
            this.chunkLoader = new ChunkLoader(this.chunkSaveLocation);
        }
    }

    private LegacyStructureDataHandler getLegacyStructureDataUtil() {
        if (this.legacyStructureDataUtil == null) {
            Path dataFolder = this.saveHandler.getDimensionPath(Level.OVERWORLD).resolve("data");
            this.legacyStructureDataUtil = LegacyStructureDataHandler.getLegacyStructureHandler(
                dimensionId.getDimensionType(),
                new DimensionDataStorage(
                    dataFolder,
                    Minecraft.getInstance().getFixerUpper(),
                    Minecraft.getInstance().level.registryAccess()
                )
            );
        }
        return this.legacyStructureDataUtil;
    }

    private CompoundTag loadStructureStarts(int chunkX, int chunkZ) {
        try {
            CompoundTag compound = this.chunkLoader.readChunk(chunkX, chunkZ);
            if (compound == null) return null;
            int dataVersion = compound.contains("DataVersion", 99) ? compound.getInt("DataVersion") : -1;
            if (dataVersion < 1493) {
                if (compound.getCompound("Level").getBoolean("hasLegacyStructureData")) {
                    compound = getLegacyStructureDataUtil().updateFromLegacy(compound);
                }
            }
            return compound.getCompound("Level").getCompound("Structures").getCompound("Starts");
        } catch (IOException ignored) {
        }
        return null;
    }

    void loadStructures(int chunkX, int chunkZ) {
        if (saveHandler == null) return;

        if (!loadedChunks.add(String.format("%s,%s", chunkX, chunkZ))) return;

        CompoundTag structureStarts = loadStructureStarts(chunkX, chunkZ);
        if (structureStarts == null || structureStarts.size() == 0) return;

        Map<String, StructureStart> structureStartMap = new HashMap<>();
        for (String key : structureStarts.getAllKeys()) {
            CompoundTag compound = structureStarts.getCompound(key);
            if (compound.contains("BB")) {
                structureStartMap.put(key, new SimpleStructureStart(compound));
            }
        }

        EventBus.publish(new StructuresLoaded(structureStartMap, dimensionId));
    }

    private static class SimpleStructureStart extends StructureStart {
        private final BoundingBox parsedBoundingBox;

        SimpleStructureStart(CompoundTag compound) {
            super(null,
                    new ChunkPos(0, 0),
                    0,
                    new PiecesContainer(createList(compound)));

            this.parsedBoundingBox = create(compound.getIntArray("BB"));
        }

        private static List<StructurePiece> createList(CompoundTag compound) {
            final ArrayList<StructurePiece> pieces = new ArrayList<>();
            ListTag children = compound.getList("Children", 10);
            for (int index = 0; index < children.size(); ++index) {
                CompoundTag child = children.getCompound(index);
                if (child.contains("BB")) pieces.add(new SimpleStructurePiece(child));
            }
            return pieces;
        }

        private static BoundingBox create(int[] compound) {
            if (compound.length == 6)
                return new BoundingBox(compound[0], compound[1], compound[2], compound[3], compound[4], compound[5]);
            else
                return new BoundingBox(0, 0, 0, 0, 0, 0);
        }

        @Override
        public void placeInChunk(WorldGenLevel world, StructureManager structureAccessor, ChunkGenerator chunkGenerator, net.minecraft.util.RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos) {
        }

        @Override
        public BoundingBox getBoundingBox() {
            return this.parsedBoundingBox;
        }
    }

    private static class SimpleStructurePiece extends StructurePiece {
        SimpleStructurePiece(CompoundTag compound) {
            super(null, compound);
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag nbt) {
        }

        @Override
        public void postProcess(WorldGenLevel world, StructureManager structureAccessor, ChunkGenerator chunkGenerator, RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        }
    }

    private static class ChunkLoader implements AutoCloseable {
        private static final BiFunction<Path, Boolean, RegionFileStorage> creator =
                ReflectionHelper.getPrivateInstanceBuilder(RegionFileStorage.class, Path.class, boolean.class);

        private final RegionFileStorage regionFileCache;

        public ChunkLoader(Path file) {
            this.regionFileCache = creator.apply(file, false);
        }

        public CompoundTag readChunk(int chunkX, int chunkZ) throws IOException {
            if (regionFileCache == null) return null;
            return regionFileCache.read(new ChunkPos(chunkX, chunkZ));
        }

        public void close() throws IOException {
            if (regionFileCache == null) return;
            regionFileCache.close();
        }
    }
}
