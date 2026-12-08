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

package com.sk89q.worldedit.fabric.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * {@code //structure} and {@code //regen}, which tend to break on a new Minecraft version as they rely on its
 * world generation.
 *
 * <p>Each test works on its own patch of terrain, well away from the other tests. Only block states and entities
 * are compared, apart from where a test says otherwise.</p>
 */
public class WorldGenCommandGameTest {

    // Chunks around the position that are compared; large enough for villages and other sprawling structures
    private static final int STRUCTURE_RADIUS = 8;

    // Flat test terrain is not enough for these to generate, so they only have to fail cleanly
    private static final Set<String> NEEDS_OTHER_TERRAIN = Set.of(
        "minecraft:end_city", "minecraft:mansion", "minecraft:monument");

    // Blocks that these are known to leave behind, by the start of the id; see everyStructureLeavesNothingBehind
    private static final Map<String, Set<Block>> LEAVES_BEHIND = Map.of(
        "minecraft:ruined_portal", Set.of(Blocks.NETHERRACK, Blocks.MAGMA_BLOCK, Blocks.VINE, Blocks.JUNGLE_LEAVES),
        "minecraft:buried_treasure", Set.of(Blocks.SAND),
        "minecraft:igloo", Set.of(Blocks.SNOW_BLOCK, Blocks.AIR));

    // Known to throw in some places; see everyStructureLeavesNothingBehind
    private static final String SOMETIMES_THROWS = "minecraft:ocean_ruin";
    private static final int PLACES_TO_TRY = 5;

    /**
     * Guards against a new Minecraft version breaking a structure, or the undo of one.
     */
    @GameTest(maxTicks = 1200)
    @CommandGameTest.CommandTest("//structure")
    public void structuresCanBeUndone(GameTestHelper helper) {
        checkStructures(helper, 4096, false);
    }

    /**
     * Known bugs: after {@code //undo}, loot, items that popped off, experience orbs, mineshaft chest minecarts and
     * zombie nautiluses remain, and some structures leave blocks. The minecarts are added with
     * {@code addFreshEntity}, which {@code CoreMcServerLevelDelegateProxy} does not intercept. Ocean ruins can also
     * throw a {@code NullPointerException}, when a mob that spawns riding another cannot be saved.
     */
    @GameTest(maxTicks = 1200, required = false)
    public void everyStructureLeavesNothingBehind(GameTestHelper helper) {
        checkStructures(helper, 8192, true);
    }

    private void checkStructures(GameTestHelper helper, int offset, boolean strict) {
        BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(offset, 0, 0);
        ChunkArea.onLoadedChunks(helper, center, STRUCTURE_RADIUS, (player, area) -> {
            List<String> problems = new ArrayList<>();
            List<String> ids = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .keySet().stream().map(Object::toString).sorted().toList();
            helper.assertTrue(!ids.isEmpty(), "there should be structures to test");
            ChunkArea.State pristine = area.capture();
            for (String id : ids) {
                List<String> errors = List.of();
                for (int place = 0; place < PLACES_TO_TRY; place++) {
                    // A structure's layout depends on the chunk it is in
                    player.getPlayer().snapTo(center.getX() + 0.5 + 16 * place, center.getY(), center.getZ() + 0.5, 0, 0);
                    // So that the //undo below cannot reach back to an earlier structure
                    player.run(helper, "//clearhistory");
                    errors = player.send("//structure " + id);
                    boolean knownToThrow = !strict && id.startsWith(SOMETIMES_THROWS)
                        && errors.equals(List.of("worldedit.command.error.report"));
                    if (!knownToThrow) {
                        break;
                    }
                    area.restore(pristine);
                }
                boolean generated = !area.differences(pristine, true).isEmpty();
                if (NEEDS_OTHER_TERRAIN.contains(id)) {
                    if (!errors.isEmpty() && !errors.equals(List.of("worldedit.structure.failed"))) {
                        problems.add(id + " failed with " + errors);
                    }
                } else if (!errors.isEmpty() || !generated) {
                    problems.add(id + " was not generated " + errors);
                }
                if (generated) {
                    player.send("//undo");
                    String left = area.differences(pristine, strict, strict ? _ -> false : knownLeftBehind(id));
                    if (!left.isEmpty()) {
                        problems.add(id + " was not fully undone: " + left + " left over");
                    }
                }
                area.restore(pristine);
            }
            helper.assertTrue(problems.isEmpty(), String.join("\n", problems));
        });
    }

    private static Predicate<BlockState> knownLeftBehind(String id) {
        return state -> LEAVES_BEHIND.entrySet().stream()
            .anyMatch(entry -> id.startsWith(entry.getKey()) && entry.getValue().contains(state.getBlock()));
    }

    /**
     * Chests in structures get their contents from block entity data, which Minecraft fills in through a different
     * path from the blocks.
     */
    @GameTest(maxTicks = 600)
    public void structureChestsKeepTheirLoot(GameTestHelper helper) {
        BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(-8192, 0, 0);
        ChunkArea.onLoadedChunks(helper, center, 3, (player, area) -> {
            ChunkArea.State pristine = area.capture();
            player.run(helper, "//structure minecraft:desert_pyramid");
            long chestsWithLoot = area.blockEntities().stream()
                .filter(blockEntity -> blockEntity instanceof RandomizableContainer container && container.getLootTable() != null)
                .count();
            area.restore(pristine);
            helper.assertTrue(chestsWithLoot > 0, "the chests of a desert pyramid should have a loot table");
        });
    }

    /**
     * Guards against a new Minecraft version breaking {@code //regen}, or the undo of one. The test world is flat,
     * without features or structures, so this does not cover how those are regenerated.
     */
    @GameTest(maxTicks = 600)
    @CommandGameTest.CommandTest("//regen")
    public void regenCommandRestoresTerrainAndCanBeUndone(GameTestHelper helper) {
        BlockPos center = helper.absolutePos(BlockPos.ZERO).offset(-4096, 0, 0);
        ChunkArea.onLoadedChunks(helper, center, 2, (player, area) -> {
            ServerLevel level = helper.getLevel();
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, center.getX(), center.getZ());
            // Straddles four chunks, half in the ground and half in the air
            BlockPos min = new BlockPos((center.getX() & ~15) - 8, surface - 8, (center.getZ() & ~15) - 8);
            BlockPos middle = min.offset(8, 8, 8);
            player.run(helper, "//sel");
            player.run(helper, "//pos1 " + min.getX() + "," + min.getY() + "," + min.getZ());
            player.run(helper, "//pos2 " + (min.getX() + 15) + "," + (min.getY() + 15) + "," + (min.getZ() + 15));
            helper.assertTrue(!level.getBlockState(min).isAir() && level.getBlockState(min.above(15)).isAir(),
                "the selection should reach from the ground into the air");
            helper.assertTrue(!level.getBiome(middle).is(Biomes.JUNGLE), "the test needs a biome other than jungle");

            for (boolean biomes : new boolean[] {false, true}) {
                String command = biomes ? "//regen -b" : "//regen";
                ChunkArea.State generated = area.capture();
                player.run(helper, "//setbiome minecraft:jungle");
                player.run(helper, "//set stone");
                ChunkArea.State stone = area.capture();
                helper.assertTrue(!area.differences(generated, true).isEmpty(), "//set stone should have changed the area");

                player.run(helper, command);
                String wrong = area.differences(generated, true);
                helper.assertTrue(wrong.isEmpty(), command + " did not restore the terrain: " + wrong + " differ");
                helper.assertTrue(level.getBiome(middle).is(Biomes.JUNGLE) != biomes,
                    command + (biomes ? " should restore the biome" : " should leave the biome alone"));

                player.run(helper, "//undo");
                String left = area.differences(stone, true);
                helper.assertTrue(left.isEmpty(), "//undo after " + command + ": " + left + " differ");
                helper.assertTrue(level.getBiome(middle).is(Biomes.JUNGLE), "//undo after " + command + " should restore the biome");
                player.run(helper, "//undo");
                player.run(helper, "//undo");
            }
        });
    }
}
