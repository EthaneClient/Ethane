package dev.ethane.feature.module.defined.render.elements;

import java.awt.Color;
import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.feature.drag.DraggableComponent;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.utils.render.ColorUtil;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;

public class FPSDraggableElement extends DraggableComponent {
   private float outlineAlpha;

   public FPSDraggableElement() {
      super("FPS", 10.0F, 10.0F, 50.0F, 15.0F, 4.0F);
   }

   @Override
   protected void onRender(MgfxContext context, class_332 graphics, float x, float y, float w, float h) {
      InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
      boolean productSans = interfaceModule.fontTypeProperty.getValue() == InterfaceModule.FontType.PRODUCT_SANS;
      String label = "FPS";
      if (interfaceModule.lowerCaseProperty.getValue()) {
         label = label.toLowerCase();
      }

      String value = " " + class_310.method_1551().method_47599();
      float fontSize = 10.5F;
      float labelWidth;
      float valueWidth;
      if (productSans) {
         labelWidth = interfaceModule.font.getFont().width(label, fontSize);
         valueWidth = interfaceModule.font.getFont().width(value, fontSize);
      } else {
         labelWidth = class_310.method_1551().field_1772.method_1727(label);
         valueWidth = class_310.method_1551().field_1772.method_1727(value);
      }

      this.setWidth(labelWidth + valueWidth + 8.0F);
      this.setHeight(productSans ? 16.0F : 15.0F);
      context.drawRectangle(Rectangle.builder().xywh(x, y, this.getWidth(), this.getHeight()).radius(this.getRoundness()).color(new Color(15, 15, 15, 180)));
      float targetAlpha = class_310.method_1551().field_1755 instanceof class_408 ? 1.0F : 0.0F;
      this.outlineAlpha = this.outlineAlpha + (targetAlpha - this.outlineAlpha) * 0.15F;
      Color color1 = interfaceModule.primaryColorProperty.getValue();
      Color color2 = interfaceModule.secondaryColorProperty.getValue();
      float currentX = x + 4.0F;
      if (!productSans) {
         for (int i = 0; i < label.length(); i++) {
            char c = label.charAt(i);
            String s = String.valueOf(c);
            int color = ColorUtil.getWaveColor(color1, color2, i * 20);
            graphics.method_25303(class_310.method_1551().field_1772, s, (int)currentX, (int)(y + 4.5F), color);
            currentX += class_310.method_1551().field_1772.method_1727(s);
         }
      } else {
         context.drawFont(
            Msdf.builder()
               .font(interfaceModule.font.getFont())
               .text(label)
               .size(fontSize)
               .xy(currentX, y + 1.5F)
               .paint(
                  MgfxPaint.builder()
                     .gradient(
                        ColorUtil.getWaveColor(color1.getRGB(), color2.getRGB(), currentX),
                        ColorUtil.getWaveColor(color1.getRGB(), color2.getRGB(), currentX + interfaceModule.font.getFont().width(label, fontSize) + 15.0F),
                        currentX,
                        y,
                        currentX + interfaceModule.font.getFont().width(label, fontSize),
                        y + 15.5F
                     )
               )
         );
         currentX += interfaceModule.font.getFont().width(label, fontSize);
      }

      if (productSans) {
         context.drawFont(Msdf.builder().font(interfaceModule.font.getFont()).text(value).size(fontSize).xy(currentX, y + 2.0F).color(-1));
      } else {
         graphics.method_25303(class_310.method_1551().field_1772, value, (int)currentX + 1, (int)(y + 4.5F), -1);
      }
   }

   @Override
   protected void onRenderBloom(class_332 graphics, float x, float y, float w, float h) {
   }
}
