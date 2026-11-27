package com.irtimaled.bbor.mixin.client.access;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;

@Mixin(ConduitBlockEntity.class)
public interface IConduitBlockEntity {

    @Accessor
    List<BlockPos> getEffectBlocks();

}
