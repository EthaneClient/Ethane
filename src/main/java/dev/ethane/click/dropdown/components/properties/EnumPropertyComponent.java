package dev.ethane.click.dropdown.components.properties;

import dev.aether.builders.Msdf;
import dev.aether.font.MgfxFont;
import dev.aether.font.MgfxFontRepository;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.dropdown.components.ModuleComponent;
import dev.ethane.click.framework.Component;
import dev.ethane.click.framework.Palette;
import dev.ethane.click.framework.PropertyComponent;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.utils.misc.SoundUtil;
import dev.ethane.utils.render.ColorUtil;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import net.minecraft.class_11909;

public class EnumPropertyComponent extends PropertyComponent<EnumProperty<?>> {
   private final Animation animation = new Animation(Easing.DECELERATE, 250L);
   private int click;
   private final String name;
   private final String lowerCaseName;
   private final String[] enumNames;
   private final float[] enumWidths;
   private final MgfxFont font;

   public EnumPropertyComponent(Component parent, EnumProperty<?> value) {
      super(value);
      this.parent = parent;
      this.name = value.getName();
      this.lowerCaseName = value.getName().toLowerCase();
      Object[] values = value.enumValues();
      this.enumNames = new String[values.length];
      this.enumWidths = new float[values.length];
      this.font = MgfxFontRepository.fetch("product_sans_bold", 6.5F);

      for (int i = 0; i < values.length; i++) {
         this.enumNames[i] = values[i].toString();
         this.enumWidths[i] = this.font.getFont().width(this.enumNames[i], 6.5F);
      }
   }

   @Override
   public void render(MgfxContext context, int mouseX, int mouseY) {
      ClickGUIModule guiModule = Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
      float expansion = 1.0F;
      if (this.parent instanceof ModuleComponent moduleComponent) {
         expansion = moduleComponent.getExpansionProgress();
      }

      this.animation.process(11 * this.getValue().getCurrentEnumIndex());
      float guiScale = context.getScale();
      context.push();
      context.translate(this.x * guiScale, (this.parent.y + this.parent.height) * guiScale);
      context.scale(expansion);
      context.translate(-this.x * guiScale, -(this.parent.y + this.parent.height) * guiScale);
      context.drawFont(
         Msdf.builder()
            .font(this.font.getFont())
            .text(guiModule.lowerCaseProperty.getValue() ? this.lowerCaseName : this.name)
            .xy(this.x + 2.5F, this.y + 1.5F)
            .size(this.font.getSize())
            .color(ColorUtil.applyOpacity(-1, expansion))
      );
      context.pop();
      context.push();
      context.translate((this.x + this.width) * guiScale, (this.parent.y + this.parent.height) * guiScale);
      context.scale(expansion);
      context.translate(-(this.x + this.width) * guiScale, -(this.parent.y + this.parent.height) * guiScale);
      context.startScissor(this.x, this.y, this.width, this.height);

      for (int i = 0; i < this.enumNames.length; i++) {
         context.drawFont(
            Msdf.builder()
               .font(this.font.getFont())
               .text(this.enumNames[i])
               .xy(this.x + this.width - this.enumWidths[i] - 2.5F, (float)(this.y + 1.5F + i * 11 - this.animation.getValue()))
               .size(this.font.getSize())
               .color(ColorUtil.applyOpacity(Palette.PROPERTY_KNOB_DISABLED_COLOR, expansion))
         );
      }

      context.endScissor();
      context.pop();
   }

   @Override
   public void mouseClicked(class_11909 event) {
      try {
         if (this.isHovered(event.comp_4798(), event.comp_4799()) && (event.method_74245() == 0 || event.method_74245() == 1)) {
            if (event.method_74245() == 0) {
               this.getValue().increment();
            } else {
               this.getValue().decrement();
            }

            SoundUtil.play(this.click++ % 2 == 0 ? "enable" : "disable");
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
