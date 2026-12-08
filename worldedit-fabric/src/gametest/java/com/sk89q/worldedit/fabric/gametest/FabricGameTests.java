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

import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.fabric.FabricAdapter;
import com.sk89q.worldedit.gametest.TestPlatform;
import com.sk89q.worldedit.gametest.TestRegistration;
import com.sk89q.worldedit.world.World;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;

/**
 * Registers the game tests shared by all platforms, which are in {@code gametests}, on Fabric.
 */
public class FabricGameTests implements ModInitializer, TestPlatform {

    @Override
    public void onInitialize() {
        TestPlatform.set(this);
        ServerLifecycleEvents.SERVER_STARTING.register(TestRegistration::register);
    }

    @Override
    public World world(ServerLevel level) {
        return FabricAdapter.get().fromNativeWorld(level);
    }

    @Override
    public Player player(ServerPlayer player) {
        return FabricAdapter.get().fromNativePlayer(player);
    }

    @Override
    public Map<String, String> skipped() {
        return Map.of();
    }

    @Override
    public Map<String, String> knownFailures() {
        return Map.of();
    }
}
