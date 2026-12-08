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

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

import static com.sk89q.worldedit.worldgentest.CheckFailure.require;

/**
 * {@code //regen}. The test worlds are flat, without features or structures, so this does not cover how those are
 * regenerated.
 */
final class RegenChecks {

    private RegenChecks() {
    }

    /**
     * Selects a box that straddles four chunks, half in the ground and half in the air.
     *
     * @return its lowest corner
     */
    private static BlockPos select(WorldGenChecks.Context context) {
        ServerLevel level = context.level();
        BlockPos center = context.center();
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, center.getX(), center.getZ());
        BlockPos min = new BlockPos((center.getX() & ~15) - 8, surface - 8, (center.getZ() & ~15) - 8);
        context.player().run("//sel");
        context.player().run("//pos1 " + min.getX() + "," + min.getY() + "," + min.getZ());
        context.player().run("//pos2 " + (min.getX() + 15) + "," + (min.getY() + 15) + "," + (min.getZ() + 15));
        require(!level.getBlockState(min).isAir() && level.getBlockState(min.above(15)).isAir(),
            "the selection should reach from the ground into the air");
        return min;
    }

    static List<String> restoresTerrain(WorldGenChecks.Context context) {
        FakePlayer player = context.player();
        ChunkArea area = context.area();
        ServerLevel level = context.level();
        BlockPos middle = select(context).offset(8, 8, 8);
        require(!level.getBiome(middle).is(Biomes.JUNGLE), "the check needs a biome other than jungle");

        for (boolean biomes : new boolean[] {false, true}) {
            String command = biomes ? "//regen -b" : "//regen";
            ChunkArea.State generated = area.capture();
            player.run("//setbiome minecraft:jungle");
            player.run("//set stone");
            ChunkArea.State stone = area.capture();
            require(!area.differences(generated, true).isEmpty(), "//set stone should have changed the area");

            player.run(command);
            String wrong = area.differences(generated, true);
            require(wrong.isEmpty(), command + " did not restore the terrain: " + wrong + " differ");
            require(level.getBiome(middle).is(Biomes.JUNGLE) != biomes,
                command + (biomes ? " should restore the biome" : " should leave the biome alone"));

            player.run("//undo");
            String left = area.differences(stone, true);
            require(left.isEmpty(), "//undo after " + command + ": " + left + " differ");
            require(level.getBiome(middle).is(Biomes.JUNGLE), "//undo after " + command + " should restore the biome");
            player.run("//undo");
            player.run("//undo");
        }
        return List.of();
    }

    static List<String> intoClipboard(WorldGenChecks.Context context) {
        FakePlayer player = context.player();
        ChunkArea area = context.area();
        select(context);
        ChunkArea.State generated = area.capture();
        player.run("//set stone");
        ChunkArea.State stone = area.capture();

        player.run("//regen -c");
        String changed = area.differences(stone, true);
        require(changed.isEmpty(), "//regen -c should leave the world alone: " + changed + " differ");
        player.run("//paste -o");
        String wrong = area.differences(generated, true);
        require(wrong.isEmpty(), "pasting what //regen -c copied did not restore the terrain: " + wrong + " differ");
        player.run("//undo");
        player.run("//undo");
        return List.of();
    }

    /**
     * Minecraft's world generation no longer allows another seed, and WorldEdit has to say so rather than
     * ignore it.
     */
    static List<String> rejectsSeed(WorldGenChecks.Context context) {
        FakePlayer player = context.player();
        ChunkArea area = context.area();
        select(context);
        player.run("//set stone");
        ChunkArea.State stone = area.capture();

        List<String> errors = player.send("//regen 1234");
        require(!errors.isEmpty(), "//regen with a seed should report an error");
        String changed = area.differences(stone, true);
        require(changed.isEmpty(), "//regen with a seed should change nothing: " + changed + " differ");
        player.run("//undo");
        return List.of();
    }
}
