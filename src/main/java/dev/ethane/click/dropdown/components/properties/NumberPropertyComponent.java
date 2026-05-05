package dev.ethane.click.dropdown.components.properties;

import java.text.DecimalFormat;
import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.dropdown.components.ModuleComponent;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.Palette;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.utils.math.MathUtil;
import dev.ethane.utils.render.ColorUtil;
import net.minecraft.class_11909;

public class NumberPropertyComponent extends PropertyComponent<NumberProperty> {
   private static final DecimalFormat FORMAT = new DecimalFormat("0.00");
   private boolean dragging;
   private double renderProgress;
   private final String name;
   private final String lowerCaseName;
   private final MgfxFont font;

   public NumberPropertyComponent(Component parent, NumberProperty value) {
      super(value);
      this.parent = parent;
      this.name = value.getName();
      this.lowerCaseName = value.getName().toLowerCase();
      this.font = MgfxFontRepository.fetch("product_sans_bold", 6.5F);
   }

   @Override
   public void render(MgfxContext context, int mouseX, int mouseY) {
      ClickGUIModule guiModule = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
      float expansion = 1.0F;
      if (this.parent instanceof ModuleComponent moduleComponent) {
         expansion = moduleComponent.getExpansionProgress();
      }

      String valueString = FORMAT.format(this.getValue().getValue());
      if (this.getValue().getSuffix() != null) {
         valueString = valueString + " " + this.getValue().getSuffix();
      }

      float valueWidth = this.font.getFont().width(valueString, 6.5F);
      context.push();
      context.translate((this.x + this.width) * context.getScale(), (this.parent.y + this.parent.height) * context.getScale());
      context.scale(expansion);
      context.translate(-((this.x + this.width) * context.getScale()), -((this.parent.y + this.parent.height) * context.getScale()));
      context.drawFont(
         Msdf.builder()
            .font(this.font.getFont())
            .text(valueString)
            .xy(this.x + this.width - valueWidth - 2.5F, this.y + 1.0F)
            .size(this.font.getSize())
            .color(ColorUtil.applyOpacity(Palette.PROPERTY_TEXT_SECONDARY_COLOR, expansion))
      );
      context.pop();
      context.push();
      context.translate(this.x * context.getScale(), (this.parent.y + this.parent.height) * context.getScale());
      context.scale(expansion);
      context.translate(-(this.x * context.getScale()), -((this.parent.y + this.parent.height) * context.getScale()));
      context.drawFont(
         Msdf.builder()
            .font(this.font.getFont())
            .text(guiModule.lowerCaseProperty.getValue() ? this.lowerCaseName : this.name)
            .xy(this.x + 2.5F, this.y + 1.0F)
            .size(this.font.getSize())
            .color(ColorUtil.applyOpacity(-1, expansion))
      );
      float sliderX = this.x + 2.5F;
      float sliderY = this.y + 11.0F;
      float sliderWidth = this.width - 5.0F;
      float sliderHeight = 2.5F;
      float knobSize = 4.0F;
      double min = this.getValue().getMinValue();
      double max = this.getValue().getMaxValue();
      double value = this.getValue().getValue();
      double range = max - min;
      double targetProgress = (value - min) / range;
      if (this.dragging) {
         float mouseProgress = (mouseX - sliderX) / sliderWidth;
         mouseProgress = Math.min(1.0F, Math.max(0.0F, mouseProgress));
         double newValue = min + range * mouseProgress;
         this.getValue().setValue(MathUtil.roundAndClamp(newValue, min, max, this.getValue().getIncrement()).doubleValue());
      }

      this.renderProgress = this.renderProgress + (targetProgress - this.renderProgress) * 0.075F;
      context.drawRectangle(
         Rectangle.builder()
            .xywh(sliderX, sliderY, sliderWidth, 2.5F)
            .radius(1.75F)
            .color(ColorUtil.applyOpacity(Palette.PROPERTY_BACKGROUND_COLOR, expansion))
      );
      InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
      int primaryColor = interfaceModule.primaryColorProperty.getValue().getRGB();
      int secondaryColor = interfaceModule.secondaryColorProperty.getValue().getRGB();
      int startColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, sliderX);
      int endColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, sliderX + (float)(sliderWidth * this.renderProgress));
      float knobRadius = 2.0F;
      float availableMovement = sliderWidth - 4.0F;
      float knobX = sliderX + knobRadius + availableMovement * (float)this.renderProgress;
      float knobY = sliderY + 1.25F;
      if (this.renderProgress > 0.0) {
         float currentFillWidth = knobX - sliderX;
         if (currentFillWidth > 3.0F) {
            context.drawRectangle(
               Rectangle.builder()
                  .xywh(sliderX, sliderY, (float)(sliderWidth * this.renderProgress), 2.5F)
                  .radius(1.75F)
                  .paint(
                     MgfxPaint.builder()
                        .horizontalGradient(
                           ColorUtil.applyOpacity(ColorUtil.applyOpacity(startColor, expansion), 0.6F),
                           ColorUtil.applyOpacity(ColorUtil.applyOpacity(endColor, expansion), 0.6F)
                        )
                  )
            );
         }
      }

      context.drawRectangle(Rectangle.builder().xywh(knobX - 2.0F, knobY - 2.0F, 4.0F, 4.0F).radius(2.5F).color(ColorUtil.applyOpacity(endColor, expansion)));
      context.pop();
   }

   @Override
   public void mouseClicked(class_11909 event) {
      try {
         if (event.method_74245() == 0) {
            float sliderX = this.x + 2.5F;
            float sliderY = this.y + 11.0F;
            float sliderWidth = this.width - 5.0F;
            float sliderHeight = 6.0F;
            if (this.isHovered(sliderX, sliderY - 3.0F, sliderWidth, sliderHeight + 4.0F, event.comp_4798(), event.comp_4799())) {
               this.dragging = true;
            }
         }
      } catch (Throwable var6) {
         throw var6;
      }
   }

   @Override
   public void mouseReleased(class_11909 event) {
      if (event.method_74245() == 0) {
         this.dragging = false;
      }
   }

   @Override
   public float getTotalHeight() {
      return 14.65F;
   }
}
