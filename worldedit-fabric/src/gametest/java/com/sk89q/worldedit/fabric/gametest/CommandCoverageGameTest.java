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

import com.sk89q.worldedit.WorldEdit;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.enginehub.piston.Command;
import org.enginehub.piston.part.SubCommandPart;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Fails when a command has no test marked with {@link CommandGameTest.CommandTest}.
 *
 * <p>Only the tests in {@link CommandGameTest} also check redo, the global mask and the block limit. The world
 * generation tests elsewhere check generating and undoing.</p>
 */
public class CommandCoverageGameTest {

    @GameTest
    public void everyCommandHasATest(GameTestHelper helper) {
        Set<String> registered = new TreeSet<>();
        WorldEdit.getInstance().getPlatformManager().getPlatformCommandManager().getCommandManager()
            .getAllCommands()
            .forEach(command -> collectNames("/", command, registered));

        Set<String> withTest = Stream.of(CommandGameTest.class, WorldGenCommandGameTest.class, FeatureGameTest.class)
            .flatMap(testClass -> Arrays.stream(testClass.getDeclaredMethods()))
            .filter(method -> method.isAnnotationPresent(GameTest.class))
            .map(method -> method.getAnnotation(CommandGameTest.CommandTest.class))
            .filter(Objects::nonNull)
            .map(test -> nameOf(test.value(), registered))
            .collect(Collectors.toCollection(TreeSet::new));
        Set<String> grandfathered = readUncovered();

        Set<String> missing = new TreeSet<>(registered);
        missing.removeAll(withTest);
        missing.removeAll(grandfathered);
        Set<String> stale = new TreeSet<>(grandfathered);
        stale.removeIf(name -> registered.contains(name) && !withTest.contains(name));

        helper.assertTrue(missing.isEmpty(), "New commands need a @GameTest @CommandTest method in CommandGameTest (or, if they never "
            + "change blocks, a line in commands-without-tests.txt): " + missing);
        helper.assertTrue(stale.isEmpty(),
            "Remove these from commands-without-tests.txt, they are covered or gone: " + stale);
        helper.succeed();
    }

    private static void collectNames(String prefix, Command command, Set<String> names) {
        List<SubCommandPart> subCommands = command.getParts().stream()
            .filter(SubCommandPart.class::isInstance)
            .map(SubCommandPart.class::cast)
            .toList();
        String name = prefix + command.getName();
        // With an optional sub-command, such as //expand's "vert", the command also does something on its own
        if (subCommands.stream().noneMatch(SubCommandPart::isRequired)) {
            names.add(name);
        }
        subCommands.forEach(part -> part.getCommands()
            .forEach(sub -> collectNames(name + " ", sub, names)));
    }

    /** The longest registered command name that the typed command starts with. */
    private static String nameOf(String typed, Set<String> registered) {
        return registered.stream()
            .filter(name -> typed.equals(name) || typed.startsWith(name + " "))
            .max((a, b) -> Integer.compare(a.length(), b.length()))
            .orElse(typed);
    }

    private static Set<String> readUncovered() {
        try (InputStream in = Objects.requireNonNull(
                 CommandCoverageGameTest.class.getResourceAsStream("/commands-without-tests.txt"));
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .collect(Collectors.toCollection(TreeSet::new));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
