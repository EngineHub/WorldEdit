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

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.blocks.BaseItemStack;
import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.event.platform.CommandEvent;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.util.HandSide;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.util.formatting.text.TextComponent;
import com.sk89q.worldedit.util.formatting.text.TranslatableComponent;
import com.sk89q.worldedit.world.item.ItemTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * Each platform's own player, around a mock Minecraft player. The command tests type as a player that exists only to
 * WorldEdit, so this is what covers the platform's one.
 */
public class PlayerGameTest {

    private static final BlockPos STANDING_AT = new BlockPos(1, 1, 1);

    @GameTest
    public void knowsWhereItIs(GameTestHelper helper) {
        withPlayer(helper, (mock, player) -> {
            Vec3 position = helper.absoluteVec(new Vec3(2.5, 1, 3.5));
            mock.snapTo(position.x, position.y, position.z, 90, 30);

            Location location = player.getLocation();
            helper.assertValueEqual(location.toVector(), Vector3.at(position.x, position.y, position.z), "position");
            helper.assertValueEqual(location.getYaw(), 90f, "yaw");
            helper.assertValueEqual(location.getPitch(), 30f, "pitch");
            helper.assertValueEqual(player.getWorld(), Adapt.world(helper.getLevel()), "world");
            helper.assertValueEqual(player.getUniqueId(), mock.getUUID(), "id");
            helper.assertValueEqual(player.getName(), mock.getName().getString(), "name");
        });
    }

    @GameTest
    public void movesWhereItIsTold(GameTestHelper helper) {
        withPlayer(helper, (mock, player) -> {
            Vec3 target = helper.absoluteVec(new Vec3(5.5, 1, 4.5));
            Vector3 position = Vector3.at(target.x, target.y, target.z);

            helper.assertTrue(player.trySetPosition(position, 10, 45), "trySetPosition should succeed");
            helper.assertValueEqual(mock.position(), target, "position after trySetPosition");
            helper.assertValueEqual(mock.getXRot(), 10f, "pitch after trySetPosition");
            helper.assertValueEqual(mock.getYRot(), 45f, "yaw after trySetPosition");

            Location back = new Location(player.getWorld(), position.add(-2, 0, 0), 0, 0);
            helper.assertTrue(player.setLocation(back), "setLocation should succeed");
            helper.assertValueEqual(mock.position(), target.add(-2, 0, 0), "position after setLocation");
        });
    }

    @GameTest
    public void seesAndReceivesItems(GameTestHelper helper) {
        withPlayer(helper, (mock, player) -> {
            mock.getInventory().clearContent();
            mock.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            mock.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIAMOND));
            helper.assertValueEqual(player.getItemInHand(HandSide.MAIN_HAND).getType(), ItemTypes.STICK, "main hand");
            helper.assertValueEqual(player.getItemInHand(HandSide.OFF_HAND).getType(), ItemTypes.DIAMOND, "off hand");

            player.giveItem(new BaseItemStack(ItemTypes.EMERALD, 3));
            helper.assertValueEqual(mock.getInventory().countItem(Items.EMERALD), 3, "emeralds given");
        });
    }

    // Only that nothing is thrown. On Paper the text library catches its own failures and falls back to plain text, so a
    // broken conversion only shows in the log there
    @GameTest
    @SuppressWarnings("deprecation")
    public void canBeSentMessages(GameTestHelper helper) {
        withPlayer(helper, (_, player) -> {
            player.print(TextComponent.of("a message"));
            player.print(TranslatableComponent.of("worldedit.error.max-changes", TextComponent.of(1)));
            player.printRaw("two\nlines");
            player.printDebug("debug");
            player.printError("error");
        });
    }

    @GameTest
    public void hasPermissionOnlyAsAnOperator(GameTestHelper helper) {
        withPlayer(helper, (mock, player) -> {
            helper.assertFalse(player.hasPermission("worldedit.region.set"), "should not have permission yet");
            op(helper, mock);
            helper.assertTrue(player.hasPermission("worldedit.region.set"), "an operator should have permission");
        });
    }

    @GameTest
    public void runsCommands(GameTestHelper helper) {
        withPlayer(helper, (mock, player) -> {
            op(helper, mock);
            BlockPos min = helper.absolutePos(STANDING_AT);
            String corner = min.getX() + "," + min.getY() + "," + min.getZ();
            for (String command : new String[] { "//pos1 " + corner, "//pos2 " + corner, "//set glass" }) {
                type(helper, player, command);
            }
            helper.assertBlockPresent(Blocks.GLASS, STANDING_AT);
            type(helper, player, "//undo");
            helper.assertBlockPresent(Blocks.AIR, STANDING_AT);
        });
    }

    private static void type(GameTestHelper helper, Player player, String command) {
        CommandEvent event = new CommandEvent(player, command);
        WorldEdit.getInstance().getEventBus().post(event);
        helper.assertTrue(event.isCancelled(), command + " was not recognised as a command");
    }

    private static void op(GameTestHelper helper, ServerPlayer mock) {
        // The level has to be given: on Minecraft's game test server an operator otherwise has no more than anyone
        helper.getLevel().getServer().getPlayerList().op(
            new NameAndId(mock.getGameProfile()), Optional.of(LevelBasedPermissionSet.GAMEMASTER), Optional.empty()
        );
    }

    // A mock player has to be taken off the server again, and may not stay an operator
    @SuppressWarnings("removal")
    private static void withPlayer(GameTestHelper helper, BiConsumer<ServerPlayer, Player> test) {
        ServerPlayer mock = helper.makeMockServerPlayerInLevel();
        try {
            Player player = TestPlatform.get().player(mock);
            try {
                Vec3 start = helper.absoluteVec(Vec3.atBottomCenterOf(STANDING_AT));
                mock.snapTo(start.x, start.y, start.z, 0, 0);
                test.accept(mock, player);
            } finally {
                WorldEdit.getInstance().getSessionManager().remove(player);
            }
        } finally {
            helper.getLevel().getServer().getPlayerList().deop(new NameAndId(mock.getGameProfile()));
            helper.getLevel().getServer().getPlayerList().remove(mock);
        }
        helper.succeed();
    }
}
