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

package com.sk89q.worldedit.extent.clipboard;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.extension.platform.Platform;
import com.sk89q.worldedit.math.BlockVector3;
import org.enginehub.linbus.tree.LinCompoundTag;

import java.util.Map;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * Holds a {@link Clipboard} along with its schematic metadata.
 *
 * @param clipboard the clipboard containing blocks, biomes, and entities
 * @param metadata the schematic metadata NBT compound tag
 */
public record Schematic(Clipboard clipboard, LinCompoundTag metadata) {

    public Schematic {
        checkNotNull(clipboard, "clipboard");
        checkNotNull(metadata, "metadata");
    }

    /**
     * Create a new {@code Schematic} with empty metadata.
     *
     * @param clipboard the clipboard
     */
    public Schematic(Clipboard clipboard) {
        this(clipboard, LinCompoundTag.of(Map.of()));
    }

    /**
     * Return a copy of this schematic with the given metadata.
     *
     * @param metadata the new metadata compound tag
     * @return a new schematic with the given metadata
     */
    public Schematic withMetadata(LinCompoundTag metadata) {
        return new Schematic(clipboard, metadata);
    }

    /**
     * Create a new {@code Schematic} populated with default WorldEdit metadata
     * (such as {@code Date} and the {@code WorldEdit} version/platform/origin section).
     *
     * @param clipboard the clipboard
     * @return a schematic with default WorldEdit metadata
     */
    public static Schematic fromClipboard(Clipboard clipboard) {
        checkNotNull(clipboard, "clipboard");
        return new Schematic(clipboard, createDefaultMetadata(clipboard));
    }

    /**
     * Create the standard WorldEdit metadata compound tag for the given clipboard.
     *
     * @param clipboard the clipboard
     * @return the default metadata compound tag
     */
    public static LinCompoundTag createDefaultMetadata(Clipboard clipboard) {
        checkNotNull(clipboard, "clipboard");
        BlockVector3 origin = clipboard.getOrigin();
        BlockVector3 min = clipboard.getRegion().getMinimumPoint();
        BlockVector3 offset = min.subtract(origin);

        LinCompoundTag.Builder metadata = LinCompoundTag.builder();
        metadata.putLong("Date", System.currentTimeMillis());

        LinCompoundTag.Builder worldEditSection = LinCompoundTag.builder();
        worldEditSection.putString("Version", WorldEdit.getVersion());
        worldEditSection.putString(
            "EditingPlatform",
            WorldEdit.getInstance().getPlatformManager().queryCapability(Capability.WORLD_EDITING).id()
        );
        worldEditSection.putIntArray("Origin", new int[] {
            origin.x(), origin.y(), origin.z(),
        });
        worldEditSection.putIntArray("Offset", new int[] {
            offset.x(), offset.y(), offset.z(),
        });

        LinCompoundTag.Builder platformsSection = LinCompoundTag.builder();
        for (Platform platform : WorldEdit.getInstance().getPlatformManager().getPlatforms()) {
            platformsSection.put(
                platform.id(),
                LinCompoundTag.builder()
                    .putString("Name", platform.getPlatformName())
                    .putString("Version", platform.getPlatformVersion())
                    .build()
            );
        }
        worldEditSection.put("Platforms", platformsSection.build());

        metadata.put("WorldEdit", worldEditSection.build());
        return metadata.build();
    }
}
