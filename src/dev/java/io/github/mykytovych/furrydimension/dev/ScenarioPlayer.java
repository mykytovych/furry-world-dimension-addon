package io.github.mykytovych.furrydimension.dev;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

/**
 * Plays a scenario: creates a flat world, does the steps from a text file and closes the game.
 * <pre>
 * /command     runs a command as the player
 * wait 20      waits this many ticks
 * chunks       waits until all chunks around the player are drawn
 * shot name    saves a screenshot
 * check name   runs one of the {@link Checks}
 * </pre>
 */
final class ScenarioPlayer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_CHUNK_WAIT = 600;

    private final Deque<String> steps = new ArrayDeque<>();
    private boolean started;
    private int delay = 40;
    private int chunkWait;
    private final long deadline = System.currentTimeMillis() + Long.getLong("furry_dimension.scenario.seconds", 150L) * 1000L;

    ScenarioPlayer() {
        try {
            for (String line : Files.readAllLines(Path.of(System.getProperty("furry_dimension.scenario")))) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    steps.add(line.strip());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @SubscribeEvent
    void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (System.currentTimeMillis() > deadline) {
            LOGGER.error("SCENARIO ran out of time at '{}' on {}", steps.peek(), minecraft.screen);
            minecraft.stop();
            return;
        }
        if (!started) {
            if (minecraft.screen instanceof TitleScreen) {
                started = true;
                createWorld(minecraft);
            }
            return;
        }
        MinecraftServer server = minecraft.getSingleplayerServer();
        if (minecraft.player == null || server == null || --delay > 0) {
            return;
        }
        if (minecraft.screen != null) {
            minecraft.setScreen(null);
        }
        if (steps.isEmpty()) {
            LOGGER.info("SCENARIO finished");
            minecraft.stop();
            return;
        }
        play(minecraft, server, steps.peek());
    }

    private void play(Minecraft minecraft, MinecraftServer server, String step) {
        delay = 1;
        String[] words = step.split(" ", 2);
        switch (words[0]) {
            case "wait" -> delay = Integer.parseInt(words[1]);
            case "chunks" -> {
                if (chunkWait++ < 20 || !minecraft.levelRenderer.hasRenderedAllSections() && chunkWait < MAX_CHUNK_WAIT) {
                    return;
                }
                chunkWait = 0;
            }
            case "shot" -> Screenshot.grab(minecraft.gameDirectory, words[1] + ".png", minecraft.getMainRenderTarget(),
                    message -> LOGGER.info("SCENARIO {}", message.getString()));
            case "check" -> server.executeBlocking(() -> {
                try {
                    LOGGER.info("SCENARIO check {}: {}", words[1], Checks.run(words[1], player(minecraft, server)));
                } catch (RuntimeException | AssertionError e) {
                    LOGGER.error("SCENARIO check {} FAILED", words[1], e);
                }
            });
            default -> server.executeBlocking(() -> {
                String command = step.startsWith("/") ? step.substring(1) : step;
                server.getCommands().performPrefixedCommand(player(minecraft, server).createCommandSourceStack().withPermission(4), command);
            });
        }
        steps.poll();
    }

    private static ServerPlayer player(Minecraft minecraft, MinecraftServer server) {
        return server.getPlayerList().getPlayer(minecraft.player.getUUID());
    }

    private static void createWorld(Minecraft minecraft) {
        minecraft.options.pauseOnLostFocus = false;
        minecraft.options.hideGui = true;
        minecraft.options.renderDistance().set(10);
        minecraft.options.framerateLimit().set(60);
        GameRules rules = new GameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
        LevelSettings settings = new LevelSettings("scenario", GameType.CREATIVE, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT);
        String folder = "scenario_" + System.currentTimeMillis();
        minecraft.createWorldOpenFlows().createFreshLevel(folder, settings, new WorldOptions(20261230L, true, false),
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                minecraft.screen);
    }
}
