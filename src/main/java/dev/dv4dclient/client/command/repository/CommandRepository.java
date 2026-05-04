package dev.dv4dclient.client.command.repository;

import dev.dv4dclient.client.command.Command;
import dev.dv4dclient.utility.interfaces.IMinecraft;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;

import java.util.*;

public final class CommandRepository implements IMinecraft {
    public static final CommandDispatcher<CommandSource> DISPATCHER = new CommandDispatcher<>();
    public static final List<Command> COMMANDS = new ArrayList<>();

    private CommandRepository(final CommandRepositoryBuilder builder) {
        for (Command command : builder.commands) {
            add(command);
        }

        COMMANDS.sort(Comparator.comparing(Command::getName));
    }

    public static void add(final Command command) {
        COMMANDS.removeIf(existing -> existing.getName().equals(command.getName()));
        command.registerTo(DISPATCHER);
        COMMANDS.add(command);
    }

    public static void dispatch(final String message) throws CommandSyntaxException {
        DISPATCHER.execute(message, Objects.requireNonNull(mc.getNetworkHandler()).getCommandSource());
    }

    public static CommandRepositoryBuilder builder() {
        return new CommandRepositoryBuilder();
    }

    public static final class CommandRepositoryBuilder {
        public final List<Command> commands = new ArrayList<>();

        public CommandRepositoryBuilder putAll(final Command... commands) {
            Collections.addAll(this.commands, commands);
            return this;
        }

        public CommandRepository build() {
            return new CommandRepository(this);
        }

    }
}
