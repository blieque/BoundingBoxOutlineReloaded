package com.irtimaled.bbor.client.interop;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BedrockCeilingHelper {
    public static boolean isBedrock(int x, int y, int z){
        BlockPos pos = new BlockPos(x, y, z);
        BlockState blockState = Minecraft.getInstance().level.getBlockState(pos);
        return blockState == Blocks.BEDROCK.defaultBlockState();
    }

    public static boolean chunkLoaded(int chunkX, int chunkZ) {
        return Minecraft.getInstance().level.getChunkSource().hasChunk(chunkX, chunkZ);
    }

//    public static Random getRandomForChunk(int chunkX, int chunkZ) {
//        ChunkRandom random = new ChunkRandom(new SimpleRandom());
//        random.setTerrainSeed(chunkX, chunkZ);
//        return random;
//    }
}

