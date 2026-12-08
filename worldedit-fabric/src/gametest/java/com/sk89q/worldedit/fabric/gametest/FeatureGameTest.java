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

import com.sk89q.worldedit.world.generation.TreeType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Every Minecraft feature through {@code //feature} and every tree through {@code /forestgen}. Each kind has its
 * own code in Minecraft, so one can break on a new version while the rest keep working.
 *
 * <p>Many only generate in the right surroundings, so each is tried in a series of made-up habitats until it
 * changes something. New ones are picked up from the registries.</p>
 */
public class FeatureGameTest {

    // Generate in none of the habitats, so only have to fail cleanly
    private static final Set<String> DOES_NOT_GENERATE = Set.of(
        "minecraft:blue_ice", "minecraft:end_spike", "minecraft:freeze_top_layer", "minecraft:iceberg_blue",
        "minecraft:iceberg_packed", "minecraft:rooted_azalea_tree", "minecraft:void_start_platform");

    // The classes of feature that are known not to be fully undone; see featuresLeaveNothingBehind
    private static final Set<String> NOT_UNDONE = Set.of(
        "BlockBlobFeature", "DeltaFeature", "EndGatewayFeature", "EndIslandFeature", "EndPlatformFeature",
        "EndPodiumFeature", "FallenTreeFeature", "HugeBrownMushroomFeature", "HugeFungusFeature",
        "HugeRedMushroomFeature", "MultifaceGrowthFeature", "OreFeature", "ReplaceBlobsFeature", "SculkPatchFeature",
        "SpikeFeature", "SteppedColumnClusterFeature");

    // Known bug: these trees restrict themselves to biomes, which makes /forestgen throw
    private static final Set<String> TREES_THAT_THROW = Set.of("minecraft:trees_cherry", "minecraft:trees_swamp");

    // Picks one of the other trees
    private static final String RANDOM_TREE = "worldedit:random";

    // Generation is random, so give each a number of goes in each place
    private static final int ATTEMPTS = 8;
    private static final int RADIUS = 2;

    /**
     * Guards against a new Minecraft version breaking a feature, or the undo of one.
     */
    @GameTest(maxTicks = 1200)
    @CommandGameTest.CommandTest("//feature")
    public void featuresGenerateAndCanBeUndone(GameTestHelper helper) {
        check(helper, 4096, "//feature ", features(helper), false);
    }

    /**
     * Known bug: {@code CoreMcServerLevelDelegateProxy} only sees some of the ways Minecraft changes blocks. These
     * features use others, such as {@code setBlockAndUpdate} or writing straight into a chunk section, so what they
     * place stays after {@code //undo}.
     */
    @GameTest(maxTicks = 1200, required = false)
    public void featuresLeaveNothingBehind(GameTestHelper helper) {
        check(helper, 8192, "//feature ", features(helper), true);
    }

    /**
     * Guards against a new Minecraft version breaking a tree, or the undo of one.
     */
    @GameTest(maxTicks = 1200)
    @CommandGameTest.CommandTest("/forestgen")
    public void treesGenerateAndCanBeUndone(GameTestHelper helper) {
        Map<String, Boolean> trees = trees(helper);
        trees.keySet().removeAll(TREES_THAT_THROW);
        check(helper, 12288, "/forestgen 0 ", trees, false);
    }

    /**
     * Known bug: fallen trees stay after {@code //undo}, and some trees throw an error.
     */
    @GameTest(maxTicks = 1200, required = false)
    public void treesLeaveNothingBehind(GameTestHelper helper) {
        check(helper, 16384, "/forestgen 0 ", trees(helper), true);
    }

    /**
     * Every feature id, and whether it is known not to be fully undone.
     */
    private static Map<String, Boolean> features(GameTestHelper helper) {
        Registry<Feature> registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.FEATURE);
        Map<String, Boolean> features = new LinkedHashMap<>();
        registry.keySet().stream().sorted().forEach(id -> features.put(id.toString(), notUndone(registry.getValue(id))));
        return features;
    }

    /**
     * Every tree id, and whether it is known not to be fully undone.
     */
    private static Map<String, Boolean> trees(GameTestHelper helper) {
        Registry<PlacedFeature> registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
        Map<String, Boolean> trees = new LinkedHashMap<>();
        TreeType.REGISTRY.keySet().stream().sorted().filter(id -> !id.equals(RANDOM_TREE)).forEach(id -> {
            PlacedFeature placed = registry.getValue(Identifier.parse(id));
            trees.put(id, placed != null && placed.getFeatures().map(Holder::value).anyMatch(FeatureGameTest::notUndone));
        });
        return trees;
    }

    /**
     * Whether the feature, or one that it picks from, is known not to be fully undone.
     */
    private static boolean notUndone(Feature feature) {
        return NOT_UNDONE.contains(feature.getClass().getSimpleName())
            || feature.getSubFeatures().map(Holder::value).anyMatch(FeatureGameTest::notUndone);
    }

    /**
     * Normally every id has to generate, and those not known to fail must be fully undone. The strict form only
     * looks at the known failures, and expects them to work.
     */
    private void check(GameTestHelper helper, int offset, String command, Map<String, Boolean> ids, boolean strict) {
        boolean trees = command.startsWith("/forestgen");
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        BlockPos floor = new BlockPos(origin.getX(), 40, origin.getZ() + offset);
        ChunkArea.onLoadedChunks(helper, floor, RADIUS, (player, area) -> {
            ServerLevel level = helper.getLevel();
            List<String> problems = new ArrayList<>();
            Map<String, Boolean> pending = new LinkedHashMap<>(ids);
            helper.assertTrue(!ids.isEmpty(), "there should be something to test");
            pending.keySet().removeAll(DOES_NOT_GENERATE);
            ChunkArea.State original = area.capture();
            if (strict) {
                pending.entrySet().removeIf(entry -> !entry.getValue() && !TREES_THAT_THROW.contains(entry.getKey()));
            }

            for (Habitat habitat : Habitat.values()) {
                if (pending.isEmpty()) {
                    break;
                }
                habitat.build(level, floor);
                ChunkArea.State pristine = area.capture();
                // A tree grows on the block the player is in; a feature may want to be in the ground or just above
                for (int height : trees ? new int[] {0} : new int[] {1, 0}) {
                    player.getPlayer().snapTo(floor.getX() + 0.5, floor.getY() + height, floor.getZ() + 0.5, 0, 0);
                    for (var entries = pending.entrySet().iterator(); entries.hasNext();) {
                        var entry = entries.next();
                        String id = entry.getKey();
                        String typed = command + id + (trees ? " 100" : "");
                        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
                            // Otherwise an //undo could reach back to an earlier command, made in other surroundings
                            player.run(helper, "//clearhistory");
                            List<String> errors = player.send(typed);
                            // Failing to generate is the only error that is expected
                            boolean threw = errors.stream().anyMatch(error -> !error.equals("worldedit.feature.failed"));
                            boolean generated = (trees || errors.isEmpty()) && !area.differences(pristine, true).isEmpty();
                            if (threw) {
                                problems.add(id + " failed with " + errors);
                            } else if (generated) {
                                player.send("//undo");
                                String left = area.differences(pristine, strict);
                                if (!left.isEmpty() && (strict || !entry.getValue())) {
                                    problems.add(id + " was not fully undone: " + left + " left over");
                                }
                            }
                            area.restore(pristine);
                            if (threw || generated) {
                                entries.remove();
                                break;
                            }
                        }
                    }
                }
            }
            pending.keySet().forEach(id -> problems.add(id + " was not generated"));
            if (!strict) {
                ids.keySet().stream().filter(DOES_NOT_GENERATE::contains).forEach(id -> {
                    List<String> errors = player.send(command + id);
                    if (!errors.isEmpty() && !errors.equals(List.of("worldedit.feature.failed"))) {
                        problems.add(id + " failed with " + errors);
                    }
                });
            }
            // Take the last habitat away again
            area.restore(original);
            helper.assertTrue(problems.isEmpty(), String.join("\n", problems));
        });
    }

    /**
     * The surroundings to try, with the player's feet in the floor or just above it.
     */
    private enum Habitat {
        GRASS((_, y, _) -> y < 0 ? Blocks.DIRT : y == 0 ? Blocks.GRASS_BLOCK : Blocks.AIR),
        SAND((_, y, _) -> y <= 0 ? Blocks.SAND : Blocks.AIR),
        SNOW((_, y, _) -> y <= 0 ? Blocks.SNOW_BLOCK : Blocks.AIR),
        MUD((_, y, _) -> y <= 0 ? Blocks.MUD : Blocks.AIR),
        STONE((_, _, _) -> Blocks.STONE),
        CAVE((_, y, _) -> y > 0 && y <= 8 ? Blocks.AIR : Blocks.STONE),
        TUNNEL((_, y, z) -> y > 0 && y <= 4 && z == 0 ? Blocks.AIR : Blocks.STONE),
        SHAFT((x, _, z) -> x == 0 && z == 0 ? Blocks.AIR : Blocks.STONE),
        STONE_NICHE((x, y, z) -> x == 1 && z == 0 && (y == 0 || y == 1) ? Blocks.AIR : Blocks.STONE),
        UNDERWATER((_, y, _) -> y <= 0 ? Blocks.GRAVEL : y <= 12 ? Blocks.WATER : Blocks.AIR),
        UNDERWATER_DIRT((_, y, _) -> y <= 0 ? Blocks.DIRT : y <= 12 ? Blocks.WATER : Blocks.AIR),
        POND((_, y, _) -> y < 0 ? Blocks.DIRT : y == 0 ? Blocks.WATER : Blocks.AIR),
        ICE_WATER((_, y, _) -> y <= 0 ? Blocks.PACKED_ICE : y <= 12 ? Blocks.WATER : Blocks.AIR),
        CRIMSON((_, y, _) -> y < 0 ? Blocks.NETHERRACK : y == 0 ? Blocks.CRIMSON_NYLIUM : y <= 12 ? Blocks.AIR : Blocks.NETHERRACK),
        WARPED((_, y, _) -> y < 0 ? Blocks.NETHERRACK : y == 0 ? Blocks.WARPED_NYLIUM : y <= 12 ? Blocks.AIR : Blocks.NETHERRACK),
        NETHER_CAVE((_, y, _) -> y > 0 && y <= 8 ? Blocks.AIR : Blocks.NETHERRACK),
        NETHERRACK((_, _, _) -> Blocks.NETHERRACK),
        NETHER_NICHE((x, y, z) -> x == 1 && z == 0 && (y == 0 || y == 1) ? Blocks.AIR : Blocks.NETHERRACK),
        SOUL_SOIL((_, y, _) -> y <= 0 ? Blocks.SOUL_SOIL : Blocks.AIR),
        BLACKSTONE((_, y, _) -> y > 0 && y <= 8 ? Blocks.AIR : Blocks.BLACKSTONE),
        SNOW_NICHE((x, y, z) -> x == 1 && z == 0 && (y == 0 || y == 1) ? Blocks.AIR : Blocks.SNOW_BLOCK),
        SULFUR_CAVE((_, y, _) -> y > 0 && y <= 8 ? Blocks.AIR : Blocks.SULFUR),
        END((_, y, _) -> y <= 0 ? Blocks.END_STONE : Blocks.AIR),
        SKY((_, _, _) -> Blocks.AIR);

        private final Shape shape;

        Habitat(Shape shape) {
            this.shape = shape;
        }

        void build(ServerLevel level, BlockPos floor) {
            for (BlockPos pos : BlockPos.betweenClosed(floor.offset(-16, -10, -16), floor.offset(16, 20, 16))) {
                Block block = shape.at(pos.getX() - floor.getX(), pos.getY() - floor.getY(), pos.getZ() - floor.getZ());
                ChunkArea.place(level, pos, block.defaultBlockState());
            }
        }
    }

    private interface Shape {
        Block at(int x, int y, int z);
    }
}
