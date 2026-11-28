package com.irtimaled.bbor.common.models;

import com.irtimaled.bbor.common.ReflectionHelper;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class DimensionId {
    private static final Function<DimensionType, Optional<ResourceKey<DimensionType>>> getRegistryKey =
            ReflectionHelper.getPrivateFieldGetter(DimensionType.class, Optional.class);
    private static final Map<Identifier, ResourceKey<Level>> typeMap = new HashMap<>();
    private static final Map<Identifier, DimensionId> dimensionIdMap = new HashMap<>();

    public static DimensionId from(ResourceKey<Level> registryKey) {
        Identifier value = registryKey.location();
        typeMap.put(value, registryKey);
        return from(value);
    }

    public static DimensionId from(Identifier value) {
        return dimensionIdMap.computeIfAbsent(value, DimensionId::new);
    }

    public static DimensionId OVERWORLD = DimensionId.from(Level.OVERWORLD);
    public static DimensionId NETHER = DimensionId.from(Level.NETHER);

    private final Identifier value;

    public DimensionId(Identifier value) {
        this.value = value;
    }

    public Identifier getValue() {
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
