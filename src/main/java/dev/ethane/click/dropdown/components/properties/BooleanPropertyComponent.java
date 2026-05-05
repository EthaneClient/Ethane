package dev.ethane.click.dropdown.components.properties;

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
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.utils.misc.SoundUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import net.minecraft.class_11909;

public class BooleanPropertyComponent extends PropertyComponent<BooleanProperty> {
   private final Animation animation = new Animation(Easing.OUT_ELASTIC, 1000L);
   private final Animation color = new Animation(Easing.SMOOTH, 500L);
   private final String name;
   private final String lowerCaseName;
   private final MgfxFont font;

   public BooleanPropertyComponent(Component parent, BooleanProperty value) {
      super(value);
      this.parent = parent;
      this.name = value.getName();
      this.lowerCaseName = value.getName().toLowerCase();
      this.font = MgfxFontRepository.fetch("product_sans_bold", 6.5F);
   }

   @Override
   public void render(MgfxContext context, int mouseX, int mouseY) {
      ClickGUIModule guiModule = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
      InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
      int primaryColor = interfaceModule.primaryColorProperty.getValue().getRGB();
      int secondaryColor = interfaceModule.secondaryColorProperty.getValue().getRGB();
      this.animation.process(this.getValue().getValue() ? 1.0 : 0.0);
      this.color.process(this.getValue().getValue() ? 1.0 : 0.0);
      float expansion = 1.0F;
      if (this.parent instanceof ModuleComponent moduleComponent) {
         expansion = moduleComponent.getExpansionProgress();
      }

      float switchWidth = 18.0F;
      float switchHeight = this.height - 5.0F + 2.0F;
      float switchX = this.x + this.width - 18.0F - 2.5F;
      float switchY = this.y + 1.5F;
      float guiScale = context.getScale();
      context.push();
      context.translate((this.x + this.width) * guiScale, (this.parent.y + this.parent.height) * guiScale);
      context.scale(expansion);
      context.translate(-(this.x + this.width) * guiScale, -(this.parent.y + this.parent.height) * guiScale);
      context.drawRectangle(
         Rectangle.builder()
            .xywh(switchX, switchY, 18.0F, switchHeight)
            .radius(switchHeight / 2.0F + 0.5F)
            .paint(
               MgfxPaint.builder()
                  .horizontalGradient(
                     ColorUtil.applyOpacity(ColorUtil.interpolate(Palette.PROPERTY_BACKGROUND_COLOR, primaryColor, this.color.getValue()), expansion),
                     ColorUtil.applyOpacity(ColorUtil.interpolate(Palette.PROPERTY_BACKGROUND_COLOR, secondaryColor, this.color.getValue()), expansion)
                  )
            )
      );
      float circleSize = 6.0F;
      float circleX = (float)(this.x + this.width - 18.0F - 2.0F + 9.15F * this.animation.getValue()) + 1.0F;
      float circleY = this.y + 3.0F;
      context.drawRectangle(
         Rectangle.builder()
            .xywh(circleX, circleY, 6.0F, 6.0F)
            .radius(3.5F)
            .color(ColorUtil.applyOpacity(ColorUtil.interpolate(Palette.PROPERTY_KNOB_DISABLED_COLOR, -1, this.color.getValue()), expansion))
      );
      context.pop();
      context.push();
      context.translate(this.x * guiScale, (this.parent.y + this.parent.height) * guiScale);
      context.scale(expansion);
      context.translate(-this.x * guiScale, -(this.parent.y + this.parent.height) * guiScale);
      context.drawFont(
         Msdf.builder()
            .font(this.font.getFont())
            .text(guiModule.lowerCaseProperty.getValue() ? this.lowerCaseName : this.name)
            .xy(this.x + 2.5F, this.y + 2.25F)
            .size(this.font.getSize())
            .color(ColorUtil.applyOpacity(-1, expansion))
      );
      context.pop();
   }

   @Override
   public void mouseClicked(class_11909 event) {
      try {
         if (this.isHovered(event.comp_4798(), event.comp_4799()) && event.method_74245() == 0) {
            this.getValue().toggle();
            SoundUtil.play(this.getValue().getValue() ? "enable" : "disable");
         }
      } catch (Throwable var3) {
         throw var3;
      }
   }

   @Override
   public float getTotalHeight() {
      return 12.15F;
   }
}
