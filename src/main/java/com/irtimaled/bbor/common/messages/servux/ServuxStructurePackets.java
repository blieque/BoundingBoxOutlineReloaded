package com.irtimaled.bbor.common.messages.servux;

import com.google.common.base.Charsets;
import com.irtimaled.bbor.client.events.AddBoundingBoxReceived;
import com.irtimaled.bbor.common.BoundingBoxCache;
import com.irtimaled.bbor.common.BoundingBoxType;
import com.irtimaled.bbor.common.EventBus;
import com.irtimaled.bbor.common.messages.PayloadBuilder;
import com.irtimaled.bbor.common.messages.PayloadReader;
import com.irtimaled.bbor.common.messages.StructureUtil;
import com.irtimaled.bbor.common.models.AbstractBoundingBox;
import com.irtimaled.bbor.common.models.BoundingBoxCuboid;
import com.irtimaled.bbor.common.models.Coords;
import com.irtimaled.bbor.common.models.DimensionId;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

public class ServuxStructurePackets {

    public static final ResourceLocation CHANNEL = ResourceLocation.tryParse("servux:structures");

    public static final int PROTOCOL_VERSION = 1;
    public static final int PACKET_S2C_METADATA = 1;
    public static final int PACKET_S2C_STRUCTURE_DATA = 2;

    private static boolean registered = false;
    private static final ObjectSet<String> resolveFailures = ObjectSets.synchronize(new ObjectOpenHashSet<>());
    private static int timeout = Integer.MAX_VALUE;

    public static PayloadBuilder subscribe() {
        return PayloadBuilder.serverBound("minecraft:register")
                .writeBytes(CHANNEL.toString().getBytes(Charsets.UTF_8));
    }

    public static void markUnregistered() {
        registered = false;
        resolveFailures.clear();
    }

    public static void handleEvent(PayloadReader reader) {
        int id = reader.readVarInt();
        switch (id) {
            case PACKET_S2C_METADATA -> {
                final CompoundTag nbt = reader.handle().readNbt();
                registered = nbt != null && nbt.getInt("version") == PROTOCOL_VERSION &&
                        nbt.getString("id").equals(CHANNEL.toString());
                if (registered) timeout = nbt.getInt("timeout");
            }
            case PACKET_S2C_STRUCTURE_DATA -> {
                if (!registered) {
                    System.err.println("Received structure data on servux channel when not registered");
                    break;
                }
                if (Minecraft.getInstance().level == null) {
                    System.err.println("Received structure data on servux channel when not in a world ???");
                    break;
                }
                final CompoundTag nbt = reader.handle().readNbt();
                if (nbt == null) {
                    System.err.println("Received invalid structure data on servux channel");
                    break;
                }
                ListTag structures = nbt.getList("Structures", Tag.TAG_COMPOUND);
                if (structures == null) {
                    System.err.println("Received invalid structure data on servux channel");
                    break;
                }
                for (Tag element : structures) {
                    if (element instanceof CompoundTag compound) {
                        final AddBoundingBoxReceived received = parseBoundingBox(compound);
                        if (received != null) EventBus.publish(received);
                    }
                }
            }
            default -> {
                System.err.println("Received unknown packet id on servux channel: " + id);
            }
        }
    }

    private static AddBoundingBoxReceived parseBoundingBox(CompoundTag nbt) {
        final String structureId = nbt.getString("id");

        final ClientLevel world = Minecraft.getInstance().level;
        assert world != null;
        Structure structure = null;
        try {
            final Optional<Registry<Structure>> networkStructures = world.registryAccess().lookup(Registries.STRUCTURE);
            if (networkStructures.isPresent()) {
                structure = networkStructures.get().getValue(ResourceLocation.tryParse(structureId));
            }
            if (structure == null) {
                final Optional<? extends Registry<Structure>> dynamicStructures = RegistryUtil.REGISTRY_MANAGER.lookup(Registries.STRUCTURE);
                if (dynamicStructures.isPresent()) {
                    structure = dynamicStructures.get().getValue(ResourceLocation.tryParse(structureId));
                }
            }
        } catch (Throwable t) {
            t.printStackTrace(System.err);
        }

        if (structure == null) {
            if (resolveFailures.add(structureId)) {
                final ToastManager toastManager = Minecraft.getInstance().getToastManager();
                if (toastManager != null) {
                    toastManager.addToast(SystemToast.multiline(Minecraft.getInstance(), SystemToast.SystemToastId.WORLD_ACCESS_FAILURE,
                            Component.literal(I18n.get("bbor.notice.error")), Component.literal(I18n.get("bbor.notice.structure_resolve_failure_servux", structureId))));
                }
            }
            System.err.println("Failed to resolve structure %s from servux server, outer box may be inaccurate".formatted(structureId));
        }

        final BoundingBoxType boundingBoxType = StructureUtil.registerStructureIfNeeded(structureId);
//        System.out.println("BBOR: Received %s from servux".formatted(structureId));

        Set<AbstractBoundingBox> boundingBoxes = new HashSet<>();
        BoundingBox outerBox = null;

        ListTag pieces = nbt.getList("Children", Tag.TAG_COMPOUND);
        for (Tag piece : pieces) {
            if (piece instanceof CompoundTag pieceCompound) {
                BoundingBox blockBox = createBlockBox(pieceCompound.getIntArray("BB"));
                if (outerBox == null) outerBox = blockBox;
                else outerBox.encapsulate(blockBox);
                boundingBoxes.add(
                        BoundingBoxCuboid.from(
                                new Coords(blockBox.minX(), blockBox.minY(), blockBox.minZ()),
                                new Coords(blockBox.maxX(), blockBox.maxY(), blockBox.maxZ()),
                                boundingBoxType
                        )
                );
            }
        }

        if (structure != null) outerBox = structure.adjustBoundingBox(outerBox);

        if (boundingBoxes.size() == 0) {
            return null;
        } else {
            return new AddBoundingBoxReceived(
                    BoundingBoxCache.Type.REMOTE_SERVUX,
                    DimensionId.from(world.dimension()),
                    BoundingBoxCuboid.from(
                            new Coords(outerBox.minX(), outerBox.minY(), outerBox.minZ()),
                            new Coords(outerBox.maxX(), outerBox.maxY(), outerBox.maxZ()),
                            boundingBoxType
                    ),
                    boundingBoxes
            );
        }
    }

    private static BoundingBox createBlockBox(int[] compound) {
        if (compound.length == 6)
            return new BoundingBox(compound[0], compound[1], compound[2], compound[3], compound[4], compound[5]);
        else
            return new BoundingBox(0, 0, 0, 0, 0, 0);
    }

}
