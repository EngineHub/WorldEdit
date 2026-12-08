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


package com.sk89q.worldedit.util.translation;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that every translation key written out in the core source exists in {@code lang/strings.json}.
 * A missing key is shown to players as the raw key.
 *
 * <p>Command tests only see the keys a run happens to print; this looks at all of them. Keys that are built from
 * pieces at run time are not seen. Literals without a dot, or ending in one, are prefixes or argument names and
 * are skipped.</p>
 */
class TranslationKeysTest {

    // Bug: these are used in the source but have no entry in strings.json, so players see the key itself. Remove a
    // key from here when it gets an entry (or the code is fixed); this test fails if the list is out of date.
    private static final Set<String> KNOWN_MISSING = Set.of(
        // WorldEdit.java, when a script engine is missing
        "worldedit.script.missing-script-engine",
        "worldedit.script.please-see",
        // DefaultItemParser; strings.json only has worldedit.error.parser.invalid-nbt
        "worldedit.error.invalid-nbt",
        // PlatformCommandManager
        "worldedit.argument.action"
    );

    private static final Pattern KEY = Pattern.compile("TranslatableComponent\\.of\\(\\s*\"([^\"]+)\"");

    private static Set<String> definedKeys() {
        try (InputStream in = TranslationKeysTest.class.getResourceAsStream("/lang/strings.json")) {
            assertNotNull(in, "lang/strings.json is not on the classpath");
            Map<String, String> strings = new Gson().fromJson(
                new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>() { }.getType());
            return strings.keySet();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Set<String> usedKeys(Path sourceRoot) throws IOException {
        Set<String> used = new TreeSet<>();
        try (Stream<Path> files = Files.walk(sourceRoot)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                Matcher matcher = KEY.matcher(Files.readString(file, StandardCharsets.UTF_8));
                while (matcher.find()) {
                    String key = matcher.group(1);
                    if (key.contains(".") && !key.endsWith(".")) {
                        used.add(key);
                    }
                }
            }
        }
        return used;
    }

    @Test
    void everyKeyInTheSourceHasAnEntry() throws IOException {
        // Gradle runs tests from the module directory
        Path sourceRoot = Path.of("src/main/java");
        assertTrue(Files.isDirectory(sourceRoot), "run this test from the worldedit-core directory");

        Set<String> used = usedKeys(sourceRoot);
        assertTrue(used.size() > 100, "found only " + used.size() + " keys; the scan is broken");

        Set<String> missing = new TreeSet<>(used);
        missing.removeAll(definedKeys());
        assertEquals(new TreeSet<>(KNOWN_MISSING), missing,
            "keys used in the source but missing from lang/strings.json (add them), or listed in KNOWN_MISSING"
                + " but defined now (remove them from the list)");
    }
}
