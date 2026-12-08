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

package com.sk89q.worldedit.worldgentest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Records results for the build to read, on platforms where the game's exit code cannot be relied on to say that
 * every check ran. The directory holds {@code expected.txt} naming every check, and one file per check which
 * starts with PASS, FAIL, KNOWN-FAIL or SKIP.
 */
public final class ResultFiles {

    private ResultFiles() {
    }

    /**
     * Record which checks there are to run.
     *
     * @param directory the results directory
     */
    public static void writeExpected(Path directory) {
        write(directory, "expected", String.join("\n", WorldGenChecks.all().stream().map(WorldGenChecks.Check::name).toList()));
    }

    /**
     * Record the result of a check that ran.
     *
     * @param directory the results directory
     * @param check the check
     * @param problems what it found wrong
     */
    public static void write(Path directory, WorldGenChecks.Check check, List<String> problems) {
        String status = problems.isEmpty() ? "PASS" : check.required() ? "FAIL" : "KNOWN-FAIL";
        write(directory, check.name(), status + "\n" + String.join("\n", problems));
    }

    /**
     * Record that a check was not run.
     *
     * @param directory the results directory
     * @param check the check
     * @param reason why not
     */
    public static void writeSkipped(Path directory, WorldGenChecks.Check check, String reason) {
        write(directory, check.name(), "SKIP\n" + reason);
    }

    private static void write(Path directory, String name, String content) {
        try {
            Files.createDirectories(directory);
            Files.writeString(directory.resolve(name + ".txt"), content + "\n", StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
