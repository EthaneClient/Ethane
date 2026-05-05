package dev.ethane.feature.command.defined.module;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.ethane.feature.command.Command;
import dev.ethane.feature.command.arguments.ModuleArgumentType;
import dev.ethane.feature.module.Module;
import dev.ethane.utils.misc.ChatUtil;
import net.minecraft.class_637;

public class HideCommand extends Command {
   public HideCommand() {
      super("hide");
   }

   @Override
   protected void onCommand(LiteralArgumentBuilder<class_637> builder) {
      ((LiteralArgumentBuilder)builder.executes(context -> {
         ChatUtil.sendMessage("Usage: .hide <module>");
         return 1;
      })).then(argument("module", ModuleArgumentType.create()).executes(context -> {
         Module module = (Module)context.getArgument("module", Module.class);
         module.setVisible(!module.isVisible());
         ChatUtil.sendMessage(module.getName() + " is now " + (module.isVisible() ? "visible" : "hidden"));
         return 1;
      }));
   }
}
