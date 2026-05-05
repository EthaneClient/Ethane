package dev.ethane.feature.module.defined.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.ethane.Ethane;
import dev.ethane.event.defined.render.Render2DEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.translation.ModuleAnimation;
import lombok.Generated;

public class ArrayListModule extends Module {
   public static ArrayListModule INSTANCE;
   public final Property<ArrayListModule.Theme> themeProperty = new EnumProperty<>("Theme", ArrayListModule.Theme.BACKGROUND);
   private final Property<Boolean> fontShadowProperty = new BooleanProperty("Font Shadow", false).hideIf(() -> {
      InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
      return interfaceModule.fontTypeProperty.getValue() != InterfaceModule.FontType.MINECRAFT;
   });
   private final Property<Boolean> lowerCaseProperty = new BooleanProperty("Lower Case", false);
   private final Property<Boolean> showSuffixProperty = new BooleanProperty("Show Suffix", true);
   private static final Map<String, ModuleAnimation> animationMap = new HashMap<>();
   private static int lastWidth;
   private static int lastHeight;
   private final List<Module> sortedModules = new ArrayList<>();
   private boolean needsSort = true;
   private static final int BG_COLOR_2 = new Color(0, 0, 0, 140).getRGB();
   private final MgfxFont font;

   public ArrayListModule() {
      super("Array List", "Displays a list of enabled modules.", ModuleCategory.RENDER);
      INSTANCE = this;
      MgfxFont loadedFont;
      try {
         loadedFont = MgfxFontRepository.fetch("product_sans_bold", 9.0F);
      } catch (Throwable ignored) {
         loadedFont = null;
      }

      this.font = loadedFont;
      this.addProperties(new Property[]{this.themeProperty, this.fontShadowProperty, this.lowerCaseProperty, this.showSuffixProperty});
   }

   private ModuleAnimation getAnimation(Module module) {
      return animationMap.computeIfAbsent(module.getId(), id -> new ModuleAnimation(this.mc.method_22683().method_4486() + 10, 0.0));
   }

   private void updateSortedModules(InterfaceModule interfaceModule) {
      if (this.needsSort) {
         this.sortedModules.clear();

         for (Module m : Ethane.getInstance().getModuleRepository().getModules()) {
            if (m != this) {
               this.sortedModules.add(m);
            }
         }

         this.sortedModules.sort(Comparator.<Module>comparingDouble(mx -> this.getWidth(mx, interfaceModule)).reversed());
         this.needsSort = false;
      }
   }

   @Subscribe
   private void onRender2D(Render2DEvent e) {
      InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
      this.handleResize();
      this.updateSortedModules(interfaceModule);
      float y = 7.5F;
      boolean first = true;
      int primaryColor = ((ColorProperty)interfaceModule.primaryColorProperty).getRGB();
      int secondaryColor = ((ColorProperty)interfaceModule.secondaryColorProperty).getRGB();

      for (Module module : this.sortedModules) {
         ModuleAnimation anim = this.getAnimation(module);
         boolean enabled = module.isEnabled();
         if (!enabled && anim.getX() >= this.mc.method_22683().method_4486() + 4.0F) {
            anim.setY(y);
         } else {
            float width = this.getWidth(module, interfaceModule);
            if (enabled) {
               if (anim.getX() >= this.mc.method_22683().method_4486()) {
                  anim.setY(y);
               }

               anim.animate(this.mc.method_22683().method_4486() - width - 9.5F, y);
            } else {
               anim.animate(this.mc.method_22683().method_4486() + 5.0F, y);
            }

            float currentY = (float)anim.getY();
            e.getContext().drawRectangle(Rectangle.builder().xywh((float)anim.getX(), currentY, width + 4.0F, 12.0F).color(BG_COLOR_2));
            int waveColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, y);
            switch ((ArrayListModule.Theme)this.themeProperty.getValue()) {
               case BAR:
                  e.getContext()
                          .drawRectangle(
                                  Rectangle.builder()
                                          .xywh((float)anim.getX() + width + 3.8F, currentY + 1.5F, 2.0F, 9.0F)
                                          .color(waveColor)
                                          .radius(0.0F, 2.5F, 2.5F, 0.0F)
                          );
                  break;
               case BORDER:
                  e.getContext().drawRectangle(Rectangle.builder().xywh((float)anim.getX() + width + 3.8F, currentY, 1.0F, 12.0F).color(waveColor));
                  if (first) {
                     e.getContext().drawRectangle(Rectangle.builder().xywh((float)anim.getX(), currentY, width + 4.0F, 1.0F).color(waveColor));
                  }
            }

            String name = module.getName();
            String suffix = module.getSuffix();
            if (this.lowerCaseProperty.getValue()) {
               name = name.toLowerCase();
               if (suffix != null) {
                  suffix = suffix.toLowerCase();
               }
            }

            if (interfaceModule.fontTypeProperty.getValue() == InterfaceModule.FontType.MINECRAFT) {
               e.getGraphics()
                       .method_51433(this.mc.field_1772, name, (int)(anim.getX() + 3.0), (int)(currentY + 2.5), waveColor, this.fontShadowProperty.getValue());
               if (module.getSuffix() != null && this.showSuffixProperty.getValue()) {
                  e.getGraphics()
                          .method_51433(
                                  this.mc.field_1772,
                                  "[" + suffix + "]",
                                  (int)(anim.getX() + 3.0 + this.mc.field_1772.method_1727(" " + name)),
                                  (int)(currentY + 2.5),
                                  new Color(211, 211, 211).getRGB(),
                                  this.fontShadowProperty.getValue()
                          );
               }
            } else if (this.font != null) {
               e.getContext()
                       .drawFont(Msdf.builder().font(this.font.getFont()).text(name).xy((float)(anim.getX() + 2.0), currentY + 0.5F).size(9.0F).color(waveColor));
               if (module.getSuffix() != null && this.showSuffixProperty.getValue()) {
                  e.getContext()
                          .drawFont(
                                  Msdf.builder()
                                          .font(this.font.getFont())
                                          .text("[" + suffix + "]")
                                          .xy((float)(anim.getX() + 2.0 + this.font.getFont().width(" " + name, 9.0F)), currentY + 0.5F)
                                          .size(9.0F)
                                          .color(new Color(211, 211, 211))
                          );
               }
            } else {
               e.getGraphics().method_51433(this.mc.field_1772, name, (int)(anim.getX() + 3.0), (int)(currentY + 2.5), waveColor, this.fontShadowProperty.getValue());
               if (module.getSuffix() != null && this.showSuffixProperty.getValue()) {
                  e.getGraphics()
                          .method_51433(
                                  this.mc.field_1772,
                                  "[" + suffix + "]",
                                  (int)(anim.getX() + 3.0 + this.mc.field_1772.method_1727(" " + name)),
                                  (int)(currentY + 2.5),
                                  new Color(211, 211, 211).getRGB(),
                                  this.fontShadowProperty.getValue()
                          );
               }
            }

            y += 12.0F;
            first = false;
         }
      }
   }

   private void handleResize() {
      int width = this.mc.method_22683().method_4486();
      int height = this.mc.method_22683().method_4502();
      if (lastWidth != width || lastHeight != height) {
         if (lastWidth != 0) {
            int deltaX = width - lastWidth;
            int deltaY = height - lastHeight;

            for (ModuleAnimation anim : animationMap.values()) {
               anim.setX(anim.getX() + deltaX);
               anim.setY(anim.getY() + deltaY);
            }
         }

         lastWidth = width;
         lastHeight = height;
      }
   }

   private float getWidth(Module module, InterfaceModule interfaceModule) {
      String name = (module.getSuffix() == null || !this.showSuffixProperty.getValue())
              ? module.getName()
              : module.getName() + " [" + module.getSuffix() + "]";
      if (this.lowerCaseProperty.getValue()) {
         name = name.toLowerCase();
      }

      return interfaceModule.fontTypeProperty.getValue() == InterfaceModule.FontType.MINECRAFT || this.font == null
              ? this.mc.field_1772.method_1727(name)
              : this.font.getFont().width(name, 9.0F);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.needsSort = true;
   }

   public void setNeedsSort() {
      this.needsSort = true;
   }

   public static enum Theme {
      BACKGROUND("Background"),
      BAR("Bar"),
      BORDER("Border");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private Theme(final String name) {
         this.name = name;
      }
   }
}