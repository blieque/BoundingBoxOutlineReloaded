package com.irtimaled.bbor.common;

import com.irtimaled.bbor.common.models.AbstractBoundingBox;
import com.irtimaled.bbor.common.models.BoundingBoxCuboid;
import com.irtimaled.bbor.common.models.Coords;
import com.irtimaled.bbor.mixin.access.IStructureStart;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class StructureProcessor {
    public static final Object mutex = new Object();
    private static final Map<String, BoundingBoxType> supportedStructures = Object2ObjectMaps.synchronize(new Object2ObjectOpenHashMap<>(), mutex);
    public static final Set<String> supportedStructureIds = ObjectSets.synchronize(new ObjectOpenHashSet<>(), mutex);

    public static void registerSupportedStructure(BoundingBoxType type) {
        if (!type.getName().startsWith("structure:"))
            throw new IllegalArgumentException();
        supportedStructures.put(type.getName(), type);
        supportedStructureIds.add(type.getName().substring("structure:".length()));
    }

    StructureProcessor(BoundingBoxCache boundingBoxCache) {
        this.boundingBoxCache = boundingBoxCache;
    }

    private final BoundingBoxCache boundingBoxCache;

    private void addStructures(BoundingBoxType type, StructureStart structureStart) {
        if (structureStart == null) return;

        try {
            structureStart.getBoundingBox();
        } catch (Throwable ignored) {
        }

        BoundingBox bb = ((IStructureStart) structureStart).getBoundingBox1();
        if (bb == null) return;

        AbstractBoundingBox boundingBox = buildStructure(bb, type);
        if (boundingBoxCache.isCached(boundingBox)) return;

        Set<AbstractBoundingBox> structureBoundingBoxes = new HashSet<>();
        for (StructurePiece structureComponent : structureStart.getPieces()) {
            structureBoundingBoxes.add(buildStructure(structureComponent.getBoundingBox(), type));
        }
        boundingBoxCache.addBoundingBoxes(boundingBox, structureBoundingBoxes);
    }

    private AbstractBoundingBox buildStructure(BoundingBox bb, BoundingBoxType type) {
        Coords min = new Coords(bb.minX(), bb.minY(), bb.minZ());
        Coords max = new Coords(bb.maxX(), bb.maxY(), bb.maxZ());
        return BoundingBoxCuboid.from(min, max, type);
    }

    void process(Map<String, StructureStart> structures) {
        for (Map.Entry<String, StructureStart> entry : structures.entrySet()) {
            final BoundingBoxType type = supportedStructures.get("structure:" + entry.getKey());
            if (type != null) {
                addStructures(type, entry.getValue());
            }
        }
    }
}
