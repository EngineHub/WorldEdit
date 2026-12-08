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


package com.sk89q.worldedit.extension.platform;

import com.google.common.util.concurrent.ListeningExecutorService;
import com.sk89q.worldedit.BaseWorldEditTest;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.event.platform.PlatformReadyEvent;
import com.sk89q.worldedit.event.platform.PlatformUnreadyEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that the task executor follows the platform: it exists while a platform is ready, is shut down (stopping
 * running tasks) when the last one is not, and is created fresh the next time one is. In single-player the same
 * JVM goes through this every time the player enters or leaves a world; shutting the executor down too early or
 * not at all both broke that (issue #2586, commits {@code 84ad34c36} and its revert {@code 350dfa107}).
 *
 * <p>This changes the shared platform manager, so the tests run one at a time and leave it as they found it.</p>
 */
@Execution(ExecutionMode.SAME_THREAD)
class PlatformExecutorLifecycleTest extends BaseWorldEditTest {

    private static final long SECONDS = 10;

    private final PlatformManager platforms = WorldEdit.getInstance().getPlatformManager();

    private void markNotReady() {
        WorldEdit.getInstance().getEventBus().post(new PlatformUnreadyEvent(MOCKED_PLATFORM));
    }

    private void markReady() {
        WorldEdit.getInstance().getEventBus().post(new PlatformReadyEvent(MOCKED_PLATFORM));
    }

    @BeforeEach
    @AfterEach
    void platformIsNotReady() {
        markNotReady();
    }

    @Test
    void thereIsNoExecutorUntilAPlatformIsReady() {
        assertThrows(IllegalStateException.class, platforms::getExecutorService);
    }

    @Test
    void theExecutorRunsTasksOnceAPlatformIsReady() throws Exception {
        markReady();
        assertEquals(42, platforms.getExecutorService().submit(() -> 42).get(SECONDS, TimeUnit.SECONDS));
    }

    @Test
    void theExecutorIsShutDownAndRunningTasksAreInterruptedWhenThePlatformIsNotReady() throws Exception {
        markReady();
        ListeningExecutorService executor = platforms.getExecutorService();

        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        Future<?> running = executor.submit(() -> {
            started.countDown();
            try {
                // Waits until interrupted, or fails the test below by taking too long
                new CountDownLatch(1).await(60, TimeUnit.SECONDS);
            } catch (InterruptedException _) {
                interrupted.countDown();
                Thread.currentThread().interrupt();
            }
        });
        assertTrue(started.await(SECONDS, TimeUnit.SECONDS), "the task never started");

        markNotReady();

        assertTrue(interrupted.await(SECONDS, TimeUnit.SECONDS), "the running task was not interrupted");
        running.get(SECONDS, TimeUnit.SECONDS);
        assertTrue(executor.isShutdown(), "the old executor was not shut down");
        assertThrows(IllegalStateException.class, platforms::getExecutorService);
    }

    @Test
    void freshExecutorIsCreatedWhenAPlatformIsReadyAgain() throws Exception {
        markReady();
        ListeningExecutorService first = platforms.getExecutorService();
        markNotReady();

        markReady();
        ListeningExecutorService second = platforms.getExecutorService();

        assertNotSame(first, second);
        assertEquals("again", second.submit(() -> "again").get(SECONDS, TimeUnit.SECONDS));
    }
}
