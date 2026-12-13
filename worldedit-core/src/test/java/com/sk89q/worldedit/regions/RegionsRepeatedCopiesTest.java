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

package com.sk89q.worldedit.regions;

import com.sk89q.worldedit.math.BlockVector3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionsRepeatedCopiesTest {
    private static final CuboidRegion CUBE = new CuboidRegion(
        BlockVector3.at(0, 0, 0),
        BlockVector3.at(2, 2, 2)
    );

    @Test
    void forwardStackCoversOriginalAndCopies() {
        CuboidRegion bounds = Regions.boundingBoxOfRepeatedCopies(CUBE, BlockVector3.at(3, 0, 0), 3);

        assertEquals(BlockVector3.at(0, 0, 0), bounds.getMinimumPoint());
        assertEquals(BlockVector3.at(11, 2, 2), bounds.getMaximumPoint());
    }

    @Test
    void negativeStackMovesTheMinimumCorner() {
        CuboidRegion bounds = Regions.boundingBoxOfRepeatedCopies(CUBE, BlockVector3.at(0, -3, 0), 2);

        assertEquals(BlockVector3.at(0, -6, 0), bounds.getMinimumPoint());
        assertEquals(BlockVector3.at(2, 2, 2), bounds.getMaximumPoint());
    }

    @Test
    void diagonalStackWidensBothAxes() {
        CuboidRegion bounds = Regions.boundingBoxOfRepeatedCopies(CUBE, BlockVector3.at(3, 0, 3), 1);

        assertEquals(BlockVector3.at(0, 0, 0), bounds.getMinimumPoint());
        assertEquals(BlockVector3.at(5, 2, 5), bounds.getMaximumPoint());
    }

    @Test
    void zeroCopiesLeavesTheRegionAlone() {
        CuboidRegion bounds = Regions.boundingBoxOfRepeatedCopies(CUBE, BlockVector3.at(3, 0, 0), 0);

        assertEquals(CUBE.getMinimumPoint(), bounds.getMinimumPoint());
        assertEquals(CUBE.getMaximumPoint(), bounds.getMaximumPoint());
    }

    @Test
    void coversEveryIntermediateCopy() {
        final int count = 4;
        final BlockVector3 step = BlockVector3.at(3, 0, 0);
        CuboidRegion bounds = Regions.boundingBoxOfRepeatedCopies(CUBE, step, count);

        for (int copy = 0; copy <= count; copy++) {
            BlockVector3 shift = step.multiply(copy);
            assertTrue(bounds.contains(CUBE.getMinimumPoint().add(shift)));
            assertTrue(bounds.contains(CUBE.getMaximumPoint().add(shift)));
        }
    }
}
