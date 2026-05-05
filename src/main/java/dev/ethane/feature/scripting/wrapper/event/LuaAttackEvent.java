package dev.ethane.feature.scripting.wrapper.event;

import dev.ethane.event.defined.combat.AttackEvent;
import dev.ethane.feature.scripting.wrapper.impl.DynamicLuaWrapper;
import dev.ethane.feature.scripting.wrapper.impl.LuaEntityWrapper;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.ZeroArgFunction;

public class LuaAttackEvent extends DynamicLuaWrapper {
   public LuaAttackEvent(AttackEvent event) {
      this.register("target", () -> new LuaEntityWrapper(event.getTarget()));
      this.registerMethod("cancel", new ZeroArgFunction() {
         public LuaValue call() {
            event.setCancelled();
            return LuaValue.NIL;
         }
      });
   }
}
