package dev.ethane.feature.command.defined.module;

import com.ibm.icu.impl.Pair;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Optional;
import dev.ethane.Ethane;
import dev.ethane.feature.binding.repository.BindRepository;
import dev.ethane.feature.binding.type.InputType;
import dev.ethane.feature.command.Command;
import dev.ethane.feature.command.arguments.BindArgumentType;
import dev.ethane.feature.command.arguments.ModuleArgumentType;
import dev.ethane.feature.module.Module;
import dev.ethane.utils.misc.ChatUtil;
import net.minecraft.class_637;

public class BindCommand extends Command {
   private static final BindRepository BIND_REPOSITORY = Ethane.getInstance().getBindRepository();

   public BindCommand() {
      super("bind");
   }

   @Override
   protected void onCommand(LiteralArgumentBuilder<class_637> builder) {
      ((LiteralArgumentBuilder)builder.executes(context -> {
         ChatUtil.sendMessage("Usage: .bind <module> <key|clear>");
         return 1;
      })).then(((RequiredArgumentBuilder)argument("module", ModuleArgumentType.create()).executes(context -> {
         Module module = (Module)context.getArgument("module", Module.class);
         Optional<Pair<Integer, InputType>> bind = Ethane.getInstance().getBindRepository().getBindingService().getKeyFromBindable(module);
         if (bind.isPresent()) {
            ChatUtil.sendMessage(module.getName() + " is currently bound to " + bind.get().first);
         } else {
            ChatUtil.sendMessage(module.getName() + " is not bound.");
         }

         return 1;
      })).then(argument("bind", BindArgumentType.create()).executes(context -> {
         Module module = (Module)context.getArgument("module", Module.class);
         String bind = (String)context.getArgument("bind", String.class);
         String bindName = bind.toUpperCase();
         BIND_REPOSITORY.getBindingService().clearBindings(module);
         if (bindName.equals("CLEAR")) {
            ChatUtil.sendMessage("Cleared bind for " + module.getName());
            return 1;
         } else {
            Integer bindCode = BIND_REPOSITORY.getNamedBindingMap().get(bindName);
            if (bindCode == null) {
               ChatUtil.sendErrorMessage("Unknown bind: " + bindName);
               return 1;
            } else {
               if (bindCode < 10 && bindName.startsWith("MOUSE_")) {
                  BIND_REPOSITORY.getBindingService().register(bindCode, module, InputType.MOUSE);
               } else {
                  BIND_REPOSITORY.getBindingService().register(bindCode, module, InputType.KEYBOARD);
               }

               ChatUtil.sendMessage("Bound " + module.getName() + " to " + bindName);
               return 1;
            }
         }
      })));
   }
}
