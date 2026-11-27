package com.irtimaled.bbor.client.interop;

import net.minecraft.core.BlockPos;

@FunctionalInterface
public interface BlockProcessor {
    void process(BlockPos blockPos);
}
