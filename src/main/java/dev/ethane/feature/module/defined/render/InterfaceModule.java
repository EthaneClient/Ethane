package dev.ethane.feature.module.defined.render;

import java.awt.Color;
import dev.aether.builders.Msdf;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.ethane.Ethane;
import dev.ethane.event.defined.render.Render2DEvent;
import dev.ethane.event.defined.render.RenderBloomEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.drag.DraggableComponent;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.render.elements.BPSDraggableElement;
import dev.ethane.feature.module.defined.render.elements.FPSDraggableElement;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.utils.render.ColorUtil;
import lombok.Generated;

public class InterfaceModule extends Module {
   public final Property<InterfaceModule.FontType> fontTypeProperty = new EnumProperty<>("Font", InterfaceModule.FontType.MINECRAFT);
   public final Property<Boolean> lowerCaseProperty = new BooleanProperty("Lower Case", false);
   public final Property<Boolean> fpsProperty = new BooleanProperty("FPS", true);
   public final Property<Boolean> bpsProperty = new BooleanProperty("BPS", true);
   public final Property<Boolean> targetHudProperty = new BooleanProperty("Target HUD", true);
   public final Property<Color> primaryColorProperty = new ColorProperty("Primary Color", new Color(7, 236, 253));
   public final Property<Color> secondaryColorProperty = new ColorProperty("Secondary Color", new Color(0, 142, 250));
   public final MgfxFont font;

   public InterfaceModule() {
      super("Interface", "Displays the client.", ModuleCategory.RENDER);
      this.addProperties(
         new Property[]{
            this.fontTypeProperty, this.lowerCaseProperty, this.primaryColorProperty, this.secondaryColorProperty, this.fpsProperty, this.bpsProperty, this.targetHudProperty
         }
      );
      Ethane.getInstance().getDraggableRepository().register(new FPSDraggableElement());
      Ethane.getInstance().getDraggableRepository().register(new BPSDraggableElement());
      MgfxFont loadedFont;
      try {
         loadedFont = MgfxFontRepository.fetch("product_sans_bold", 10.0F);
      } catch (Throwable ignored) {
         loadedFont = null;
      }

      this.font = loadedFont;
   }

   @Subscribe
   public void onRender(Render2DEvent event) {
      if (!this.mc.field_1690.field_1842) {
         double mouseX = this.mc.field_1729.method_1603() * this.mc.method_22683().method_4486() / this.mc.method_22683().method_4480();
         double mouseY = this.mc.field_1729.method_1604() * this.mc.method_22683().method_4502() / this.mc.method_22683().method_4507();

         for (DraggableComponent draggable : Ethane.getInstance().getDraggableRepository().getDraggables()) {
            if ((!(draggable instanceof FPSDraggableElement) || this.fpsProperty.getValue())
               && (!(draggable instanceof BPSDraggableElement) || this.bpsProperty.getValue())
               ) {
               draggable.render(event.getGraphics(), (int)mouseX, (int)mouseY, event.getDelta());
            }
         }

         float baseX = 5.0F;
         int color1 = ColorUtil.getWaveColor(((ColorProperty)this.primaryColorProperty).getRGB(), ((ColorProperty)this.secondaryColorProperty).getRGB(), baseX);
         float titleWidth = this.font != null ? this.font.getFont().width(this.lowerCaseProperty.getValue() ? "ethane" : "Ethane", 15.5F) : this.mc.field_1772.method_1727(this.lowerCaseProperty.getValue() ? "ethane" : "Ethane");
         int color2 = ColorUtil.getWaveColor(
            ((ColorProperty)this.primaryColorProperty).getRGB(),
            ((ColorProperty)this.secondaryColorProperty).getRGB(),
            baseX + titleWidth - 5.0F
         );
         if (this.fontTypeProperty.getValue() == InterfaceModule.FontType.MINECRAFT || this.font == null) {
            event.getGraphics().method_51448().pushMatrix();
            event.getGraphics().method_51448().scale(1.5F, 1.5F);
            event.getGraphics().method_25303(this.mc.field_1772, this.lowerCaseProperty.getValue() ? "ethane" : "Ethane", 5, 5, color1);
            event.getGraphics().method_51448().popMatrix();
         } else {
            float y = 5.0F;
            switch ((InterfaceModule.FontType)this.fontTypeProperty.getValue()) {
               case PRODUCT_SANS:
                  event.getContext()
                     .drawFont(
                        Msdf.builder()
                           .font(this.font.getFont())
                           .text(this.lowerCaseProperty.getValue() ? "ethane" : "Ethane")
                           .size(15.5F)
                           .xy(baseX + 2.0F, y)
                           .paint(
                              MgfxPaint.builder()
                                 .gradient(
                                    color1,
                                    color2,
                                    baseX + 2.0F,
                                    y,
                                    baseX + 2.0F + this.font.getFont().width(this.lowerCaseProperty.getValue() ? "ethane" : "Ethane", 15.5F),
                                    y + 15.5F
                                 )
                           )
                     );
            }
         }
      }
   }

   @Subscribe
   public void onRenderBloom(RenderBloomEvent event) {
      if (!this.mc.field_1690.field_1842) {
         for (DraggableComponent draggable : Ethane.getInstance().getDraggableRepository().getDraggables()) {
            if ((!(draggable instanceof FPSDraggableElement) || this.fpsProperty.getValue())
               && (!(draggable instanceof BPSDraggableElement) || this.bpsProperty.getValue())
               ) {
               draggable.renderBloom(event.getGraphics(), event.getDelta());
            }
         }
      }
   }

   @Override
   public String getSuffix() {
      return this.fontTypeProperty.getValue().toString();
   }

   public static enum FontType {
      PRODUCT_SANS("Product Sans"),
      MINECRAFT("Minecraft");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private FontType(final String name) {
         this.name = name;
      }
   }
}
