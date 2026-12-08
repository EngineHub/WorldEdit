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

import com.sk89q.worldedit.extent.transform.BlockTransformExtent;
import com.sk89q.worldedit.math.transform.AffineTransform;
import com.sk89q.worldedit.math.transform.Transform;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Rotates and flips every state of every block in the game's registry, so blocks that a Minecraft update adds are
 * covered without anyone listing them. {@code BlockTransformExtentTest} does the same for a hand-picked set of blocks.
 *
 * <p>Both tests report the first failing state of each block type. Blocks with a known bug are listed with the bug;
 * a new failure fails the test, and so does a listed block that passes now (remove it from the list).</p>
 */
public class TransformSweepGameTest {
    private static final Transform ROTATE_90 = new AffineTransform().rotateY(-90);
    private static final Transform ROTATE_NEG_90 = new AffineTransform().rotateY(90);
    private static final List<Transform> FLIPS = List.of(
        new AffineTransform().scale(-1, 1, 1),
        new AffineTransform().scale(1, -1, 1),
        new AffineTransform().scale(1, 1, -1)
    );
    private static final List<Transform> SIDEWAYS = List.of(
        new AffineTransform().rotateX(90),
        new AffineTransform().rotateX(-90),
        new AffineTransform().rotateZ(90),
        new AffineTransform().rotateZ(-90)
    );

    // Bug: a vertical flip turns a down-facing hopper sideways (BlockTransformExtentTest.downFacingHopperSurvivesVerticalFlip)
    private static final Map<String, String> KNOWN_AROUND_Y = Map.of(
        "minecraft:hopper", "flipping vertically changes a down-facing hopper"
    );

    // Bug: rails throw a NullPointerException when rotated about X or Z (BlockTransformExtentTest.railRotatedAboutHorizontalAxisDoesNotThrow)
    private static final Map<String, String> KNOWN_SIDEWAYS = Map.of(
        "minecraft:rail", "NullPointerException",
        "minecraft:powered_rail", "NullPointerException",
        "minecraft:detector_rail", "NullPointerException",
        "minecraft:activator_rail", "NullPointerException"
    );

    @GameTest
    public void turningAroundYAndFlippingAreReversibleForEveryBlock(GameTestHelper helper) {
        Map<String, String> failures = new TreeMap<>();
        for (BlockType type : BlockType.REGISTRY) {
            for (BlockState state : type.getAllStates()) {
                String problem = problemAroundY(state);
                if (problem != null) {
                    failures.put(type.id(), problem);
                    break;
                }
            }
        }
        check(helper, failures, KNOWN_AROUND_Y, "rotating around Y or flipping");
        helper.succeed();
    }

    @GameTest
    public void turningAroundXAndZKeepsAValidStateForEveryBlock(GameTestHelper helper) {
        Map<String, String> failures = new TreeMap<>();
        for (BlockType type : BlockType.REGISTRY) {
            for (BlockState state : type.getAllStates()) {
                String problem = problemSideways(state);
                if (problem != null) {
                    failures.put(type.id(), problem);
                    break;
                }
            }
        }
        check(helper, failures, KNOWN_SIDEWAYS, "rotating around X or Z");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, Map<String, String> failures, Map<String, String> known,
                              String what) {
        Map<String, String> unexpected = new TreeMap<>(failures);
        unexpected.keySet().removeAll(known.keySet());
        helper.assertTrue(unexpected.isEmpty(), "new failures when " + what + ": " + unexpected);

        Map<String, String> fixed = new TreeMap<>(known);
        fixed.keySet().removeAll(failures.keySet());
        helper.assertTrue(fixed.isEmpty(), "these no longer fail when " + what + "; remove them from the list: "
            + fixed.keySet());
    }

    private static BlockState times(BlockState state, Transform transform, int times) {
        BlockState result = state;
        for (int i = 0; i < times; i++) {
            result = BlockTransformExtent.transform(result, transform);
        }
        return result;
    }

    private static String problemAroundY(BlockState base) {
        try {
            if (!base.equals(times(base, ROTATE_90, 4))) {
                return "4 quarter turns do not return " + base + ", got " + times(base, ROTATE_90, 4);
            }
            if (!base.equals(times(base, ROTATE_NEG_90, 4))) {
                return "4 quarter turns back do not return " + base + ", got " + times(base, ROTATE_NEG_90, 4);
            }
            BlockState rotated = BlockTransformExtent.transform(base, ROTATE_90);
            if (!base.equals(BlockTransformExtent.transform(rotated, ROTATE_90.inverse()))) {
                return "a quarter turn and its inverse do not return " + base;
            }
            for (Transform flip : FLIPS) {
                if (!base.equals(times(base, flip, 2))) {
                    return "flipping twice does not return " + base + ", got " + times(base, flip, 2);
                }
            }
            return sameKindOfState(base, rotated);
        } catch (RuntimeException e) {
            return "threw " + e + " for " + base;
        }
    }

    private static String problemSideways(BlockState base) {
        try {
            for (Transform transform : SIDEWAYS) {
                String problem = sameKindOfState(base, BlockTransformExtent.transform(base, transform));
                if (problem != null) {
                    return problem;
                }
            }
            return null;
        } catch (RuntimeException e) {
            return "threw " + e + " for " + base;
        }
    }

    private static String sameKindOfState(BlockState before, BlockState after) {
        if (after == null) {
            return "no state for " + before;
        }
        if (!before.getBlockType().equals(after.getBlockType())
            || before.getStates().size() != after.getStates().size()) {
            return "turned " + before + " into a different kind of block: " + after;
        }
        return null;
    }
}
