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

package com.sk89q.worldedit.extent.clipboard.io;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.Schematic;

import java.io.Closeable;
import java.io.IOException;

/**
 * Writes {@code Schematic}s.
 *
 * @see Schematic
 */
public interface ClipboardWriter extends Closeable {

    /**
     * Writes a schematic.
     *
     * @param schematic the schematic
     * @throws IOException thrown on I/O error
     */
    void write(Schematic schematic) throws IOException;

    /**
     * Writes a clipboard using default WorldEdit metadata.
     *
     * @param clipboard the clipboard
     * @throws IOException thrown on I/O error
     */
    default void write(Clipboard clipboard) throws IOException {
        write(Schematic.fromClipboard(clipboard));
    }

}
