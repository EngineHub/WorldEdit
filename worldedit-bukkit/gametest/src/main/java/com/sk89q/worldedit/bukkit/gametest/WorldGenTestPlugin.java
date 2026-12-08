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
import com.sk89q.worldedit.worldgentest.CheckRun;
import com.sk89q.worldedit.worldgentest.ResultFiles;
import com.sk89q.worldedit.worldgentest.WorldGenChecks;
import net.minecraft.core.BlockPos;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;

/**
 * Runs the world generation checks shared by all platforms, which are in {@code worldgen-tests}, then stops the
 * server. Paper gives plugins no way to add Minecraft GameTests, so the results are written to files that the build
 * reads.
 */
public class WorldGenTestPlugin extends JavaPlugin implements Listener {

    // Checks that Paper cannot do, with the reason
    private static final Map<String, String> SKIPPED = Map.of();

    private static final BlockPos ORIGIN = new BlockPos(0, 4, 0);

    private final Deque<WorldGenChecks.Check> pending = new ArrayDeque<>(WorldGenChecks.all());
    private CheckRun run;

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
    }

    /**
     * Starts the checks once the server is up.
     *
     * @param event the event
     */
    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        Path results = Path.of(System.getProperty("worldgentest.results"));
        ResultFiles.writeExpected(results);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            try {
                tick(results);
            } catch (Throwable e) {
                // The missing results fail the build; what matters is that the server does not stay up
                getLogger().severe("World generation checks could not run: " + e);
                e.printStackTrace();
                Bukkit.shutdown();
            }
        }, 1, 1);
    }

    private void tick(Path results) {
        WorldGenChecks.Check check = pending.peek();
        if (check == null) {
            Bukkit.shutdown();
            return;
        }
        if (SKIPPED.containsKey(check.name())) {
            ResultFiles.writeSkipped(results, check, SKIPPED.get(check.name()));
            pending.remove();
            return;
        }
        if (run == null) {
            getLogger().info("Running world generation check " + check.name());
            World world = Bukkit.getWorlds().getFirst();
            run = new CheckRun(check, BukkitAdapter.adapt(world), ((CraftWorld) world).getHandle(), ORIGIN);
        }
        if (run.tick()) {
            List<String> problems = run.problems();
            ResultFiles.write(results, check, problems);
            problems.forEach(problem -> getLogger().info(check.name() + ": " + problem));
            pending.remove();
            run = null;
        }
    }
}
