package com.irtimaled.bbor.mixin.access;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(StructureStart.class)
public interface IStructureStart {

    @Accessor("cachedBoundingBox")
    BoundingBox getBoundingBox1();

}
