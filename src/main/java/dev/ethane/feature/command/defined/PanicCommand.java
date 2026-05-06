package dev.ethane.feature.command.defined;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.ethane.Ethane;
import dev.ethane.feature.command.Command;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.utils.misc.ChatUtil;
import net.minecraft.class_637;

/**
 * .panic – disables every module except InterfaceModule.
 */
public class PanicCommand extends Command {

    public PanicCommand() {
        super("panic");
    }

    @Override
    protected void onCommand(LiteralArgumentBuilder<class_637> builder) {
        builder.executes(context -> {
            int count = 0;
            for (Module module : Ethane.getInstance().getModuleRepository().getModules()) {
                if (module instanceof InterfaceModule) continue;
                if (module.isEnabled()) {
                    module.setEnabled(false);
                    count++;
                }
            }
            ChatUtil.sendMessage("Disabled " + count + " module" + (count == 1 ? "" : "s") + ".");
            return 1;
        });
    }
}