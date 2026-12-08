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


package com.sk89q.worldedit;

import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.util.io.file.FileSelectionAbortedException;
import com.sk89q.worldedit.util.io.file.FilenameException;
import com.sk89q.worldedit.util.io.file.FilenameResolutionException;
import com.sk89q.worldedit.util.io.file.InvalidFilenameException;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Checks {@link WorldEdit#getSafeSaveFile} and {@link WorldEdit#getSafeOpenFile}, which turn a name typed by a
 * player into a file and must never leave the directory they were given.
 *
 * <p>The tests change {@code allowSymlinks} on the shared configuration, so they run one at a time.</p>
 */
@Execution(ExecutionMode.SAME_THREAD)
class SafeFileTest extends BaseWorldEditTest {

    @TempDir
    Path tempDir;
    @TempDir
    Path outsideDir;

    private final Actor actor = mock(Actor.class);

    // The real path, since a root under a symlink (e.g. /tmp on macOS) would count as an escape
    private File root() throws IOException {
        return tempDir.toRealPath().toFile();
    }

    private File save(String name) throws IOException, FilenameException {
        return WorldEdit.getInstance().getSafeSaveFile(actor, root(), name, "schem", "schem");
    }

    private File open(String name) throws IOException, FilenameException {
        return WorldEdit.getInstance().getSafeOpenFile(actor, root(), name, "schem", "schem");
    }

    @Test
    void savingAppendsTheDefaultExtension() throws Exception {
        assertEquals(new File(root(), "build.schem"), save("build"));
        assertEquals(new File(root(), "build.txt.schem"), save("build.txt"));
    }

    @Test
    void savingKeepsAMatchingExtension() throws Exception {
        assertEquals(new File(root(), "build.schem"), save("build.schem"));
    }

    @Test
    void savingInASubdirectoryIsAllowed() throws Exception {
        assertEquals(new File(root(), "sub/dir/build.schem"), save("sub/dir/build"));
    }

    @Test
    void openingFindsAnExistingFile() throws Exception {
        Files.createFile(root().toPath().resolve("a.schem"));
        assertEquals(new File(root(), "a.schem"), open("a"));
        assertEquals(new File(root(), "a.schem"), open("a.schem"));
    }

    @Test
    void parentDirectoriesAreRejected() throws Exception {
        for (String name : List.of("../x.schem", "sub/../../x.schem", "../../x")) {
            assertThrows(FilenameResolutionException.class, () -> save(name), name);
            assertThrows(FilenameResolutionException.class, () -> open(name), name);
        }
    }

    @Test
    void invalidCharactersAreRejected() {
        for (String name : List.of("a:b", "a|b", "a<b>", "a\"b", "")) {
            assertThrows(InvalidFilenameException.class, () -> save(name), name);
        }
    }

    @Test
    void theFileDialogChoiceMustBeInsideTheRoot() throws Exception {
        File inside = new File(root(), "chosen.schem");
        when(actor.openFileSaveDialog(any())).thenReturn(inside);
        assertEquals(inside, save("#"));

        when(actor.openFileSaveDialog(any())).thenReturn(new File(outsideDir.toRealPath().toFile(), "chosen.schem"));
        assertThrows(FilenameResolutionException.class, () -> save("#"));

        when(actor.openFileSaveDialog(any())).thenReturn(null);
        assertThrows(FileSelectionAbortedException.class, () -> save("#"));
    }

    @Test
    void symlinksOutOfTheRootAreRejectedUnlessAllowed() throws Exception {
        Path link = root().toPath().resolve("link");
        try {
            Files.createSymbolicLink(link, outsideDir.toRealPath());
        } catch (UnsupportedOperationException | IOException e) {
            Assumptions.abort("can't create symlinks here: " + e);
        }

        LocalConfiguration config = WorldEdit.getInstance().getConfiguration();
        boolean before = config.allowSymlinks;
        try {
            config.allowSymlinks = false;
            assertThrows(FilenameResolutionException.class, () -> save("link/x"));

            config.allowSymlinks = true;
            assertEquals(new File(link.toFile(), "x.schem"), save("link/x"));
        } finally {
            config.allowSymlinks = before;
        }
    }
}
