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

package com.sk89q.worldedit.coremc.internal;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.event.platform.CommandEvent;
import com.sk89q.worldedit.event.platform.CommandSuggestionEvent;
import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.internal.command.FullStringSuggestion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerPlayer;
import org.enginehub.piston.inject.InjectedValueStore;
import org.enginehub.piston.inject.Key;
import org.enginehub.piston.inject.MapBackedValueStore;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import javax.annotation.Nullable;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * Shared command wrapper logic for registering WorldEdit commands with Brigadier.
 */
public final class CoreMcCommandWrapper {

    private final CoreMcPlatform platform;

    public CoreMcCommandWrapper(CoreMcPlatform platform) {
        this.platform = platform;
    }

    /**
     * Register a command with the given dispatcher.
     *
     * @param dispatcher the Brigadier dispatcher
     * @param command    the WorldEdit command to register
     */
    public void register(CommandDispatcher<CommandSourceStack> dispatcher,
                         org.enginehub.piston.Command command) {
        Command<CommandSourceStack> commandRunner = ctx -> {
            if (ctx.getSource().getLevel().isClientSide()) {
                return 0;
            }
            WorldEdit.getInstance().getEventBus().post(new CommandEvent(
                platform.getAdapter().adaptCommandSource(ctx.getSource()),
                "/" + ctx.getInput().substring(ctx.getRange().getStart(), ctx.getRange().getEnd())
            ));
            return 0;
        };

        ImmutableList.Builder<String> aliases = ImmutableList.builder();
        aliases.add(command.getName()).addAll(command.getAliases());

        for (String alias : aliases.build()) {
            LiteralArgumentBuilder<CommandSourceStack> base = literal(alias).executes(commandRunner)
                .then(argument("args", StringArgument.greedyString())
                    .suggests(SuggestionProviders.serverOnly((_, context, builder) ->
                        suggest(context, builder)
                    ))
                    .executes(commandRunner));
            if (command.getCondition() != org.enginehub.piston.Command.Condition.TRUE) {
                Predicate<CommandSourceStack> requirement = requirementsFor(command);
                if (requirement != null) {
                    base.requires(requirement);
                }
            }
            dispatcher.register(base);
        }
    }

    @Nullable
    private Predicate<CommandSourceStack> requirementsFor(org.enginehub.piston.Command mapping) {
        return platform.createCommandRequirement(actor -> {
            InjectedValueStore values = MapBackedValueStore.create();
            values.injectValue(Key.of(Actor.class), _ -> Optional.of(actor));
            return mapping.getCondition().satisfied(values);
        });
    }

    private CompletableFuture<Suggestions> suggest(CommandContext<? extends SuggestionContext> context,
                                                   SuggestionsBuilder builder) {
        if (!(context.getSource().entity() instanceof ServerPlayer player)) {
            return Suggestions.empty();
        }
        CommandSuggestionEvent event = new CommandSuggestionEvent(
            platform.getAdapter().fromNativePlayer(player),
            builder.getInput()
        );
        WorldEdit.getInstance().getEventBus().post(event);
        List<FullStringSuggestion> suggestions = event.getSuggestions();

        ImmutableList.Builder<Suggestion> result = ImmutableList.builderWithExpectedSize(suggestions.size());

        for (FullStringSuggestion suggestion : suggestions) {
            result.add(new Suggestion(
                StringRange.between(suggestion.replaceStart(), suggestion.replaceEnd()),
                suggestion.escapedText()
            ));
        }

        return CompletableFuture.completedFuture(
            Suggestions.create(builder.getInput(), result.build())
        );
    }

}
