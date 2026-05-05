package dev.aether.font;

import java.util.concurrent.ConcurrentHashMap;

public class MgfxFontRepository {
   private static final ConcurrentHashMap<String, MgfxFont> fonts = new ConcurrentHashMap<>();

   public static MgfxFont fetch(String name, float size) {
      String key = name + ":" + size;
      return fonts.computeIfAbsent(key, k -> new MgfxFont(name, size));
   }
}
