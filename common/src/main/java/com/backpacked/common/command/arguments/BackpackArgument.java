// Modified by HolyfcMoly, 2026-12-27. Based on Backpacked by MrCrayfish (LGPL 2.1).
package com.backpacked.common.command.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.backpacked.Config;
import com.backpacked.client.ClientRegistry;
import com.backpacked.common.backpack.Backpack;
import com.backpacked.common.backpack.BackpackManager;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class BackpackArgument implements SerializableArgument.ContextFree<Backpack>
{
    public static final BackpackArgument INSTANCE = new BackpackArgument();
    public static final Type<BackpackArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    public static ArgumentType<Backpack> backpacks()
    {
        return INSTANCE.toBrigadier();
    }

    @Override
    public Type<BackpackArgument> type()
    {
        return TYPE;
    }

    @Override
    public Backpack parse(StringReader reader) throws CommandSyntaxException
    {
        Identifier id = Identifier.read(reader);
        return BackpackManager.instance().getBackpacks().stream().filter(backpack -> backpack.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder)
    {
        List<String> disabled = Config.BACKPACK.cosmetics.disabledCosmetics.get();
        ClientRegistry.instance().getBackpacks().forEach(backpack -> {
            String id = backpack.getId().toString();
            if(!disabled.contains(id)) {
                builder.suggest(id);
            }
        });
        return builder.buildFuture();
    }
}
