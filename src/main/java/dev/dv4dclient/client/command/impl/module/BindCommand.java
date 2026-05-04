package dev.dv4dclient.client.command.impl.module;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.command.Command;
import dev.dv4dclient.client.command.arguments.BindArgumentType;
import dev.dv4dclient.client.command.arguments.ModuleArgumentType;
import dev.dv4dclient.client.module.binding.repository.BindingRepository;
import dev.dv4dclient.client.module.binding.type.InputType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

// TODO: Implement bind command for configs look into BindType enum.
public final class BindCommand extends Command {
    private static final BindingRepository BIND_REPOSITORY = Client.getInstance().getBindingRepository();

    public BindCommand() {
        super("bind", "Sets the keybind of specified action.", "b");
    }

    @Override
    protected void onCommand(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(literal("module")
                .then(argument("module_name", ModuleArgumentType.create())
                        .then(argument("bind", BindArgumentType.create())
                                .executes(context -> {
                                    final Module module = context.getArgument("module_name", Module.class);
                                    final String bind = context.getArgument("bind", String.class);
                                    final String bindName = bind.toUpperCase();

                                    final Integer bindCode = BIND_REPOSITORY.getNamedBindingMap().get(bindName);

                                    if (bindCode == null) {
                                        mc.player.sendMessage(Text.of("Invalid bind: §l" + bindName), false);
                                        return SINGLE_SUCCESS;
                                    }

                                    BIND_REPOSITORY.getBindingService().clearBindings(module);
                                    BIND_REPOSITORY.getBindingService().register(bindCode, module, InputType.KEYBOARD);

                                    mc.player.sendMessage(Text.of("Successfully set §l" + module.getName() + "§r bind to §l" + bindName + "§7!"), false);
                                    return SINGLE_SUCCESS;
                                }))));
    }
}
