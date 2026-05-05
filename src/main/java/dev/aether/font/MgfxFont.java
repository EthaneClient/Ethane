package dev.aether.font;

import dev.aether.font.msdf.MsdfFont;
import lombok.Generated;
import net.minecraft.class_310;

public class MgfxFont {
   private final String name;
   private final float size;
   private final MsdfFont font;

   public MgfxFont(String name, float size) {
      this.name = name;
      this.size = size;
      String fileName = name.toLowerCase().replace(" ", "_");
      this.font = MsdfFont.create(class_310.method_1551().method_1478(), name, fileName, fileName);
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public float getSize() {
      return this.size;
   }

   @Generated
   public MsdfFont getFont() {
      return this.font;
   }
}
