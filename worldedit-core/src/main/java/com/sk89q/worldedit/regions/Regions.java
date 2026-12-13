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

/**
 * Utility methods relating to {@link Region}s.
 */
public final class Regions {

    private Regions() {
    }

    /**
     * Get the minimum Y coordinate of the given region using the region's
     * {@link Region#getMinimumPoint()} method.
     *
     * @param region the region
     * @return the Y coordinate
     */
    public static double minimumY(Region region) {
        return region.getMinimumPoint().y();
    }

    /**
     * Get the maximum Y coordinate of the given region using the region's
     * {@link Region#getMaximumPoint()} method.
     *
     * @param region the region
     * @return the Y coordinate
     */
    public static double maximumY(Region region) {
        return region.getMaximumPoint().y();
    }

    /**
     * Get the minimum Y coordinate of the given region using the region's
     * {@link Region#getMinimumPoint()} method.
     *
     * @param region the region
     * @return the Y coordinate
     */
    public static int minimumBlockY(Region region) {
        return region.getMinimumPoint().y();
    }

    /**
     * Get the maximum Y coordinate of the given region using the region's
     * {@link Region#getMaximumPoint()} method.
     *
     * @param region the region
     * @return the Y coordinate
     */
    public static int maximumBlockY(Region region) {
        return region.getMaximumPoint().y();
    }

    /**
     * Attempt to get a {@link FlatRegion} from the given region.
     *
     * <p>If the given region is already a {@link FlatRegion}, then the region
     * will be cast and returned. Otherwise, a new {@link CuboidRegion} will
     * be created covers the provided region's minimum and maximum extents.</p>
     *
     * @param region the region
     * @return a flat region
     */
    public static FlatRegion asFlatRegion(Region region) {
        if (region instanceof FlatRegion flatRegion) {
            return flatRegion;
        } else {
            return CuboidRegion.makeCuboid(region);
        }
    }

    /**
     * Get the bounding box of a region and every copy of it shifted by
     * {@code step} repeatedly, for the original plus {@code count} copies.
     *
     * <p>This mirrors how a repeated copy places each copy at the source's own
     * position plus {@code step * i} for {@code i} in {@code [1, count]}. The
     * result is always an axis-aligned cuboid, so a region that is not one, or
     * a step along more than one axis, widens to the enclosing cuboid.</p>
     *
     * @param region the repeated region
     * @param step the offset between consecutive copies, in block units
     * @param count the number of copies after the original
     * @return the bounding box covering the original and every copy
     */
    public static CuboidRegion boundingBoxOfRepeatedCopies(Region region, BlockVector3 step, int count) {
        final BlockVector3 min = region.getMinimumPoint();
        final BlockVector3 max = region.getMaximumPoint();
        final BlockVector3 maxShift = step.multiply(count);
        return new CuboidRegion(
            min.getMinimum(min.add(maxShift)),
            max.getMaximum(max.add(maxShift))
        );
    }

}
