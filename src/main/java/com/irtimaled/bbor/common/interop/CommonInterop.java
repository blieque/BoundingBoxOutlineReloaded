package com.irtimaled.bbor.common.interop;

import com.irtimaled.bbor.client.ClientRenderer;
import com.irtimaled.bbor.client.config.BoundingBoxTypeHelper;
import com.irtimaled.bbor.client.config.ConfigManager;
import com.irtimaled.bbor.client.renderers.AbstractRenderer;
import com.irtimaled.bbor.common.BoundingBoxType;
import com.irtimaled.bbor.common.EventBus;
import com.irtimaled.bbor.common.StructureProcessor;
import com.irtimaled.bbor.common.events.DataPackReloaded;
import com.irtimaled.bbor.common.events.PlayerLoggedIn;
import com.irtimaled.bbor.common.events.PlayerLoggedOut;
import com.irtimaled.bbor.common.events.PlayerSubscribed;
import com.irtimaled.bbor.common.events.ServerTick;
import com.irtimaled.bbor.common.events.StructuresLoaded;
import com.irtimaled.bbor.common.events.WorldLoaded;
import com.irtimaled.bbor.common.models.AbstractBoundingBox;
import com.irtimaled.bbor.common.models.DimensionId;
import com.irtimaled.bbor.common.models.ServerPlayer;
import com.irtimaled.bbor.mixin.access.IServerCommonNetworkHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public class CommonInterop {
    public static void chunkLoaded(LevelChunk chunk) {
        DimensionId dimensionId = DimensionId.from(chunk.getLevel().dimension());
        Map<String, StructureStart> structures = new HashMap<>();
        final Registry<Structure> structureFeatureRegistry = chunk.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (var es : chunk.getAllStarts().entrySet()) {
            final Optional<ResourceKey<Structure>> optional = structureFeatureRegistry.getResourceKey(es.getKey());
            optional.ifPresent(key -> structures.put(key.location().toString(), es.getValue()));
        }
        if (!structures.isEmpty()) EventBus.publish(new StructuresLoaded(structures, dimensionId));
    }

    public static void loadWorlds(Collection<ServerLevel> worlds) {
        for (ServerLevel world : worlds) {
            loadWorld(world);
        }
    }

    public static void loadServerStructures(MinecraftServer server) {
        try {
            final Registry<Structure> structureFeatureRegistry = server.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            loadStructuresFromRegistry(structureFeatureRegistry);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public static void loadStructuresFromRegistry(Registry<Structure> structureFeatureRegistry) {
        System.out.println("BBOR: Registring structures: " + Arrays.toString(structureFeatureRegistry.entrySet().stream().map(entry -> entry.getKey().location().toString()).distinct().toArray(String[]::new)));
        for (var entry : structureFeatureRegistry.entrySet()) {
            final ResourceLocation value = entry.getKey().location();
            final BoundingBoxType boundingBoxType = BoundingBoxType.register("structure:" + value);
            StructureProcessor.registerSupportedStructure(boundingBoxType);
            BoundingBoxTypeHelper.registerType(boundingBoxType, ConfigManager.structureShouldRender(value.toString()), ConfigManager.structureColor(value.toString()));
        }
    }

    public static void loadStructuresInitial() {
        final List<Holder.Reference<Structure>> references = VanillaRegistries.createLookup().lookupOrThrow(Registries.STRUCTURE).listElements().toList();
        System.out.println("BBOR: Registring structures: " + Arrays.toString(references.stream().map(entry -> entry.unwrapKey().get().location().toString()).distinct().toArray(String[]::new)));
        for (var entry : references) {
            final ResourceLocation value = entry.unwrapKey().get().location();
            final BoundingBoxType boundingBoxType = BoundingBoxType.register("structure:" + value);
            StructureProcessor.registerSupportedStructure(boundingBoxType);
            BoundingBoxTypeHelper.registerType(boundingBoxType, ConfigManager.structureShouldRender(value.toString()), ConfigManager.structureColor(value.toString()));
        }
    }

    public static void loadWorld(ServerLevel world) {
        EventBus.publish(new WorldLoaded(world));
    }

    public static void tick() {
        EventBus.publish(new ServerTick());
    }

    public static void playerLoggedIn(net.minecraft.server.level.ServerPlayer player) {
        ServerGamePacketListenerImpl connection = player.connection;
        if (connection == null) return;

        Connection networkManager = ((IServerCommonNetworkHandler) connection).getConnection();
        if (networkManager.isMemoryConnection()) return;

        EventBus.publish(new PlayerLoggedIn(new ServerPlayer(player)));
    }

    public static void playerLoggedOut(net.minecraft.server.level.ServerPlayer player) {
        EventBus.publish(new PlayerLoggedOut(player.getId()));
    }

    public static void playerSubscribed(net.minecraft.server.level.ServerPlayer player) {
        EventBus.publish(new PlayerSubscribed(player.getId(), new ServerPlayer(player)));
    }

    public static void dataPackReloaded() {
        EventBus.publish(new DataPackReloaded());
    }

    public static <T extends AbstractBoundingBox> AbstractRenderer<T> registerRenderer(Class<? extends T> type, Supplier<AbstractRenderer<T>> renderer) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            return ClientRenderer.registerRenderer(type, renderer);
        }
        return null;
    }
}
