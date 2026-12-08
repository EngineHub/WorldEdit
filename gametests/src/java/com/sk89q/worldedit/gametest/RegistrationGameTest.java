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

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Guards against a run that passes only because tests were not registered. Minecraft calls that a success, so this
 * also writes a file that the build looks for.
 */
public class RegistrationGameTest {

    private static final Logger LOGGER = LogManager.getLogger();

    @GameTest
    public void allTestsRegistered(GameTestHelper helper) {
        Set<String> expected = GameTests.all().stream()
            .map(test -> test.id().toString())
            .collect(Collectors.toCollection(TreeSet::new));
        Set<String> registered = helper.getLevel().registryAccess().lookupOrThrow(Registries.TEST_INSTANCE)
            .keySet().stream()
            .filter(id -> id.getNamespace().equals(GameTests.NAMESPACE))
            .map(Identifier::toString)
            .collect(Collectors.toCollection(TreeSet::new));
        helper.assertValueEqual(registered, expected, "registered tests");
        LOGGER.info("{} game tests; on this platform {}", expected.size(), GameTests.platformExceptions());

        // Set by the build, but not when playing with the tests in a client
        String marker = System.getProperty("worldedit.gametest.marker");
        if (marker != null) {
            try {
                Files.writeString(Path.of(marker), String.join("\n", expected), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        helper.succeed();
    }
}
