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

import com.sk89q.worldedit.WorldEdit;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Rules every block-changing command must follow, checked by typing it as a player would.
 */
final class CommandRules {

    static final BlockPos SELECTION_MIN = new BlockPos(2, 2, 2);
    private static final BlockPos SELECTION_MAX = new BlockPos(4, 4, 4);
    private static final int LIMIT = 2;
    // Everything that is reset before each check and compared after it
    private static final BlockPos SCENE_MIN = new BlockPos(-1, 0, -1);
    private static final BlockPos SCENE_MAX = new BlockPos(8, 8, 8);

    static void check(GameTestHelper helper, CommandGameTest.CommandTest test, Runnable checkResult) {
        FakePlayer player = new FakePlayer(Adapt.world(helper.getLevel()));
        try {
            checkUndoAndRedo(helper, player, test, checkResult);
            checkGlobalMask(helper, player, test);
            checkChangeLimit(helper, player, test);
        } finally {
            player.forget();
        }
        helper.succeed();
    }

    private static void checkUndoAndRedo(GameTestHelper helper, FakePlayer player,
                                         CommandGameTest.CommandTest test, Runnable checkResult) {
        prepare(helper, player, test);
        Map<BlockPos, BlockState> before = snapshot(helper);

        run(helper, player, test.value());
        Map<BlockPos, BlockState> after = snapshot(helper);
        int total = differences(before, after);
        helper.assertTrue(total > LIMIT, test.value() + ": changed " + total + " block(s), but must change more than "
            + LIMIT + " for the block limit check to mean anything");
        checkResult.run();

        run(helper, player, "//undo");
        expectSame(helper, test, "//undo did not restore", before);
        run(helper, player, "//redo");
        expectSame(helper, test, "//redo did not reapply", after);
    }

    private static void checkGlobalMask(GameTestHelper helper, FakePlayer player,
                                        CommandGameTest.CommandTest test) {
        prepare(helper, player, test);
        // Nothing in the scene is bedrock, so nothing may change
        run(helper, player, "//gmask bedrock");
        Map<BlockPos, BlockState> before = snapshot(helper);

        run(helper, player, test.value());
        expectSame(helper, test, "ignored the global mask for", before);
        run(helper, player, "//gmask");
    }

    private static void checkChangeLimit(GameTestHelper helper, FakePlayer player,
                                         CommandGameTest.CommandTest test) {
        prepare(helper, player, test);
        run(helper, player, "//limit " + LIMIT);
        Map<BlockPos, BlockState> before = snapshot(helper);

        // Hitting the limit is reported to the player as an error, which is the only error allowed here
        List<String> errors = player.send(test.value());
        helper.assertTrue(errors.stream().allMatch("worldedit.error.max-changes"::equals),
            test.value() + " failed with a block limit: " + errors);
        int changed = differences(before, snapshot(helper));
        helper.assertTrue(changed <= LIMIT,
            test.value() + ": changed " + changed + " blocks with a limit of " + LIMIT);
        run(helper, player, "//limit -1");
    }

    /** Calls the action with each position in the selection, relative to the test. */
    static void forEachSelected(Consumer<BlockPos> action) {
        BlockPos.betweenClosed(SELECTION_MIN, SELECTION_MAX).forEach(action);
    }

    private static void expectSame(GameTestHelper helper, CommandGameTest.CommandTest test, String what,
                                   Map<BlockPos, BlockState> expected) {
        int blocks = differences(expected, snapshot(helper));
        helper.assertTrue(blocks == 0, test.value() + ": " + what + " " + blocks + " block(s)");
    }

    /** Resets the scene and the player's session, then runs the test's setup commands. */
    private static void prepare(GameTestHelper helper, FakePlayer player, CommandGameTest.CommandTest test) {
        BlockPos.betweenClosed(SCENE_MIN, SCENE_MAX)
            .forEach(pos -> helper.getLevel().setBlock(
                helper.absolutePos(pos), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        forEachSelected(pos -> helper.getLevel().setBlock(
            helper.absolutePos(pos), sceneBlock(pos).defaultBlockState(), Block.UPDATE_CLIENTS));

        BlockPos stand = helper.absolutePos(SELECTION_MIN);
        player.moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);

        WorldEdit.getInstance().getSessionManager().get(player).clearHistory();
        run(helper, player, "//gmask");
        run(helper, player, "//limit -1");
        run(helper, player, "//sel");
        run(helper, player, "//pos1 " + coordinates(helper.absolutePos(SELECTION_MIN)));
        run(helper, player, "//pos2 " + coordinates(helper.absolutePos(SELECTION_MAX)));
        for (String command : test.setup()) {
            run(helper, player, command);
        }
    }

    private static String coordinates(BlockPos pos) {
        return pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    /** The block each selected position holds before the command runs. */
    static Block sceneBlock(BlockPos pos) {
        return switch ((pos.getX() + pos.getY() + pos.getZ()) % 3) {
            case 0 -> Blocks.STONE;
            case 1 -> Blocks.DIRT;
            default -> Blocks.AIR;
        };
    }

    /** The test area and a one block margin around it. */
    private static Map<BlockPos, BlockState> snapshot(GameTestHelper helper) {
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        BlockPos.betweenClosed(SCENE_MIN, SCENE_MAX)
            .forEach(pos -> blocks.put(pos.immutable(), helper.getLevel().getBlockState(helper.absolutePos(pos))));
        return blocks;
    }

    private static int differences(Map<BlockPos, BlockState> expected, Map<BlockPos, BlockState> actual) {
        return (int) expected.keySet().stream()
            .filter(pos -> !Objects.equals(expected.get(pos), actual.get(pos)))
            .count();
    }

    /** Types a command that is expected to work. */
    private static void run(GameTestHelper helper, FakePlayer player, String command) {
        List<String> errors = player.send(command);
        helper.assertTrue(errors.isEmpty(), command + " failed: " + errors);
    }

    private CommandRules() {
    }
}
