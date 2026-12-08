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

import java.util.List;
import java.util.function.Function;

/**
 * The world generation checks that every platform runs: {@code //structure}, {@code //feature},
 * {@code /forestgen} and {@code //regen}, which tend to break on a new Minecraft version.
 *
 * <p>WorldEdit performs the actions, as commands typed by a {@link FakePlayer}, and only Minecraft's own classes
 * build the scenes and judge the results. Only block states and entities are compared, apart from where a check
 * says otherwise.</p>
 */
public final class WorldGenChecks {

    /**
     * A check. Optional checks reproduce known bugs, so their failure does not fail a run.
     *
     * @param name the name, the same on every platform
     * @param required whether a failure fails the run
     * @param x how far from the origin the check works, so that checks stay apart
     * @param z likewise
     * @param height the height to work at, or null for that of the origin
     * @param radius the chunks around the position that are used
     * @param body returns the problems found
     */
    public record Check(String name, boolean required, int x, int z, Integer height, int radius,
                        Function<Context, List<String>> body) {
    }

    record Context(World world, ServerLevel level, BlockPos center, FakePlayer player, ChunkArea area) {
    }

    // Features need empty space around their habitat, which there is well above the surface
    private static final int FEATURE_HEIGHT = 40;

    private static final List<Check> CHECKS = List.of(
        new Check("structures", true, 4096, 0, null, 8, context -> StructureChecks.structures(context, false)),
        new Check("structuresStrict", false, 8192, 0, null, 8, context -> StructureChecks.structures(context, true)),
        new Check("structureLoot", true, -8192, 0, null, 3, StructureChecks::loot),
        new Check("features", true, 0, 4096, FEATURE_HEIGHT, 2, context -> FeatureChecks.features(context, false)),
        new Check("featuresStrict", false, 0, 8192, FEATURE_HEIGHT, 2, context -> FeatureChecks.features(context, true)),
        new Check("trees", true, 0, 12288, FEATURE_HEIGHT, 2, context -> FeatureChecks.trees(context, false)),
        new Check("treesStrict", false, 0, 16384, FEATURE_HEIGHT, 2, context -> FeatureChecks.trees(context, true)),
        new Check("regen", true, -4096, 0, null, 2, RegenChecks::restoresTerrain),
        new Check("regenIntoClipboard", true, -12288, 0, null, 2, RegenChecks::intoClipboard),
        new Check("regenRejectsSeed", true, -16384, 0, null, 2, RegenChecks::rejectsSeed)
    );

    private WorldGenChecks() {
    }

    /**
     * Get every check.
     *
     * @return the checks
     */
    public static List<Check> all() {
        return CHECKS;
    }

    /**
     * Get a check by its name.
     *
     * @param name the name
     * @return the check
     */
    public static Check named(String name) {
        return CHECKS.stream().filter(check -> check.name().equals(name)).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No check named " + name));
    }
}
