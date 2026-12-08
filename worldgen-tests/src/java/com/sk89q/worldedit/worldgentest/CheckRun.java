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

package com.sk89q.worldedit.worldgentest;

import com.sk89q.worldedit.world.World;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

/**
 * One run of a check. It first loads the chunks it needs, which takes a number of ticks, so call {@link #tick()}
 * each tick until it says that the run is over.
 */
public final class CheckRun {

    // Entities are tracked a little after their chunks load, and leftover ones would go unseen until then
    private static final int MIN_LOAD_TICKS = 40;
    private static final int MAX_LOAD_TICKS = 600;

    private final WorldGenChecks.Check check;
    private final World world;
    private final ChunkArea area;
    private final List<String> problems = new ArrayList<>();
    private int ticks;
    private boolean done;

    /**
     * Create a run.
     *
     * @param check the check to run
     * @param world the world, as WorldEdit sees it
     * @param level the same world, as Minecraft sees it
     * @param origin the position that the check keeps its distance from
     */
    public CheckRun(WorldGenChecks.Check check, World world, ServerLevel level, BlockPos origin) {
        this.check = check;
        this.world = world;
        BlockPos center = new BlockPos(origin.getX() + check.x(),
            check.height() == null ? origin.getY() : check.height(), origin.getZ() + check.z());
        this.area = new ChunkArea(level, center, check.radius());
    }

    /**
     * Carry on with the run.
     *
     * @return true once the run is over
     */
    public boolean tick() {
        if (done) {
            return true;
        }
        if (ticks++ == 0) {
            area.force(true);
        }
        if (ticks <= MIN_LOAD_TICKS || (!area.entitiesLoaded() && ticks <= MAX_LOAD_TICKS)) {
            return false;
        }
        done = true;
        FakePlayer player = new FakePlayer(world);
        try {
            CheckFailure.require(area.entitiesLoaded(), "the chunks did not load in " + MAX_LOAD_TICKS + " ticks");
            BlockPos center = area.center();
            player.moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
            player.run("//limit -1");
            problems.addAll(check.body().apply(
                new WorldGenChecks.Context(world, area.level(), center, player, area)));
        } catch (Throwable e) {
            // Including errors such as NoSuchMethodError, which is how a new version tends to break things
            problems.add(e instanceof CheckFailure ? e.getMessage() : e.toString());
        } finally {
            player.forget();
            area.force(false);
        }
        return true;
    }

    /**
     * Get what the check found wrong.
     *
     * @return the problems, which are only complete once the run is over
     */
    public List<String> problems() {
        return List.copyOf(problems);
    }
}
