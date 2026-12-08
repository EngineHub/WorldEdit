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

import net.minecraft.core.registries.Registries;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * {@code //structure} on every structure the game has.
 */
final class StructureChecks {

    // Flat test terrain is not enough for these to generate, so they only have to fail cleanly
    private static final Set<String> NEEDS_OTHER_TERRAIN = Set.of(
        "minecraft:end_city", "minecraft:mansion", "minecraft:monument");

    // Blocks that these are known to leave behind, by the start of the id
    private static final Map<String, Set<Block>> LEAVES_BEHIND = Map.of(
        "minecraft:ruined_portal", Set.of(Blocks.NETHERRACK, Blocks.MAGMA_BLOCK, Blocks.VINE, Blocks.JUNGLE_LEAVES),
        "minecraft:buried_treasure", Set.of(Blocks.SAND),
        "minecraft:igloo", Set.of(Blocks.SNOW_BLOCK, Blocks.AIR));

    // These place zombies, and one that happens to spawn riding another mob makes the command throw, so they are
    // tried in a few places. By the start of the id.
    private static final List<String> SOMETIMES_THROWS = List.of(
        "minecraft:igloo", "minecraft:ocean_ruin", "minecraft:village_");
    private static final int PLACES_TO_TRY = 5;

    private static final Logger LOGGER = LogManager.getLogger();

    private StructureChecks() {
    }

    /**
     * Guards against a new Minecraft version breaking a structure, or the undo of one.
     *
     * <p>The strict form reproduces known bugs: after {@code //undo}, loot, items that popped off, experience orbs,
     * mineshaft chest minecarts and zombie nautiluses remain, and some structures leave blocks. The minecarts are
     * added with {@code addFreshEntity}, which the Fabric and NeoForge proxy that watches world generation does not
     * intercept. A zombie
     * that spawns riding another mob, as in villages and ocean ruins, can leave both behind, or make the command
     * throw a {@code NullPointerException} because a rider cannot be saved.</p>
     */
    static List<String> structures(WorldGenChecks.Context context, boolean strict) {
        FakePlayer player = context.player();
        ChunkArea area = context.area();
        List<String> problems = new ArrayList<>();
        List<String> ids = context.level().registryAccess().lookupOrThrow(Registries.STRUCTURE)
            .keySet().stream().map(Object::toString).sorted().toList();
        CheckFailure.require(!ids.isEmpty(), "there should be structures to test");
        ChunkArea.State pristine = area.capture();
        for (String id : ids) {
            List<String> errors = List.of();
            for (int place = 0; place < PLACES_TO_TRY; place++) {
                // A structure's layout depends on the chunk it is in
                player.moveTo(context.center().getX() + 0.5 + 16 * place, context.center().getY(), context.center().getZ() + 0.5);
                // So that the //undo below cannot reach back to an earlier structure
                player.run("//clearhistory");
                errors = player.send("//structure " + id);
                boolean knownToThrow = !strict && SOMETIMES_THROWS.stream().anyMatch(id::startsWith)
                    && errors.equals(List.of("worldedit.command.error.report"));
                if (!knownToThrow) {
                    break;
                }
                LOGGER.info("{} threw, as it can with a riding zombie; trying another place", id);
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
                // A zombie that spawns riding another mob can be added to the world twice, and //undo only removes one.
                // The mob it rides is not removed either.
                ChunkArea.State expected = strict ? pristine : pristine.withEntities(area.zombieJockeys());
                player.send("//undo");
                String left = area.differences(expected, strict, strict ? _ -> false : knownLeftBehind(id));
                if (!left.isEmpty()) {
                    problems.add(id + " was not fully undone: " + left + " left over");
                }
            }
            area.restore(pristine);
        }
        return problems;
    }

    private static Predicate<BlockState> knownLeftBehind(String id) {
        return state -> LEAVES_BEHIND.entrySet().stream()
            .anyMatch(entry -> id.startsWith(entry.getKey()) && entry.getValue().contains(state.getBlock()));
    }

    /**
     * Chests in structures get their contents from block entity data, which Minecraft fills in through a different
     * path from the blocks.
     */
    static List<String> loot(WorldGenChecks.Context context) {
        ChunkArea.State pristine = context.area().capture();
        context.player().run("//structure minecraft:desert_pyramid");
        long chestsWithLoot = context.area().blockEntities().stream()
            .filter(blockEntity -> blockEntity instanceof RandomizableContainer container && container.getLootTable() != null)
            .count();
        context.area().restore(pristine);
        return chestsWithLoot > 0 ? List.of() : List.of("the chests of a desert pyramid should have a loot table");
    }
}
