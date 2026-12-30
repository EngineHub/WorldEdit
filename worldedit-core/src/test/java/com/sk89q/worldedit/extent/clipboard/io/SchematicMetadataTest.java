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

import com.sk89q.worldedit.BaseWorldEditTest;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Schematic;
import com.sk89q.worldedit.extent.clipboard.io.sponge.SpongeSchematicV1Reader;
import com.sk89q.worldedit.internal.Constants;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockType;
import org.enginehub.linbus.tree.LinCompoundTag;
import org.enginehub.linbus.tree.LinListTag;
import org.enginehub.linbus.tree.LinRootEntry;
import org.enginehub.linbus.tree.LinStringTag;
import org.enginehub.linbus.tree.LinTagType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class SchematicMetadataTest extends BaseWorldEditTest {

    private static final int TEST_DATA_VERSION = Constants.DATA_VERSION_MC_1_21;
    private static BlockState stoneState;

    @BeforeAll
    static void setUpPlatformMetadata() {
        when(MOCKED_PLATFORM.id()).thenReturn("worldedit-test");
        when(MOCKED_PLATFORM.getPlatformName()).thenReturn("TestPlatform");
        when(MOCKED_PLATFORM.getPlatformVersion()).thenReturn("1.0.0");
        when(MOCKED_PLATFORM.getDataVersion()).thenReturn(TEST_DATA_VERSION);
        if (BlockType.REGISTRY.get("minecraft:air") == null) {
            BlockType.REGISTRY.register("minecraft:air", new BlockType("minecraft:air"));
        }
        if (BlockType.REGISTRY.get("minecraft:stone") == null) {
            BlockType.REGISTRY.register("minecraft:stone", new BlockType("minecraft:stone"));
        }
        stoneState = BlockType.REGISTRY.get("minecraft:stone").getDefaultState();
    }

    private static BlockArrayClipboard createSampleClipboard() {
        CuboidRegion region = new CuboidRegion(BlockVector3.at(10, 20, 30), BlockVector3.at(11, 21, 31));
        BlockArrayClipboard clipboard = new BlockArrayClipboard(region);
        clipboard.setOrigin(BlockVector3.at(10, 20, 30));
        clipboard.setBlock(BlockVector3.at(10, 20, 30), stoneState);
        return clipboard;
    }

    @Test
    void testSpongeV3MetadataRoundTrip() throws IOException {
        BlockArrayClipboard clipboard = createSampleClipboard();
        clipboard.setOrigin(BlockVector3.at(12, 22, 32));

        long customDate = 1700000000000L;
        LinCompoundTag metadata = Schematic.createDefaultMetadata(clipboard).toBuilder()
            .putString("Name", "My Castle")
            .putString("Author", "Steve")
            .putLong("Date", customDate)
            .put("CustomPlugin", LinCompoundTag.builder()
                .putInt("SpawnerCount", 3)
                .put("Tags", LinListTag.builder(LinTagType.stringTag())
                    .add(LinStringTag.of("medieval"))
                    .add(LinStringTag.of("castle"))
                    .build())
                .build())
            .build();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getWriter(out)) {
            writer.write(new Schematic(clipboard, metadata));
        }

        try (ClipboardReader reader = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getReader(
            new ByteArrayInputStream(out.toByteArray())
        )) {
            assertEquals(OptionalInt.of(TEST_DATA_VERSION), reader.getDataVersion());

            Schematic loaded = reader.read();
            LinCompoundTag loadedMeta = loaded.metadata();

            assertEquals("My Castle", loadedMeta.getTag("Name", LinTagType.stringTag()).value());
            assertEquals("Steve", loadedMeta.getTag("Author", LinTagType.stringTag()).value());
            assertEquals(customDate, loadedMeta.getTag("Date", LinTagType.longTag()).valueAsLong());

            LinCompoundTag pluginTag = loadedMeta.getTag("CustomPlugin", LinTagType.compoundTag());
            assertEquals(3, pluginTag.getTag("SpawnerCount", LinTagType.intTag()).valueAsInt());
            assertEquals(2, pluginTag.getListTag("Tags", LinTagType.stringTag()).value().size());

            LinCompoundTag weMeta = loadedMeta.getTag("WorldEdit", LinTagType.compoundTag());
            assertArrayEquals(new int[] { 12, 22, 32 }, weMeta.getTag("Origin", LinTagType.intArrayTag()).value());

            assertEquals(BlockVector3.at(12, 22, 32), loaded.clipboard().getOrigin());
            assertEquals(stoneState, loaded.clipboard().getBlock(BlockVector3.at(10, 20, 30)));
        }
    }

    @Test
    void testSpongeV3CustomMetadataWithoutOverwriting() throws IOException {
        BlockArrayClipboard clipboard = createSampleClipboard();

        LinCompoundTag customMetadata = LinCompoundTag.builder()
            .putString("Name", "Custom Only")
            .put("WorldEdit", LinCompoundTag.builder()
                .putString("Version", "custom-version")
                .build())
            .build();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getWriter(out)) {
            writer.write(new Schematic(clipboard, customMetadata));
        }

        try (ClipboardReader reader = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getReader(
            new ByteArrayInputStream(out.toByteArray())
        )) {
            Schematic loaded = reader.read();
            assertEquals(customMetadata, loaded.metadata());
        }
    }

    @Test
    void testSpongeV3EmptyMetadata() throws IOException {
        BlockArrayClipboard clipboard = createSampleClipboard();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getWriter(out)) {
            writer.write(new Schematic(clipboard));
        }

        try (ClipboardReader reader = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getReader(
            new ByteArrayInputStream(out.toByteArray())
        )) {
            Schematic loaded = reader.read();
            assertTrue(loaded.metadata().value().isEmpty());
        }
    }

    @Test
    void testSpongeV3WriteClipboardPopulatesDefaultMetadata() throws IOException {
        BlockArrayClipboard clipboard = createSampleClipboard();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getWriter(out)) {
            writer.write(clipboard);
        }

        try (ClipboardReader reader = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getReader(
            new ByteArrayInputStream(out.toByteArray())
        )) {
            Schematic loaded = reader.read();
            LinCompoundTag metadata = loaded.metadata();
            assertNotNull(metadata.findTag("Date", LinTagType.longTag()));
            LinCompoundTag weMeta = metadata.findTag("WorldEdit", LinTagType.compoundTag());
            assertNotNull(weMeta);
            assertEquals("worldedit-test", weMeta.getTag("EditingPlatform", LinTagType.stringTag()).value());
        }
    }

    @Test
    void testSpongeV2MetadataRoundTrip() throws IOException {
        BlockArrayClipboard clipboard = createSampleClipboard();
        clipboard.setOrigin(BlockVector3.at(15, 25, 35));

        LinCompoundTag customMetadata = Schematic.createDefaultMetadata(clipboard).toBuilder()
            .putString("Name", "V2 Build")
            .putInt("CustomNumber", 42)
            .build();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_V2_SCHEMATIC.getWriter(out)) {
            writer.write(new Schematic(clipboard, customMetadata));
        }

        try (ClipboardReader reader = BuiltInClipboardFormat.SPONGE_V2_SCHEMATIC.getReader(
            new ByteArrayInputStream(out.toByteArray())
        )) {
            assertEquals(OptionalInt.of(TEST_DATA_VERSION), reader.getDataVersion());

            Schematic loaded = reader.read();
            LinCompoundTag metadata = loaded.metadata();

            assertEquals("V2 Build", metadata.getTag("Name", LinTagType.stringTag()).value());
            assertEquals(42, metadata.getTag("CustomNumber", LinTagType.intTag()).valueAsInt());

            // Offset = min (10,20,30) - origin (15,25,35) = (-5,-5,-5), written as V2 format property
            assertEquals(-5, metadata.getTag("WEOffsetX", LinTagType.intTag()).valueAsInt());
            assertEquals(-5, metadata.getTag("WEOffsetY", LinTagType.intTag()).valueAsInt());
            assertEquals(-5, metadata.getTag("WEOffsetZ", LinTagType.intTag()).valueAsInt());

            assertEquals(BlockVector3.at(15, 25, 35), loaded.clipboard().getOrigin());
            assertEquals(stoneState, loaded.clipboard().getBlock(BlockVector3.at(10, 20, 30)));
        }
    }

    @Test
    void testSpongeV1ReaderMetadata() throws IOException {
        LinCompoundTag v1WithMetadata = LinCompoundTag.builder()
            .putInt("Version", 1)
            .putShort("Width", (short) 1)
            .putShort("Height", (short) 1)
            .putShort("Length", (short) 1)
            .put("Palette", LinCompoundTag.builder().putInt("minecraft:stone", 0).build())
            .putByteArray("BlockData", new byte[] { 0 })
            .put("Metadata", LinCompoundTag.builder()
                .putString("Author", "Alex")
                .putString("CustomKey", "CustomValue")
                .build())
            .build();

        try (SpongeSchematicV1Reader reader = new SpongeSchematicV1Reader(
            new LinRootEntry("Schematic", v1WithMetadata).linStream()
        )) {
            assertEquals(OptionalInt.of(Constants.DATA_VERSION_MC_1_13_2), reader.getDataVersion());
            Schematic loaded = reader.read();
            assertEquals("Alex", loaded.metadata().getTag("Author", LinTagType.stringTag()).value());
            assertEquals("CustomValue", loaded.metadata().getTag("CustomKey", LinTagType.stringTag()).value());
            assertEquals(stoneState, loaded.clipboard().getBlock(BlockVector3.ZERO));
        }

        LinCompoundTag v1WithoutMetadata = LinCompoundTag.builder()
            .putInt("Version", 1)
            .putShort("Width", (short) 1)
            .putShort("Height", (short) 1)
            .putShort("Length", (short) 1)
            .put("Palette", LinCompoundTag.builder().putInt("minecraft:stone", 0).build())
            .putByteArray("BlockData", new byte[] { 0 })
            .build();

        try (SpongeSchematicV1Reader reader = new SpongeSchematicV1Reader(
            new LinRootEntry("Schematic", v1WithoutMetadata).linStream()
        )) {
            Schematic loaded = reader.read();
            assertTrue(loaded.metadata().value().isEmpty());
            assertEquals(stoneState, loaded.clipboard().getBlock(BlockVector3.ZERO));
        }
    }

    @Test
    void testClipboardWriterDefaultWriteClipboardMethod() throws IOException {
        BlockArrayClipboard clipboard = createSampleClipboard();
        AtomicReference<Schematic> captured = new AtomicReference<>();

        ClipboardWriter customWriter = new ClipboardWriter() {
            @Override
            public void write(Schematic schematic) {
                captured.set(schematic);
            }

            @Override
            public void close() {
            }
        };

        customWriter.write(clipboard);
        assertNotNull(captured.get());
        assertEquals(clipboard, captured.get().clipboard());
        assertNotNull(captured.get().metadata().findTag("WorldEdit", LinTagType.compoundTag()));
    }
}
