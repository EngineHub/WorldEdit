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

import com.sk89q.worldedit.fabric.internal.FabricWorldEdit;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A square of whole chunks around a position, which can be compared block for block and put back.
 */
record ChunkArea(ServerLevel level, BlockPos center, int radius) {

    // Ticks for forced chunks to start tracking entities, without which leftover entities would go unseen
    private static final int LOAD_TICKS = 40;

    /**
     * The blocks of each section, or null for a section that is all air, and the entities.
     */
    record State(List<PalettedContainer<BlockState>> sections, Set<Entity> entities) {
    }

    /**
     * Runs the check, then succeeds, once the chunks around the position are loaded. The check gets a player
     * standing at the position, with no mask or block limit.
     */
    static void onLoadedChunks(GameTestHelper helper, BlockPos center, int radius,
                               BiConsumer<CommandRules.RecordingPlayer, ChunkArea> check) {
        ServerLevel level = helper.getLevel();
        ChunkArea area = new ChunkArea(level, center, radius);
        area.forEachChunk(chunk -> level.setChunkForced(chunk.getPos().x(), chunk.getPos().z(), true));
        helper.runAfterDelay(LOAD_TICKS, () -> {
            var configuration = FabricWorldEdit.getPlatform().getConfiguration();
            boolean cheatMode = configuration.cheatMode;
            configuration.cheatMode = true;
            CommandRules.RecordingPlayer player = new CommandRules.RecordingPlayer(helper);
            try {
                area.forEachChunk(chunk -> helper.assertTrue(level.areEntitiesLoaded(chunk.getPos().pack()),
                    "entities must be loaded in " + chunk.getPos() + ", or leftover ones would go unseen"));
                player.getPlayer().snapTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, 0, 0);
                player.run(helper, "//gmask");
                player.run(helper, "//limit -1");
                check.accept(player, area);
            } finally {
                configuration.cheatMode = cheatMode;
                level.getServer().getPlayerList().remove(player.getPlayer());
                area.forEachChunk(chunk -> level.setChunkForced(chunk.getPos().x(), chunk.getPos().z(), false));
            }
            helper.succeed();
        });
    }

    /**
     * Whether the entity is of a kind that {@code //undo} is known to leave behind.
     */
    private static boolean isKnownLeftover(Entity entity) {
        return entity instanceof ItemEntity || entity instanceof ExperienceOrb || entity instanceof MinecartChest
            || entity instanceof ZombieNautilus;
    }

    private void forEachChunk(Consumer<LevelChunk> action) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                action.accept(level.getChunk((center.getX() >> 4) + x, (center.getZ() >> 4) + z));
            }
        }
    }

    State capture() {
        List<PalettedContainer<BlockState>> sections = new ArrayList<>();
        forEachChunk(chunk -> {
            for (LevelChunkSection section : chunk.getSections()) {
                sections.add(section.hasOnlyAir() ? null : section.getStates().copy());
            }
        });
        return new State(sections, entities());
    }

    private Set<Entity> entities() {
        double reach = (radius + 0.5) * 16;
        AABB box = new AABB(center).inflate(reach, level.getHeight(), reach);
        return new HashSet<>(level.getEntities((Entity) null, box, entity -> !(entity instanceof ServerPlayer)));
    }

    private interface Difference {
        void accept(BlockPos pos, BlockState was, BlockState is);
    }

    private void forEachDifference(State expected, Difference action) {
        int[] index = {0};
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        forEachChunk(chunk -> {
            for (int section = 0; section < chunk.getSections().length; section++) {
                PalettedContainer<BlockState> before = expected.sections().get(index[0]++);
                LevelChunkSection current = chunk.getSections()[section];
                // Most of the world is sky, and looking through it block by block takes far too long
                if (before == null && current.hasOnlyAir()) {
                    continue;
                }
                int bottom = chunk.getSectionYFromSectionIndex(section) << 4;
                for (int x = 0; x < 16; x++) {
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            BlockState was = before == null ? Blocks.AIR.defaultBlockState() : before.get(x, y, z);
                            BlockState is = current.getBlockState(x, y, z);
                            if (was != is) {
                                pos.set(chunk.getPos().getMinBlockX() + x, bottom + y, chunk.getPos().getMinBlockZ() + z);
                                action.accept(pos, was, is);
                            }
                        }
                    }
                }
            }
        });
    }

    /**
     * Describes how the area differs from the state, or returns an empty string if it does not. One kind of air
     * counts as another, and the kinds of entity that are known to be left behind are only counted when asked for.
     */
    String differences(State expected, boolean countKnownLeftovers) {
        return differences(expected, countKnownLeftovers, _ -> false);
    }

    /**
     * As {@link #differences(State, boolean)}, but overlooking blocks that are now of an allowed kind.
     */
    String differences(State expected, boolean countKnownLeftovers, Predicate<BlockState> allowed) {
        int[] blocks = {0};
        Map<String, Integer> found = new TreeMap<>();
        forEachDifference(expected, (_, was, is) -> {
            if ((!was.isAir() || !is.isAir()) && !allowed.test(is)) {
                blocks[0]++;
                found.merge(was.getBlock().getDescriptionId() + ">" + is.getBlock().getDescriptionId(), 1, Integer::sum);
            }
        });
        int entities = 0;
        for (Entity entity : entities()) {
            if (!expected.entities().contains(entity) && (countKnownLeftovers || !isKnownLeftover(entity))) {
                entities++;
                String name = entity instanceof ItemEntity item
                    ? "item " + item.getItem().getItem().getDescriptionId() : entity.getType().getDescriptionId();
                found.merge(name, 1, Integer::sum);
            }
        }
        return blocks[0] == 0 && entities == 0 ? "" : blocks[0] + " block(s) and " + entities + " entity(ies) " + found;
    }

    List<BlockEntity> blockEntities() {
        List<BlockEntity> blockEntities = new ArrayList<>();
        forEachChunk(chunk -> blockEntities.addAll(chunk.getBlockEntities().values()));
        return blockEntities;
    }

    /**
     * Puts the blocks back and removes the entities that were not there.
     */
    void restore(State state) {
        forEachDifference(state, (pos, was, _) -> place(level, pos, was));
        entities().stream().filter(entity -> !state.entities().contains(entity)).forEach(Entity::discard);
    }

    /**
     * Sets a block without it reacting to its neighbours, or them to it.
     */
    static void place(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS);
    }
}
