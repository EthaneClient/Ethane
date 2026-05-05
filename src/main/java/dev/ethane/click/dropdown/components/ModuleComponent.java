package dev.ethane.click.dropdown.components;

import java.util.ArrayList;
import java.util.List;
import dev.aether.builders.Msdf;
import dev.aether.builders.Rectangle;
import dev.aether.builders.paint.MgfxPaint;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.dropdown.DropdownClickGUI;
import dev.ethane.click.dropdown.components.properties.BooleanPropertyComponent;
import dev.ethane.click.dropdown.components.properties.ColorPropertyComponent;
import dev.ethane.click.dropdown.components.properties.EnumPropertyComponent;
import dev.ethane.click.dropdown.components.properties.ModePropertyComponent;
import dev.ethane.click.dropdown.components.properties.NumberPropertyComponent;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.Palette;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.defined.render.InterfaceModule;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.utils.misc.SoundUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import lombok.Generated;
import net.minecraft.class_11909;

public class ModuleComponent extends Component {
   private final Module module;
   private final CategoryComponent parent;
   private final String name;
   private final String lowerCaseName;
   private final float nameWidth;
   private final float lowerCaseNameWidth;
   private final List<PropertyComponent<?>> propertyComponents;
   private final Animation toggleAnimation = new Animation(Easing.SMOOTH, 500L);
   private final Animation nameAnimation = new Animation(Easing.OUT_QUART, 400L);
   private final MgfxFont font;

   public ModuleComponent(CategoryComponent parent, Module module) {
      this.module = module;
      this.parent = parent;
      this.name = module.getName();
      this.lowerCaseName = module.getName().toLowerCase();
      this.font = MgfxFontRepository.fetch("product_sans_bold", 7.5F);
      this.nameWidth = this.font.getFont().width(this.name, 7.5F);
      this.lowerCaseNameWidth = this.font.getFont().width(this.lowerCaseName, 7.5F);
      this.propertyComponents = new ArrayList<>();

      for (Property<?> p : this.module.getPropertyList()) {
         if (p instanceof BooleanProperty booleanProperty) {
            this.propertyComponents.add(new BooleanPropertyComponent(this, booleanProperty));
         } else if (p instanceof EnumProperty<?> enumProperty) {
            this.propertyComponents.add(new EnumPropertyComponent(this, enumProperty));
         } else if (p instanceof ModeProperty<?> modeProperty) {
            this.propertyComponents.add(new ModePropertyComponent(this, modeProperty));
         } else if (p instanceof ColorProperty colorProperty) {
            this.propertyComponents.add(new ColorPropertyComponent(this, colorProperty));
         } else if (p instanceof NumberProperty numberProperty) {
            this.propertyComponents.add(new NumberPropertyComponent(this, numberProperty));
         }
      }
   }

   @Override
   public void render(MgfxContext context, int mouseX, int mouseY) {
      if (this.isHovered(this.x, this.y, this.width, this.height, mouseX, mouseY)) {
         DropdownClickGUI.requestTooltip(this.module.getDescription(), mouseX, mouseY);
      }

      this.toggleAnimation.setDuration(250L);
      this.toggleAnimation.process(this.module.isEnabled() ? 1.0 : 0.0);
      this.nameAnimation.process(this.expanded ? 1.0 : 0.0);
      if (this.last) {
         context.drawRectangle(
            Rectangle.builder()
               .xywh(this.x - 0.3F, this.y - 0.4F, this.width + 0.6F, this.height + 0.8F)
               .color(Palette.MODULE_BACKGROUND)
               .radius(0.0F, 0.0F, 7.0F, 7.0F)
         );
      } else {
         context.drawRectangle(Rectangle.builder().xywh(this.x - 0.3F, this.y - 0.4F, this.width + 0.6F, this.height + 0.8F).color(Palette.MODULE_BACKGROUND));
      }

      if (this.toggleAnimation.getValue() > 0.0) {
         int alpha = (int)(255.0 * this.toggleAnimation.getValue());
         InterfaceModule interfaceModule = Ethane.getInstance().getModuleRepository().getModule(InterfaceModule.class);
         int primaryColor = ((ColorProperty)interfaceModule.primaryColorProperty).getRGB();
         int secondaryColor = ((ColorProperty)interfaceModule.secondaryColorProperty).getRGB();
         int startWaveColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, this.parent.index * 20.0);
         int endWaveColor = ColorUtil.getWaveColor(primaryColor, secondaryColor, (this.parent.index + 1) * 20.0);
         int startColor = startWaveColor & 16777215 | alpha << 24;
         int endColor = endWaveColor & 16777215 | alpha << 24;
         if (this.last) {
            context.drawRectangle(
               Rectangle.builder()
                  .xywh(this.x - 0.6F, this.y - 0.75F, this.width + 1.3F, this.height + 1.35F)
                  .paint(MgfxPaint.builder().horizontalGradient(startColor, endColor))
                  .radius(0.0F, 0.0F, 7.0F, 7.0F)
            );
         } else {
            context.drawRectangle(
               Rectangle.builder()
                  .xywh(this.x - 0.6F, this.y - 0.75F, this.width + 1.3F, this.height + 0.22F)
                  .paint(MgfxPaint.builder().horizontalGradient(startColor, endColor))
            );
         }
      }

      ClickGUIModule module = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
      String drawName = module.lowerCaseProperty.getValue() ? this.lowerCaseName : this.name;
      float drawWidth = module.lowerCaseProperty.getValue() ? this.lowerCaseNameWidth : this.nameWidth;
      context.drawFont(
         Msdf.builder()
            .font(this.font.getFont())
            .text(drawName)
            .xy(
               (float)(this.x + 5.0F + (this.width / 2.0F - drawWidth / 2.0F - 5.0F) * (1.0 - this.nameAnimation.getValue())),
               this.y + this.height / 2.0F - this.font.getFont().lineHeight(8.0F) / 2.0F
            )
            .size(this.font.getSize())
            .color(ColorUtil.interpolate(Palette.DISABLED_MODULE.getRGB(), Palette.ENABLED_MODULE.getRGB(), this.toggleAnimation.getValue()))
      );
      if (this.nameAnimation.getValue() > 0.0) {
         float elementX = this.x + 1.0F;
         float elementY = this.y + this.height + 2.0F;
         float elementWidth = this.width - 2.0F;

         for (PropertyComponent<?> element : this.propertyComponents) {
            if (!element.getValue().isHidden()) {
               element.setBounds(elementX, elementY, elementWidth, element.getTotalHeight());
               element.render(context, mouseX, mouseY);
               elementY += element.getTotalHeight() + 1.0F;
            }
         }
      }
   }

   public float getExpansionProgress() {
      return (float)this.nameAnimation.getValue();
   }

   @Override
   public float getTotalHeight() {
      float totalHeight = 0.0F;
      if (this.nameAnimation.getValue() > 0.0) {
         boolean hasVisible = false;

         for (PropertyComponent<?> component : this.propertyComponents) {
            if (!component.getValue().isHidden()) {
               totalHeight += component.getTotalHeight() + 1.0F;
               hasVisible = true;
            }
         }

         if (hasVisible) {
            totalHeight = ++totalHeight + 2.0F;
         }
      }

      return this.height + (float)(totalHeight * Math.max(0.0, this.nameAnimation.getValue()));
   }

   @Override
   public void mouseClicked(class_11909 event) {
      if (this.isHovered(event.comp_4798(), event.comp_4799())) {
         switch (event.method_74245()) {
            case 0:
               this.module.toggle();
               SoundUtil.play(this.module.isEnabled() ? "enable" : "disable");
               break;
            case 1:
               if (!this.module.getPropertyList().isEmpty()) {
                  this.expanded = !this.expanded;
                  SoundUtil.play(this.expanded ? "disable" : "enable");
               }
         }
      } else if (this.expanded) {
         for (PropertyComponent<?> propertyComponent : this.propertyComponents) {
            if (!propertyComponent.getValue().isHidden()) {
               propertyComponent.mouseClicked(event);
            }
         }
      }
   }

   @Override
   public void mouseReleased(class_11909 event) {
      if (this.expanded) {
         for (PropertyComponent<?> propertyComponent : this.propertyComponents) {
            propertyComponent.mouseReleased(event);
         }
      }
   }

   @Generated
   public Module getModule() {
      return this.module;
   }
}
