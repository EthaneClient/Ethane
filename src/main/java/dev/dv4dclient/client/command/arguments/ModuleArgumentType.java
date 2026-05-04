package dev.dv4dclient.client.command.arguments;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.exceptions.UnknownModuleException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import lombok.NoArgsConstructor;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

@NoArgsConstructor
public final class ModuleArgumentType implements ArgumentType<Module> {
    private static final ModuleArgumentType INSTANCE = new ModuleArgumentType();
    private static final DynamicCommandExceptionType NO_SUCH_MODULE = new DynamicCommandExceptionType(name -> Text.literal("Module with name " + name + " doesn't exist."));
    private static final Collection<String> EXAMPLES = Client.getInstance().getModuleRepository().getModules()
            .stream()
            .limit(3)
            .map(Module::getId)
            .toList();

    @Override
    public Module parse(StringReader stringReader) throws CommandSyntaxException {
        final String argument = stringReader.readString();

        try {
            return Client.getInstance().getModuleRepository().getModule(argument);
        } catch (final UnknownModuleException e) {
            throw NO_SUCH_MODULE.create(argument);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return CommandSource.suggestMatching(Client.getInstance().getModuleRepository().getModules().stream().map(Module::getId), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static ModuleArgumentType create() {
        return INSTANCE;
    }

    public static Module get(final CommandContext<?> context) {
        return context.getArgument("module", Module.class);
    }
}
