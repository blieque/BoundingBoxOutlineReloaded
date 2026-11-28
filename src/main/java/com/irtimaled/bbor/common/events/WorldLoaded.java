package com.irtimaled.bbor.common.events;

import com.irtimaled.bbor.common.models.DimensionId;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelData;

public class WorldLoaded {
    private final DimensionId dimensionId;
    private final long seed;
    private final int spawnX;
    private final int spawnZ;

    public WorldLoaded(ServerLevel world) {
        LevelData info = world.getLevelData();
        this.dimensionId = DimensionId.from(world.dimension());
        this.seed = world.getSeed();
        this.spawnX = info.getRespawnData().globalPos().pos().getX();
        this.spawnZ = info.getRespawnData().globalPos().pos().getZ();
    }

    public DimensionId getDimensionId() {
        return dimensionId;
    }

    public long getSeed() {
        return seed;
    }

    public int getSpawnX() {
        return spawnX;
    }

    public int getSpawnZ() {
        return spawnZ;
    }
}
