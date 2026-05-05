package dev.ethane.feature.scripting.wrapper.impl;

import org.luaj.vm2.Varargs;

public class LuaRenderWrapper extends DynamicLuaWrapper {
   private int getStart(Varargs args) {
      return args.arg(1) instanceof LuaRenderWrapper ? 2 : 1;
   }
}
