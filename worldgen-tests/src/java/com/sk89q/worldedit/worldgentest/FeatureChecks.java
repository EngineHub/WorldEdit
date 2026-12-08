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

import com.sk89q.worldedit.world.generation.TreeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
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
 *
 * <p>The strict forms reproduce known bugs. The proxy that watches world generation only sees some of the ways
 * Minecraft changes blocks, and features that use others, such as {@code setBlockAndUpdate} or writing straight
 * into a chunk section, are not undone. Some trees also throw.</p>
 */
final class FeatureChecks {

    // Generate in none of the habitats, so only have to fail cleanly
    private static final Set<String> DOES_NOT_GENERATE = Set.of(
        "minecraft:blue_ice", "minecraft:end_spike", "minecraft:freeze_top_layer", "minecraft:iceberg_blue",
        "minecraft:iceberg_packed", "minecraft:rooted_azalea_tree", "minecraft:void_start_platform");

    // The classes of feature that are known not to be fully undone; see the featuresStrict check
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

    private FeatureChecks() {
    }

    static List<String> features(WorldGenChecks.Context context, boolean strict) {
        return check(context, "//feature ", featureIds(context.level()), strict);
    }

    static List<String> trees(WorldGenChecks.Context context, boolean strict) {
        Map<String, Boolean> trees = treeIds(context.level());
        if (!strict) {
            trees.keySet().removeAll(TREES_THAT_THROW);
        }
        return check(context, "/forestgen 0 ", trees, strict);
    }

    /**
     * Every feature id, and whether it is known not to be fully undone.
     */
    private static Map<String, Boolean> featureIds(ServerLevel level) {
        Registry<Feature> registry = level.registryAccess().lookupOrThrow(Registries.FEATURE);
        Map<String, Boolean> features = new LinkedHashMap<>();
        registry.keySet().stream().sorted().forEach(id -> features.put(id.toString(), notUndone(registry.getValue(id))));
        return features;
    }

    /**
     * Every tree id, and whether it is known not to be fully undone.
     */
    private static Map<String, Boolean> treeIds(ServerLevel level) {
        Registry<PlacedFeature> registry = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
        Map<String, Boolean> trees = new LinkedHashMap<>();
        TreeType.REGISTRY.keySet().stream().sorted().filter(id -> !id.equals(RANDOM_TREE)).forEach(id -> {
            PlacedFeature placed = registry.getValue(Identifier.parse(id));
            trees.put(id, placed != null && placed.getFeatures().map(Holder::value).anyMatch(FeatureChecks::notUndone));
        });
        return trees;
    }

    /**
     * Whether the feature, or one that it picks from, is known not to be fully undone.
     */
    private static boolean notUndone(Feature feature) {
        return NOT_UNDONE.contains(feature.getClass().getSimpleName())
            || feature.getSubFeatures().map(Holder::value).anyMatch(FeatureChecks::notUndone);
    }

    /**
     * Normally every id has to generate, and those not known to fail must be fully undone. The strict form only
     * looks at the known failures, and expects them to work.
     */
    private static List<String> check(WorldGenChecks.Context context, String command, Map<String, Boolean> ids,
                                      boolean strict) {
        boolean trees = command.startsWith("/forestgen");
        BlockPos floor = context.center();
        FakePlayer player = context.player();
        ChunkArea area = context.area();
        ServerLevel level = context.level();
        List<String> problems = new ArrayList<>();
        Map<String, Boolean> pending = new LinkedHashMap<>(ids);
        CheckFailure.require(!ids.isEmpty(), "there should be something to test");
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
                player.moveTo(floor.getX() + 0.5, floor.getY() + height, floor.getZ() + 0.5);
                for (var entries = pending.entrySet().iterator(); entries.hasNext();) {
                    var entry = entries.next();
                    String id = entry.getKey();
                    String typed = command + id + (trees ? " 100" : "");
                    for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
                        // Otherwise an //undo could reach back to an earlier command, made in other surroundings
                        player.run("//clearhistory");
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
        return problems;
    }
}
