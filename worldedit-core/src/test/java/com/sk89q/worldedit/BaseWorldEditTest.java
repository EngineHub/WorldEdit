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

import com.sk89q.worldedit.event.platform.PlatformsRegisteredEvent;
import com.sk89q.worldedit.extension.platform.Capability;
import com.sk89q.worldedit.extension.platform.Platform;
import com.sk89q.worldedit.extension.platform.Preference;
import com.sk89q.worldedit.util.test.ResourceLockKeys;
import com.sk89q.worldedit.util.test.TestRegistries;
import com.sk89q.worldedit.util.translation.TranslationManager;
import com.sk89q.worldedit.world.biome.BiomeType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ResourceLock(ResourceLockKeys.WORLDEDIT_PLATFORM)
public abstract class BaseWorldEditTest {
    protected static final Platform MOCKED_PLATFORM = mock(Platform.class);

    @BeforeAll
    static void setUpPlatform() {
        when(MOCKED_PLATFORM.getRegistries()).thenReturn(new TestRegistries());
        when(MOCKED_PLATFORM.getCapabilities()).thenReturn(
                Stream.of(Capability.values())
                        .collect(Collectors.toMap(Function.identity(), _ -> Preference.NORMAL))
        );
        when(MOCKED_PLATFORM.getConfiguration()).thenReturn(new LocalConfiguration() {
            @Override
            public void load() {
            }
        });
        // WorldEditException formats its message through the platform's translations; pass components through
        TranslationManager translations = mock(TranslationManager.class);
        when(translations.convertText(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(MOCKED_PLATFORM.getTranslationManager()).thenReturn(translations);
        WorldEdit.getInstance().getPlatformManager().register(MOCKED_PLATFORM);
        WorldEdit.getInstance().getEventBus().post(new PlatformsRegisteredEvent());
        assertTrue(WorldEdit.getInstance().getPlatformManager().isInitialized(), "Platform is not initialized");
        // BiomeTypes constants are looked up once, so these must exist before anything loads that class
        for (String id : List.of("minecraft:plains", "minecraft:ocean", "minecraft:the_void")) {
            if (BiomeType.REGISTRY.get(id) == null) {
                BiomeType.REGISTRY.register(id, new BiomeType(id));
            }
        }
    }

    @AfterAll
    static void tearDown() {
        WorldEdit.getInstance().getPlatformManager().unregister(MOCKED_PLATFORM);
    }
}
