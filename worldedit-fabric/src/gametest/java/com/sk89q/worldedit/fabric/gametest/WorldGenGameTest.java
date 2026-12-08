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

import com.sk89q.worldedit.fabric.FabricAdapter;
import com.sk89q.worldedit.worldgentest.CheckRun;
import com.sk89q.worldedit.worldgentest.WorldGenChecks;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Runs the world generation checks shared by all platforms, which are in {@code worldgen-tests}. There is one
 * method for each of {@link WorldGenChecks#all()}.
 */
public class WorldGenGameTest {

    private static final Logger LOGGER = LogManager.getLogger();

    // Checks that Fabric cannot do, with the reason
    private static final Map<String, String> SKIPPED = Map.of();

    @GameTest(maxTicks = 1200)
    @CommandGameTest.CommandTest("//structure")
    public void structures(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200, required = false)
    public void structuresStrict(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200)
    public void structureLoot(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200)
    @CommandGameTest.CommandTest("//feature")
    public void features(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200, required = false)
    public void featuresStrict(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200)
    @CommandGameTest.CommandTest("/forestgen")
    public void trees(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200, required = false)
    public void treesStrict(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200)
    @CommandGameTest.CommandTest("//regen")
    public void regen(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200)
    public void regenIntoClipboard(GameTestHelper helper) {
        run(helper);
    }

    @GameTest(maxTicks = 1200)
    public void regenRejectsSeed(GameTestHelper helper) {
        run(helper);
    }

    /**
     * Runs the check named like the calling method.
     */
    private static void run(GameTestHelper helper) {
        String name = StackWalker.getInstance().walk(frames -> frames.skip(1).findFirst().orElseThrow().getMethodName());
        if (SKIPPED.containsKey(name)) {
            LOGGER.info("Skipping world generation check {}: {}", name, SKIPPED.get(name));
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        CheckRun run = new CheckRun(WorldGenChecks.named(name), FabricAdapter.get().fromNativeWorld(level), level,
            helper.absolutePos(BlockPos.ZERO));
        helper.onEachTick(() -> {
            if (run.tick()) {
                helper.assertTrue(run.problems().isEmpty(), String.join("\n", run.problems()));
                helper.succeed();
            }
        });
    }

    /**
     * Keeps a new check from being left out of this platform.
     */
    @GameTest
    public void everyCheckHasATest(GameTestHelper helper) {
        for (WorldGenChecks.Check check : WorldGenChecks.all()) {
            try {
                GameTest test = WorldGenGameTest.class.getMethod(check.name(), GameTestHelper.class).getAnnotation(GameTest.class);
                helper.assertTrue(test != null && test.required() == check.required(),
                    check.name() + " should be a @GameTest with required = " + check.required());
            } catch (NoSuchMethodException _) {
                helper.fail("WorldGenGameTest needs a method for the check " + check.name());
            }
        }
        helper.succeed();
    }
}
