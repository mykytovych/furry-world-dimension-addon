package io.github.mykytovych.furrydimension.dev;

import com.mojang.logging.LogUtils;
import io.github.mykytovych.furrydimension.FurryDimension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.ChunkPos;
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
    private static final int MAX_CHUNK_WAIT = 900;

    private final Deque<String> steps = new ArrayDeque<>();
    private boolean started;
    private int titleWait;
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
            steps.addFirst("/gamerule advance_weather false");
            steps.addFirst("/gamerule advance_time false");
            steps.addFirst("/gamerule spawn_mobs false");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @SubscribeEvent
    void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (System.currentTimeMillis() > deadline) {
            LOGGER.error("SCENARIO ran out of time at '{}' on {}", steps.peek(), minecraft.gui.screen());
            minecraft.stop();
            return;
        }
        if (!started) {
            if (++titleWait % 200 == 0) {
                LOGGER.info("SCENARIO waits on {}", minecraft.gui.screen());
            }
            if (minecraft.gui.screen() instanceof TitleScreen) {
                started = true;
                createWorld(minecraft);
            }
            return;
        }
        MinecraftServer server = minecraft.getSingleplayerServer();
        if (minecraft.player == null || server == null || --delay > 0) {
            return;
        }
        if (minecraft.gui.screen() != null && !(minecraft.gui.screen() instanceof AdvancementsScreen)) {
            minecraft.gui.setScreen(null);
        }
        if (steps.isEmpty()) {
            LOGGER.info("SCENARIO finished");
            delay = Integer.MAX_VALUE;
            minecraft.stop();
            watchExit();
            return;
        }
        play(minecraft, server, steps.peek());
    }

    /** Closes the game by force and tells about it when it does not stop by itself. */
    private static void watchExit() {
        Thread watcher = new Thread(() -> {
            try {
                Thread.sleep(25_000L);
            } catch (InterruptedException e) {
                return;
            }
            LOGGER.error("SCENARIO the game hangs while closing");
            Runtime.getRuntime().halt(0);
        }, "scenario-exit");
        watcher.setDaemon(true);
        watcher.start();
    }

    private void play(Minecraft minecraft, MinecraftServer server, String step) {
        delay = 1;
        String[] words = step.split(" ", 2);
        switch (words[0]) {
            case "wait" -> delay = Integer.parseInt(words[1]);
            case "chunks" -> {
                boolean loaded = isTerrainLoaded(minecraft);
                if (chunkWait++ < 20 || !(loaded && minecraft.levelRenderer.hasRenderedAllSections()) && chunkWait < MAX_CHUNK_WAIT) {
                    return;
                }
                chunkWait = 0;
            }
            case "advancements" -> {
                ClientAdvancements advancements = minecraft.player.connection.getAdvancements();
                minecraft.gui.setScreen(new AdvancementsScreen(advancements));
                // The screen opens the first tab by itself. It also pauses the server, so the client has to count the time.
                advancements.setSelectedTab(advancements.get(FurryDimension.id("root")), true);
                delay = 20;
            }
            case "close" -> minecraft.gui.setScreen(null);
            case "shot" -> Screenshot.grab(minecraft.gameDirectory, words[1] + ".png", minecraft.gameRenderer.mainRenderTarget(), 1,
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
                server.getCommands().performPrefixedCommand(player(minecraft, server).createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS), command);
            });
        }
        steps.poll();
    }

    private static boolean isTerrainLoaded(Minecraft minecraft) {
        int distance = minecraft.options.getEffectiveRenderDistance() - 2;
        ChunkPos center = minecraft.player.chunkPosition();
        for (int x = -distance; x <= distance; x++) {
            for (int z = -distance; z <= distance; z++) {
                if (x * x + z * z < distance * distance && !minecraft.level.getChunkSource().hasChunk(center.x() + x, center.z() + z)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static ServerPlayer player(Minecraft minecraft, MinecraftServer server) {
        return server.getPlayerList().getPlayer(minecraft.player.getUUID());
    }

    private static void createWorld(Minecraft minecraft) {
        minecraft.options.pauseOnLostFocus = false;
        minecraft.gui.hud.toggle();
        minecraft.options.renderDistance().set(10);
        minecraft.options.framerateLimit().set(60);
        LevelSettings settings = new LevelSettings("scenario", GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), true,
                WorldDataConfiguration.DEFAULT);
        String folder = "scenario_" + System.currentTimeMillis();
        minecraft.createWorldOpenFlows().createFreshLevel(folder, settings, new WorldOptions(20261230L, true, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                minecraft.gui.screen());
    }
}
