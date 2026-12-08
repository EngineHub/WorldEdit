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

package com.sk89q.worldedit.gametest;

import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.world.World;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * The little that the tests need to know about the platform they run on. Each platform sets one before it
 * registers the tests.
 */
public interface TestPlatform {

    /**
     * Get the world as WorldEdit sees it on this platform.
     *
     * @param level the world as Minecraft sees it
     * @return the world
     */
    World world(ServerLevel level);

    /**
     * Get the player as WorldEdit sees it on this platform.
     *
     * @param player the player as Minecraft sees it
     * @return the player
     */
    Player player(ServerPlayer player);

    /**
     * Tests that this platform cannot run, as the part of the id after the colon, with the reason.
     *
     * @return the tests
     */
    default Map<String, String> skipped() {
        return Map.of();
    }

    /**
     * Tests that fail on this platform because of a known bug or difference, with the reason. They run, but do not
     * fail the run.
     *
     * @return the tests
     */
    default Map<String, String> knownFailures() {
        return Map.of();
    }

    /**
     * Set the platform.
     *
     * @param platform the platform
     */
    static void set(TestPlatform platform) {
        Current.platform = platform;
    }

    /**
     * Get the platform.
     *
     * @return the platform
     */
    static TestPlatform get() {
        return requireNonNull(Current.platform, "No test platform has been set");
    }

    /**
     * Where the platform is kept.
     */
    final class Current {
        private static volatile TestPlatform platform;

        private Current() {
        }
    }
}
