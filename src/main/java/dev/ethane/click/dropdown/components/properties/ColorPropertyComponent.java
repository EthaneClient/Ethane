package dev.ethane.click.dropdown.components.properties;

import java.awt.Color;
import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.dropdown.components.ModuleComponent;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.utils.render.ColorUtil;
import net.minecraft.class_11909;

public class ColorPropertyComponent extends PropertyComponent<ColorProperty> {
   private boolean draggingHue;
   private boolean draggingSB;
   private float hue;
   private float renderHue;
   private float renderSaturation;
   private float renderBrightness;
   private final String name;
   private final String lowerCaseName;
   private final float[] hsbCache = new float[3];
   private final MgfxFont font;

   public ColorPropertyComponent(Component parent, ColorProperty value) {
      super(value);
      this.parent = parent;
      this.name = value.getName();
      this.lowerCaseName = value.getName().toLowerCase();
      Color color = value.getValue();
      Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), this.hsbCache);
      this.hue = this.hsbCache[0];
      this.renderHue = this.hue;
      this.renderSaturation = this.hsbCache[1];
      this.renderBrightness = this.hsbCache[2];
      this.font = MgfxFontRepository.fetch("product_sans_bold", 6.5F);
   }

   private float hueBarY() {
      return (this.y + 15.0F) + 40.0F + 5.0F;
   }

   @Override
   public void render(MgfxContext context, int mouseX, int mouseY) {
      ClickGUIModule guiModule = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
      float expansion = 1.0F;
      if (this.parent instanceof ModuleComponent moduleComponent) {
         expansion = moduleComponent.getExpansionProgress();
      }

      // Property label
      context.push();
      context.translate(this.x * context.getScale(), (this.parent.y + this.parent.height) * context.getScale());
      context.scale(expansion);
      context.translate(-(this.x * context.getScale()), -((this.parent.y + this.parent.height) * context.getScale()));
      context.drawFont(
              Msdf.builder()
                      .font(this.font.getFont())
                      .text(guiModule.lowerCaseProperty.getValue() ? this.lowerCaseName : this.name)
                      .xy(this.x + 2.5F, this.y + 1.5F)
                      .size(this.font.getSize())
                      .color(ColorUtil.applyOpacity(-1, expansion))
      );
      context.pop();

      // Color preview chip
      context.push();
      context.translate((this.x + this.width) * context.getScale(), (this.parent.y + this.parent.height) * context.getScale());
      context.scale(expansion);
      context.translate(-((this.x + this.width) * context.getScale()), -((this.parent.y + this.parent.height) * context.getScale()));
      context.drawRectangle(
              Rectangle.builder()
                      .xywh(this.x + this.width - 17.5F - 2.5F, this.y + 1.5F, 17.5F, 8.0F)
                      .radius(4.0F)
                      .color(ColorUtil.applyOpacity(this.getValue().getValue().getRGB(), expansion))
      );
      context.pop();

      if (this.expanded) {
         context.push();
         context.translate((this.x + this.width / 2.0F) * context.getScale(), (this.parent.y + this.parent.height) * context.getScale());
         context.scale(expansion);
         context.translate(-((this.x + this.width / 2.0F) * context.getScale()), -((this.parent.y + this.parent.height) * context.getScale()));

         Color color = this.getValue().getValue();
         Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), this.hsbCache);

         // --- SB box ---
         float sbBoxX = this.x + 2.5F;
         float sbBoxY = this.y + 15.0F;
         float sbBoxWidth = this.width - 5.0F;
         float sbClickableWidth = sbBoxWidth - 6.0F;

         if (this.draggingSB) {
            float mouseXOffset = Math.max(0.0F, Math.min(sbClickableWidth, mouseX - (sbBoxX + 3.0F)));
            float mouseYOffset = Math.max(0.0F, Math.min(34.0F, mouseY - (sbBoxY + 3.0F)));
            float saturation = mouseXOffset / sbClickableWidth;
            float brightness = 1.0F - mouseYOffset / 34.0F;
            applyHSB(this.hue, saturation, brightness);
         }

         context.drawRectangle(
                 Rectangle.builder()
                         .xywh(sbBoxX, sbBoxY, sbBoxWidth, 40.0F)
                         .radius(6.0F)
                         .paint(
                                 MgfxPaint.builder()
                                         .horizontalGradient(ColorUtil.applyOpacity(-1, expansion), ColorUtil.applyOpacity(Color.HSBtoRGB(this.hue, 1.0F, 1.0F), expansion))
                         )
         );
         context.drawRectangle(
                 Rectangle.builder()
                         .xywh(sbBoxX - 0.25F, sbBoxY - 0.25F, sbBoxWidth + 0.5F, 40.5F)
                         .radius(6.0F)
                         .paint(MgfxPaint.builder().verticalGradient(ColorUtil.applyOpacity(-16777216, 0), ColorUtil.applyOpacity(-16777216, expansion)))
         );

         this.renderSaturation = this.renderSaturation + (this.hsbCache[1] - this.renderSaturation) * 0.2F;
         this.renderBrightness = this.renderBrightness + (this.hsbCache[2] - this.renderBrightness) * 0.2F;
         float sbPickerX = sbBoxX + 3.0F + this.renderSaturation * sbClickableWidth;
         float sbPickerY = sbBoxY + 3.0F + (1.0F - this.renderBrightness) * 34.0F;
         context.drawRectangle(Rectangle.builder().xywh(sbPickerX - 1.0F, sbPickerY - 1.0F, 5.0F, 5.0F).radius(2.0F).color(0xFF000000));
         context.drawRectangle(Rectangle.builder().xywh(sbPickerX - 0.5F, sbPickerY - 0.5F, 4.0F, 4.0F).radius(2.0F).color(0xFFFFFFFF));
         context.drawRectangle(Rectangle.builder().xywh(sbPickerX + 0.5F, sbPickerY + 0.5F, 2.0F, 2.0F).radius(1.0F).color(this.getValue().getRGB()));

         // --- Hue bar ---
         float hueBarY = hueBarY();
         float hueBarWidth = this.width - 5.0F;
         float hueBarX = this.x + 2.5F;
         float hueBarHeight = 4.0F;

         if (this.draggingHue) {
            float mouseXOffset = Math.max(0.0F, Math.min(hueBarWidth, mouseX - hueBarX));
            this.hue = mouseXOffset / hueBarWidth;
            applyHSB(this.hue, this.hsbCache[1], this.hsbCache[2]);
         }

         float segW = hueBarWidth / 6.0F;
         int[] hueStops = {
                 0xFFFF0000, 0xFFFFFF00, 0xFF00FF00,
                 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
         };
         for (int i = 0; i < 6; i++) {
            float segX = hueBarX + i * segW;
            float radL = (i == 0) ? hueBarHeight / 2.0F : 0.0F;
            float radR = (i == 5) ? hueBarHeight / 2.0F : 0.0F;
            context.drawRectangle(
                    Rectangle.builder()
                            .xywh(segX, hueBarY, segW + (i < 5 ? 0.75F : 0.0F), hueBarHeight)
                            .radius(radL, radR, radR, radL)
                            .paint(MgfxPaint.builder().horizontalGradient(
                                    ColorUtil.applyOpacity(hueStops[i], expansion),
                                    ColorUtil.applyOpacity(hueStops[i + 1], expansion)
                            ))
            );
         }

         this.renderHue = this.renderHue + (this.hue - this.renderHue) * 0.2F;
         float huePickerX = hueBarX + this.renderHue * hueBarWidth;
         float huePickerY = hueBarY + hueBarHeight / 2.0F;
         context.drawRectangle(Rectangle.builder().xywh(huePickerX - 1.0F, huePickerY - 1.0F, 5.0F, 5.0F).radius(2.0F).color(0xFF000000));
         context.drawRectangle(Rectangle.builder().xywh(huePickerX - 0.5F, huePickerY - 0.5F, 4.0F, 4.0F).radius(2.0F).color(0xFFFFFFFF));
         context.drawRectangle(Rectangle.builder().xywh(huePickerX + 0.5F, huePickerY + 0.5F, 2.0F, 2.0F).radius(1.0F).color(this.getValue().getRGB()));

         context.pop();
      }
   }

   private void applyHSB(float h, float s, float bv) {
      Color current = this.getValue().getValue();
      Color newColor = new Color(Color.HSBtoRGB(h, s, bv));
      this.getValue().setValue(new Color(newColor.getRed(), newColor.getGreen(), newColor.getBlue(), current.getAlpha()));
   }

   @Override
   public void mouseClicked(class_11909 event) {
      try {
         float sbBoxX = this.x + 2.5F;
         float sbBoxY = this.y + 15.0F;
         float sbBoxWidth = this.width - 5.0F;
         float hueBarY = hueBarY();
         float hueBarWidth = this.width - 5.0F;
         float hueBarX = this.x + 2.5F;

         if (event.method_74245() == 0) {
            if (this.expanded) {
               if (this.isHovered(hueBarX, hueBarY, hueBarWidth, 4.0F, event.comp_4798(), event.comp_4799())) {
                  this.draggingHue = true;
               } else if (this.isHovered(sbBoxX, sbBoxY, sbBoxWidth, 40.0F, event.comp_4798(), event.comp_4799())) {
                  this.draggingSB = true;
               } else if (this.isHovered(this.x, this.y, this.width, 15.0F, event.comp_4798(), event.comp_4799())) {
                  this.expanded = false;
               }
            } else if (this.isHovered(this.x, this.y, this.width, 15.0F, event.comp_4798(), event.comp_4799())) {
               this.expanded = true;
            }
         }
      } catch (Throwable var10) {
         throw var10;
      }
   }

   @Override
   public void mouseReleased(class_11909 event) {
      if (event.method_74245() == 0) {
         this.draggingHue = false;
         this.draggingSB = false;
      }
   }

   @Override
   public float getTotalHeight() {
      if (!this.expanded) return 11.0F;
      return 67.0F; // Reduced from original (was 67 + padding + sliders)
   }
}