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

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Every game test, for each platform to register.
 */
public final class GameTests {

    /**
     * The namespace of the tests, as in {@code /test run worldedit-gametest:*}.
     */
    public static final String NAMESPACE = "worldedit-gametest";

    /**
     * The empty 8x8x8 area that every test gets.
     */
    public static final Identifier STRUCTURE = Identifier.fromNamespaceAndPath(NAMESPACE, "empty");

    // Add new test classes here
    static final List<Class<?>> CLASSES = List.of(
        BiomeGameTest.class,
        BlockEntityNbtGameTest.class,
        BlockRoundTripGameTest.class,
        CommandCoverageGameTest.class,
        CommandGameTest.class,
        EntityCopyPasteGameTest.class,
        GenerationGameTest.class,
        PlayerGameTest.class,
        RegenGameTest.class,
        RegistrationGameTest.class,
        SetCuboidGameTest.class,
        SideEffectsGameTest.class,
        SnapshotRestoreGameTest.class,
        TransformSweepGameTest.class,
        WorldGenGameTest.class
    );

    private static final Logger LOGGER = LogManager.getLogger();

    private GameTests() {
    }

    /**
     * A test as a platform registers it.
     *
     * @param id the id, the same on every platform
     * @param maxTicks how long it may take
     * @param required whether a failure fails the run
     * @param body the test
     */
    public record TestCase(Identifier id, int maxTicks, boolean required, Consumer<GameTestHelper> body) {
    }

    /**
     * Get every test, as it should run on the current {@link TestPlatform}.
     *
     * @return the tests
     */
    public static List<TestCase> all() {
        TestPlatform platform = TestPlatform.get();
        List<TestCase> tests = new ArrayList<>();
        for (Class<?> testClass : CLASSES) {
            Arrays.stream(testClass.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(GameTest.class))
                .sorted(Comparator.comparing(Method::getName))
                .forEach(method -> tests.add(testCase(platform, testClass, method)));
        }
        List<String> ids = tests.stream().map(test -> test.id().getPath()).toList();
        for (Map<String, String> listed : List.of(platform.skipped(), platform.knownFailures())) {
            List<String> unknown = listed.keySet().stream().filter(id -> !ids.contains(id)).toList();
            if (!unknown.isEmpty()) {
                throw new IllegalStateException("No such tests, but listed for this platform: " + unknown);
            }
        }
        return tests;
    }

    private static TestCase testCase(TestPlatform platform, Class<?> testClass, Method method) {
        GameTest test = method.getAnnotation(GameTest.class);
        String path = path(testClass, method);
        Consumer<GameTestHelper> body = helper -> invoke(testClass, method, helper);
        CommandGameTest.CommandTest command = method.getAnnotation(CommandGameTest.CommandTest.class);
        if (testClass == CommandGameTest.class && command != null) {
            Consumer<GameTestHelper> checkResult = body;
            body = helper -> CommandRules.check(helper, command, () -> checkResult.accept(helper));
        }

        boolean required = test.required();
        String skipped = platform.skipped().get(path);
        String known = platform.knownFailures().get(path);
        if (skipped != null) {
            body = helper -> {
                LOGGER.info("Skipped {}: {}", path, skipped);
                helper.succeed();
            };
        } else if (known != null) {
            required = false;
            Consumer<GameTestHelper> expectedToFail = body;
            body = helper -> {
                KnownFailure.watch(helper, path);
                expectedToFail.accept(helper);
            };
        }
        return new TestCase(Identifier.fromNamespaceAndPath(NAMESPACE, path), test.maxTicks(), required, body);
    }

    // The rule Fabric's own annotation uses, e.g. command_game_test_set
    private static String path(Class<?> testClass, Method method) {
        return (testClass.getSimpleName() + "_" + method.getName())
            .replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
    }

    private static void invoke(Class<?> testClass, Method method, GameTestHelper helper) {
        try {
            method.invoke(testClass.getConstructor().newInstance(), helper);
        } catch (InvocationTargetException e) {
            // Assertion failures have to arrive as they are, to be reported properly
            if (e.getCause() instanceof RuntimeException failure) {
                throw failure;
            }
            if (e.getCause() instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Describe what the current platform skips or expects to fail.
     */
    static String platformExceptions() {
        TestPlatform platform = TestPlatform.get();
        return "skipped " + describe(platform.skipped()) + ", known to fail " + describe(platform.knownFailures());
    }

    private static String describe(Map<String, String> tests) {
        return tests.entrySet().stream().map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
            .sorted().collect(Collectors.joining(", ", "[", "]"));
    }
}
