package com.irtimaled.bbor.common.models;

import com.irtimaled.bbor.common.ReflectionHelper;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class DimensionId {
    private static final Function<DimensionType, Optional<ResourceKey<DimensionType>>> getRegistryKey =
            ReflectionHelper.getPrivateFieldGetter(DimensionType.class, Optional.class);
    private static final Map<ResourceLocation, ResourceKey<Level>> typeMap = new HashMap<>();
    private static final Map<ResourceLocation, DimensionId> dimensionIdMap = new HashMap<>();

    public static DimensionId from(ResourceKey<Level> registryKey) {
        ResourceLocation value = registryKey.location();
        typeMap.put(value, registryKey);
        return from(value);
    }

    public static DimensionId from(ResourceLocation value) {
        return dimensionIdMap.computeIfAbsent(value, DimensionId::new);
    }

    public static DimensionId OVERWORLD = DimensionId.from(Level.OVERWORLD);
    public static DimensionId NETHER = DimensionId.from(Level.NETHER);

    private final ResourceLocation value;

    public DimensionId(ResourceLocation value) {
        this.value = value;
    }

    public ResourceLocation getValue() {
        return value;
    }

    public ResourceKey<Level> getDimensionType() {
        return typeMap.get(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
