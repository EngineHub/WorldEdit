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

import net.fabricmc.fabric.api.gametest.v1.CustomTestMethodInvoker;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Tests of commands that change blocks, one each. See {@code TESTING.md}.
 *
 * <p><strong>Adding a command? Add a method here</strong> with {@link GameTest} and {@link CommandTest}. The body checks
 * what the command did. The test also checks that it undoes, redoes, and respects the global mask and the block
 * change limit.</p>
 *
 * <p>Every test starts from the same scene: a 3x3x3 selection holding a mix of stone, dirt and air, with the player
 * standing at its minimum corner. Along X from that corner the blocks are stone, dirt, air. The command must change
 * more than two blocks, and stay within one block of the test area's sides and top, and not go below it.</p>
 */
public class CommandGameTest implements CustomTestMethodInvoker {

    @GameTest
    @CommandTest("//set glass")
    public void set(GameTestHelper helper) {
        CommandRules.forEachSelected(pos -> helper.assertBlockPresent(Blocks.GLASS, pos));
    }

    @GameTest
    @CommandTest("//replace stone glass")
    public void replace(GameTestHelper helper) {
        CommandRules.forEachSelected(pos -> {
            Block before = CommandRules.sceneBlock(pos);
            helper.assertBlockPresent(before == Blocks.STONE ? Blocks.GLASS : before, pos);
        });
    }

    @GameTest
    @CommandTest(value = "//paste", setup = {"//copy", "//set glass"})
    public void paste(GameTestHelper helper) {
        CommandRules.forEachSelected(pos -> helper.assertBlockPresent(CommandRules.sceneBlock(pos), pos));
    }

    @Override
    public void invokeTestMethod(GameTestHelper helper, Method method) {
        CommandRules.check(helper, method.getAnnotation(CommandTest.class), () -> checkResult(helper, method));
    }

    /** Runs the test method's own assertions, keeping their failure messages. */
    private void checkResult(GameTestHelper helper, Method method) {
        try {
            method.invoke(this, helper);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException failure) {
                throw failure;
            }
            throw new IllegalStateException(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The command a test checks. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface CommandTest {
        /** The command, as typed. */
        String value();

        /** Commands to run first, which are not checked. */
        String[] setup() default {};
    }
}
