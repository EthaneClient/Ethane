package dev.ethane.feature.scripting.wrapper.event;

import dev.ethane.event.defined.render.Render2DEvent;
import dev.ethane.feature.scripting.wrapper.impl.DynamicLuaWrapper;
import org.luaj.vm2.LuaValue;

public class LuaRender2DEvent extends DynamicLuaWrapper {
   public LuaRender2DEvent(Render2DEvent event) {
      this.register("width", () -> LuaValue.valueOf(event.getGraphics().method_51421()));
      this.register("height", () -> LuaValue.valueOf(event.getGraphics().method_51443()));
      this.register("delta", () -> LuaValue.valueOf(event.getDelta()));
   }
}
