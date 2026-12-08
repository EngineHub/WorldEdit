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

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.blocks.BaseItemStack;
import com.sk89q.worldedit.entity.BaseEntity;
import com.sk89q.worldedit.event.platform.CommandEvent;
import com.sk89q.worldedit.extension.platform.AbstractPlayerActor;
import com.sk89q.worldedit.extent.inventory.BlockBag;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.session.SessionKey;
import com.sk89q.worldedit.util.HandSide;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.util.formatting.text.TextComponent;
import com.sk89q.worldedit.util.formatting.text.TranslatableComponent;
import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.block.BlockStateHolder;
import com.sk89q.worldedit.world.gamemode.GameMode;
import com.sk89q.worldedit.world.gamemode.GameModes;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * A player that exists only to WorldEdit, so that the same commands can be typed on every platform. It may use
 * every command, and records the errors it is shown.
 */
final class FakePlayer extends AbstractPlayerActor {

    private final UUID id = UUID.randomUUID();
    private final String name = "wegt" + id.toString().substring(0, 8);
    private final List<String> errors = new ArrayList<>();
    private final World world;
    private Location location;

    FakePlayer(World world) {
        this.world = world;
        this.location = new Location(world, Vector3.ZERO);
    }

    void moveTo(double x, double y, double z) {
        location = new Location(world, Vector3.at(x, y, z));
    }

    /**
     * Types a command and returns the errors it printed.
     */
    List<String> send(String command) {
        errors.clear();
        CommandEvent event = new CommandEvent(this, command);
        WorldEdit.getInstance().getEventBus().post(event);
        if (!event.isCancelled()) {
            errors.add("not recognised as a command");
        }
        return List.copyOf(errors);
    }

    /**
     * Types a command that is expected to work.
     */
    void run(String command) {
        List<String> shown = send(command);
        CheckFailure.require(shown.isEmpty(), command + " failed: " + shown);
    }

    void forget() {
        WorldEdit.getInstance().getSessionManager().remove(this);
    }

    @Override
    public void print(Component component) {
        if (component.color() == TextColor.RED) {
            errors.add(component instanceof TranslatableComponent translatable ? translatable.key() : component.toString());
        }
    }

    @Override
    @Deprecated
    @SuppressWarnings("InlineMeSuggester")
    public void printError(String message) {
        print(TextComponent.of(message, TextColor.RED));
    }

    @Override
    @Deprecated
    public void printRaw(String message) {
    }

    @Override
    @Deprecated
    public void printDebug(String message) {
    }

    @Override
    @Deprecated
    public void print(String message) {
    }

    @Override
    public UUID getUniqueId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public World getWorld() {
        return world;
    }

    @Override
    public Location getLocation() {
        return location;
    }

    @Override
    public boolean setLocation(Location location) {
        this.location = location;
        return true;
    }

    @Override
    public boolean trySetPosition(Vector3 pos, float pitch, float yaw) {
        location = new Location(world, pos, yaw, pitch);
        return true;
    }

    @Override
    public boolean hasPermission(String permission) {
        return true;
    }

    @Override
    public String[] getGroups() {
        return new String[0];
    }

    @Override
    public SessionKey getSessionKey() {
        return new Key(id, name);
    }

    private record Key(UUID id, String name) implements SessionKey {
        @Override
        public UUID getUniqueId() {
            return id;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isActive() {
            return true;
        }

        @Override
        public boolean isPersistent() {
            return false;
        }
    }

    @Override
    public Locale getLocale() {
        return Locale.ROOT;
    }

    @Override
    public GameMode getGameMode() {
        return GameModes.CREATIVE;
    }

    @Override
    public void setGameMode(GameMode gameMode) {
    }

    @Override
    public BaseItemStack getItemInHand(HandSide handSide) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void giveItem(BaseItemStack itemStack) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Nullable
    public BlockBag getInventoryBlockBag() {
        return null;
    }

    @Override
    @Nullable
    public BaseEntity getState() {
        return null;
    }

    @Override
    @Nullable
    public <T> T getFacet(Class<? extends T> cls) {
        return null;
    }

    @Override
    public <B extends BlockStateHolder<B>> void sendFakeBlock(BlockVector3 pos, @Nullable B block) {
    }

    @Override
    public void floatAt(int x, int y, int z, boolean alwaysGlass) {
    }
}
