package com.irtimaled.bbor.client.interop;

import com.irtimaled.bbor.client.ClientRenderer;
import com.irtimaled.bbor.client.commands.ConfigCommand;
import com.irtimaled.bbor.client.commands.CustomCommand;
import com.irtimaled.bbor.client.commands.SeedCommand;
import com.irtimaled.bbor.client.commands.SpawningSphereCommand;
import com.irtimaled.bbor.client.commands.StructuresCommand;
import com.irtimaled.bbor.client.events.DisconnectedFromRemoteServer;
import com.irtimaled.bbor.client.events.SaveLoaded;
import com.irtimaled.bbor.client.events.UpdateWorldSpawnReceived;
import com.irtimaled.bbor.client.providers.SlimeChunkProvider;
import com.irtimaled.bbor.common.EventBus;
import com.irtimaled.bbor.common.TypeHelper;
import com.irtimaled.bbor.common.models.DimensionId;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class ClientInterop {
    public static void disconnectedFromRemoteServer() {
        SaveGameStructureLoader.clear();
        BiomeBorderHelper.onDisconnect();
        EventBus.publish(new DisconnectedFromRemoteServer());
    }

    public static void render(PoseStack matrixStack, LocalPlayer player) {
        ClientRenderer.render(matrixStack, DimensionId.from(player.getCommandSenderWorld().dimension()));
    }

    public static boolean interceptCommandUsage(String message) {
        if (message.startsWith("bbor:")) {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                CommandDispatcher<SharedSuggestionProvider> commandDispatcher = connection.getCommands();
                Level world = Minecraft.getInstance().player.level();
                if (world instanceof ServerLevel serverWorld) {
                    CommandSourceStack commandSource = Minecraft.getInstance().player.createCommandSourceStackForNameResolution(serverWorld);
                    try {
                        commandDispatcher.execute(message, commandSource);
                    } catch (CommandSyntaxException exception) {
                        commandSource.sendFailure(ComponentUtils.fromMessage(exception.getRawMessage()));
                        if (exception.getInput() != null && exception.getCursor() >= 0) {

                            MutableComponent suggestion = Component.literal("")
                                    .withStyle(ChatFormatting.GRAY)
                                    .withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, message)));
                            int textLength = Math.min(exception.getInput().length(), exception.getCursor());
                            if (textLength > 10) {
                                suggestion.append("...");
                            }

                            suggestion.append(exception.getInput().substring(Math.max(0, textLength - 10), textLength));
                            if (textLength < exception.getInput().length()) {
                                suggestion.append(Component.literal(exception.getInput().substring(textLength))
                                        .withStyle(ChatFormatting.RED, ChatFormatting.UNDERLINE));
                            }

                            suggestion.append(Component.translatable("command.context.here")
                                    .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
                            commandSource.sendFailure(suggestion);
                        }
                    }
                }
            }
            return true;
        }
        return false;
    }

    public static void updateWorldSpawnReceived(BlockPos blockPos) {
        EventBus.publish(new UpdateWorldSpawnReceived(blockPos.getX(), blockPos.getZ()));
    }

    public static int getRenderDistanceChunks() {
        return Minecraft.getInstance().options.renderDistance().get();
    }

    public static void handleSeedMessage(Component chatComponent) {
        TypeHelper.doIfType(chatComponent, TranslatableContents.class, message -> {
            if (!message.getKey().equals("commands.seed.success")) return;

            try {
                long seed = Long.parseLong(message.getArgs()[0].toString());
                SlimeChunkProvider.setSeed(seed);
            } catch (Exception ignored) {
            }
        });
    }

    public static void registerClientCommands(CommandDispatcher<ClientSuggestionProvider> commandDispatcher) {
        SeedCommand.register(commandDispatcher);
        SpawningSphereCommand.register(commandDispatcher);
        CustomCommand.register(commandDispatcher);
        ConfigCommand.register(commandDispatcher);
        StructuresCommand.register(commandDispatcher);
    }

    public static void receivedChunk(int chunkX, int chunkZ) {
        SaveGameStructureLoader.loadStructures(chunkX, chunkZ);
        BiomeBorderHelper.onChunkLoaded(chunkX, chunkZ);
    }

    public static void unloadChunk(int chunkX, int chunkZ) {
        BiomeBorderHelper.onChunkUnload(chunkX, chunkZ);
        ClientWorldUpdateTracker.onChunkUnload(chunkX, chunkZ);
    }

    public static void saveLoaded(String fileName, long seed) {
        displayScreen(null);
        Minecraft.getInstance().mouseHandler.grabMouse();

        clearStructures();

        SlimeChunkProvider.setSeed(seed);
        SaveGameStructureLoader.loadSaveGame(fileName);
    }

    public static void clearStructures() {
        EventBus.publish(new SaveLoaded());
        SaveGameStructureLoader.clear();
    }

    public static void displayScreen(Screen screen) {
        Minecraft.getInstance().setScreen(screen);
    }

    public static long getGameTime() {
        return Minecraft.getInstance().level.getGameTime();
    }
}
