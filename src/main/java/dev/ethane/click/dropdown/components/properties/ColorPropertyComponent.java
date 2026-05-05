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

   @Override
   public void render(MgfxContext context, int mouseX, int mouseY) {
      ClickGUIModule guiModule = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
      float expansion = 1.0F;
      if (this.parent instanceof ModuleComponent moduleComponent) {
         expansion = moduleComponent.getExpansionProgress();
      }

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
      float previewWidth = 17.5F;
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
         float sbBoxX = this.x + 2.5F;
         float sbBoxY = this.y + 15.0F;
         float sbBoxWidth = this.width - 5.0F;
         float sbBoxHeight = 40.0F;
         float sbInset = 3.0F;
         float sbClickableWidth = sbBoxWidth - 6.0F;
         float sbClickableHeight = 34.0F;
         if (this.draggingSB) {
            float mouseXOffset = Math.max(0.0F, Math.min(sbClickableWidth, mouseX - (sbBoxX + 3.0F)));
            float mouseYOffset = Math.max(0.0F, Math.min(34.0F, mouseY - (sbBoxY + 3.0F)));
            float saturation = mouseXOffset / sbClickableWidth;
            float brightness = 1.0F - mouseYOffset / 34.0F;
            this.getValue().setValue(new Color(Color.HSBtoRGB(this.hue, saturation, brightness)));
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
         context.drawRectangle(Rectangle.builder().xywh(sbPickerX - 0.5F, sbPickerY - 0.5F, 4.0F, 4.0F).radius(1.5F).color(-16777216));
         context.drawRectangle(Rectangle.builder().xywh(sbPickerX, sbPickerY, 3.0F, 3.0F).radius(1.5F).color(this.getValue().getRGB()));
         float hueBarY = sbBoxY + 40.0F + 5.0F;
         float hueBarHeight = 5.0F;
         float hueBarWidth = this.width - 5.0F;
         float hueBarX = this.x + 2.5F;
         if (this.draggingHue) {
            float mouseXOffset = Math.max(0.0F, Math.min(hueBarWidth, mouseX - hueBarX));
            this.hue = mouseXOffset / hueBarWidth;
            this.getValue().setValue(new Color(Color.HSBtoRGB(this.hue, this.hsbCache[1], this.hsbCache[2])));
         }

         this.renderHue = this.renderHue + (this.hue - this.renderHue) * 0.2F;
         float huePickerX = hueBarX + this.renderHue * hueBarWidth;
         float huePickerY = hueBarY + 2.5F;
         context.drawRectangle(Rectangle.builder().xywh(huePickerX - 0.5F, huePickerY - 0.5F, 4.0F, 4.0F).radius(1.5F).color(-16777216));
         context.drawRectangle(Rectangle.builder().xywh(huePickerX, huePickerY, 3.0F, 3.0F).radius(1.5F).color(this.getValue().getRGB()));
         context.pop();
      }
   }

   @Override
   public void mouseClicked(class_11909 event) {
      try {
         float sbBoxX = this.x + 2.5F;
         float sbBoxY = this.y + 15.0F;
         float sbBoxWidth = this.width - 5.0F;
         float sbBoxHeight = 40.0F;
         float hueBarY = sbBoxY + 40.0F + 5.0F;
         float hueBarHeight = 5.0F;
         float hueBarWidth = this.width - 5.0F;
         float hueBarX = this.x + 2.5F;
         if (event.method_74245() == 0) {
            if (this.expanded) {
               if (this.isHovered(hueBarX, hueBarY, hueBarWidth, 5.0, event.comp_4798(), event.comp_4799())) {
                  this.draggingHue = true;
               } else if (this.isHovered(sbBoxX, sbBoxY, sbBoxWidth, 40.0, event.comp_4798(), event.comp_4799())) {
                  this.draggingSB = true;
               } else if (this.isHovered(this.x, this.y, this.width, 15.0, event.comp_4798(), event.comp_4799())) {
                  this.expanded = false;
               }
            } else if (this.isHovered(this.x, this.y, this.width, 15.0, event.comp_4798(), event.comp_4799())) {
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
      return this.expanded ? 67.0F : 11.0F;
   }
}
