package com.irtimaled.bbor.client.commands;

import com.irtimaled.bbor.client.Player;
import com.irtimaled.bbor.client.config.ConfigManager;
import com.irtimaled.bbor.client.models.BoundingBoxSpawningSphere;
import com.irtimaled.bbor.client.providers.SpawningSphereProvider;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class SpawningSphereCommand {
    private static final String COMMAND = "bbor:spawningSphere";
    private static final String CALCULATE_SPAWNABLE = "calculateSpawnable";

    public static void register(CommandDispatcher<ClientSuggestionProvider> commandDispatcher) {
        LiteralArgumentBuilder command = Commands.literal(COMMAND)
                .then(Commands.literal(ArgumentNames.SET)
                        .then(Commands.argument(ArgumentNames.POS, Arguments.point())
                                .executes(SpawningSphereCommand::setSphere))
                        .executes(SpawningSphereCommand::setSphere))
                .then(Commands.literal(ArgumentNames.CLEAR)
                        .executes(context -> {
                            boolean cleared = SpawningSphereProvider.clearSphere();

                            String format = cleared ? "bbor.commands.spawningSphere.cleared" : "bbor.commands.spawningSphere.notSet";
                            CommandHelper.feedback(context, format);
                            return 0;
                        }))
                .then(Commands.literal(CALCULATE_SPAWNABLE)
                        .executes(context -> {
                            if (!SpawningSphereProvider.hasSpawningSphereInDimension(Player.getDimensionId())) {
                                CommandHelper.feedback(context, "bbor.commands.spawningSphere.notSet");
                                return 0;
                            }

                            Counts counts = new Counts();
                            Level world = Minecraft.getInstance().level;
                            final Integer safeLight = ConfigManager.spawnableBlocksSafeLight.get();
                            final BoundingBoxSpawningSphere sphere = SpawningSphereProvider.getSpawningSphere();
                            if (sphere != null) {
                                sphere.getBlocksAllTime().clear();
                                sphere.getBlocksNightOnly().clear();
                            }
                            SpawningSphereProvider.calculateSpawnableSpacesCount(pos -> {
                                counts.spawnable++;
                                if (world.getBrightness(LightLayer.SKY, pos) > safeLight) {
                                    counts.nightSpawnable++;
                                    if (sphere != null) sphere.getBlocksNightOnly().add(pos);
                                } else {
                                    if (sphere != null) sphere.getBlocksAllTime().add(pos);
                                }
                            });
                            SpawningSphereProvider.setSpawnableSpacesCount(counts.spawnable);

                            CommandHelper.feedback(context, "bbor.commands.spawningSphere.calculated",
                                    String.format("%,d", counts.spawnable),
                                    String.format("%,d", counts.nightSpawnable));
                            return 0;
                        }));
        commandDispatcher.register(command);
    }

    public static int setSphere(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        SpawningSphereProvider.setSphere(Arguments.getPoint(context, ArgumentNames.POS).snapXZ(0.5d));

        CommandHelper.feedback(context, "bbor.commands.spawningSphere.set");
        return 0;
    }

    private static class Counts {
        private int spawnable = 0;
        private int nightSpawnable = 0;

    }
}
