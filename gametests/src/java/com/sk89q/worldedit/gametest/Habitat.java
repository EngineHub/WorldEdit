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

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The surroundings to try a feature or tree in, with the player's feet in the floor or just above it.
 */
@SuppressWarnings("ImmutableEnumChecker")
enum Habitat {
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
    SKY((_, _, _) -> Blocks.AIR),
    // Fossils are buried 15 to 25 blocks down. Last, as the other habitats do not reach down to take it away again
    DEEP_STONE(32, (_, _, _) -> Blocks.STONE);

    private final int depth;
    private final Shape shape;

    Habitat(Shape shape) {
        this(10, shape);
    }

    Habitat(int depth, Shape shape) {
        this.depth = depth;
        this.shape = shape;
    }

    void build(ServerLevel level, BlockPos floor) {
        for (BlockPos pos : BlockPos.betweenClosed(floor.offset(-16, -depth, -16), floor.offset(16, 20, 16))) {
            Block block = shape.at(pos.getX() - floor.getX(), pos.getY() - floor.getY(), pos.getZ() - floor.getZ());
            ChunkArea.place(level, pos, block.defaultBlockState());
        }
    }

    private interface Shape {
        Block at(int x, int y, int z);
    }
}
