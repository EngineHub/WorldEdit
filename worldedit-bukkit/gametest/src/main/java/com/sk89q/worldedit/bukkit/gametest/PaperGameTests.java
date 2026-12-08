/*
 * WorldEdit, a Minecraft world manipulation toolkit
 * Copyright (C) sk89q <http://www.sk89q.com>
 * Copyright (C) WorldEdit team and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.sk89q.worldedit.bukkit.gametest;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.gametest.TestPlatform;
import com.sk89q.worldedit.gametest.TestRegistration;
import com.sk89q.worldedit.world.World;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.RetryOptions;
import net.minecraft.gametest.framework.StructureGridSpawner;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Rotation;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Runs the game tests shared by all platforms, which are in {@code gametests}, on Paper, then stops the server.
 * The server does not run tests by itself or report them in its exit code, so this does both.
 */
public class PaperGameTests extends JavaPlugin implements Listener, TestPlatform {

    // Where the tests are placed, just above the surface of the flat world
    private static final BlockPos START = new BlockPos(0, 4, 0);
    private static final int TESTS_PER_ROW = 8;
    private static final int MAX_TICKS = 20 * 60 * 20;

    private List<GameTestInfo> tests;
    private int ticks;

    @Override
    public void onEnable() {
        TestPlatform.set(this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public World world(ServerLevel level) {
        return BukkitAdapter.adapt(level.getWorld());
    }

    @Override
    public Player player(ServerPlayer player) {
        return BukkitAdapter.adapt(player.getBukkitEntity());
    }

    @Override
    public Map<String, String> skipped() {
        return Map.of();
    }

    @Override
    public Map<String, String> knownFailures() {
        return Map.of(
            "regen_game_test_regen_with_seed_is_rejected",
            "BukkitWorld.regenerate catches the error and returns false, where other platforms throw"
        );
    }

    /**
     * Starts the tests once the server is up.
     *
     * @param event the event
     */
    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        try {
            start();
        } catch (Throwable e) {
            stop(e);
        }
    }

    private void start() {
        MinecraftServer server = ((CraftServer) getServer()).getServer();
        tests = TestRegistration.register(server).stream()
            .map(test -> new GameTestInfo(test, Rotation.NONE, server.overworld(), RetryOptions.noRetries()))
            .toList();
        GameTestRunner.Builder.fromInfo(tests, server)
            .newStructureSpawner(new StructureGridSpawner(_ -> START, TESTS_PER_ROW, false))
            .build()
            .start();
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            try {
                if (tests.stream().allMatch(GameTestInfo::isDone) || ++ticks > MAX_TICKS) {
                    report();
                    Bukkit.shutdown();
                }
            } catch (Throwable e) {
                stop(e);
            }
        }, 1, 1);
    }

    // The build fails for want of its file; what matters here is that the server does not stay up
    private void stop(Throwable e) {
        getLogger().severe("The game tests could not run: " + e);
        e.printStackTrace();
        Bukkit.shutdown();
    }

    private void report() {
        int failed = 0;
        for (GameTestInfo test : tests) {
            if (!test.isDone()) {
                getLogger().severe("DID NOT FINISH " + test.id());
            } else if (test.hasFailed()) {
                getLogger().warning((test.isRequired() ? "FAIL " : "optional test failed: ") + test.id() + ": "
                    + test.getError().getMessage());
            }
            if (!test.isDone() || (test.isRequired() && test.hasFailed())) {
                failed++;
            }
        }
        getLogger().info(tests.size() + " game tests ran, " + failed + " required ones failed or did not finish");
        if (failed == 0 && !tests.isEmpty()) {
            try {
                Files.writeString(Path.of(System.getProperty("worldedit.gametest.passed")), "passed",
                    StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
