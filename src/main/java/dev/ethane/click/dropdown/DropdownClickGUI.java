package dev.ethane.click.dropdown;

import java.util.ArrayList;
import java.util.List;
import dev.aether.MgfxQueueRenderer;
import dev.aether.shader.MgfxContext;
import dev.ethane.Ethane;
import dev.ethane.click.dropdown.components.CategoryComponent;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.utils.misc.Stopwatch;
import dev.ethane.utils.render.animation.Animation;
import dev.ethane.utils.render.animation.Easing;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.jspecify.annotations.NonNull;

public class DropdownClickGUI extends class_437 {
   public final List<CategoryComponent> categories = new ArrayList<>();
   private final Stopwatch stopwatch = new Stopwatch();
   private boolean closing;
   private boolean initialized;
   private static String pendingTooltip;
   private static float pendingX;
   private static float pendingY;
   private String activeTooltip;
   private float activeX;
   private float activeY;
   private final Animation tooltipAnimation = new Animation(Easing.LINEAR, 200L);

   public DropdownClickGUI() {
      super(class_2561.method_43473());
   }

   protected void method_25426() {
      this.initialized = true;
      this.activeTooltip = null;
      this.closing = false;
      this.categories.clear();
      float inset = 10.0F;
      float categoryWidth = 90.0F;
      float categoryHeight = 17.0F;
      float totalWidth = ModuleCategory.values().length * 100.0F - 10.0F;
      int i = 0;

      for (ModuleCategory type : ModuleCategory.values()) {
         CategoryComponent element = new CategoryComponent(type);
         float categoryX = this.field_22789 / 2.0F - totalWidth / 2.0F + i * 100.0F;
         element.index = i;
         element.setBounds(categoryX, 60.0F, 90.0F, 17.0F);
         this.categories.add(element);
         i++;
      }

      this.stopwatch.reset();
   }

   public void exit() {
      if (!this.closing) {
         this.closing = true;
         this.stopwatch.reset();
      }
   }

   public void method_25420(@NonNull class_332 guiGraphics, int i, int j, float f) {
   }

   public void method_25394(@NonNull class_332 guiGraphics, int mouseX, int mouseY, float delta) {
      // Some environments/mappings can fail to call the screen init hook; ensure we build components once.
      if (!this.initialized || this.categories.isEmpty()) {
         this.method_25426();
      }

      if (!ClickGUIModule.drawingBloom) {
         pendingTooltip = null;
      }

      MgfxQueueRenderer.request(() -> this.renderInternal(mouseX, mouseY));
   }

   private void renderInternal(int mouseX, int mouseY) {
      boolean allFinished = true;
      MgfxContext context = Ethane.getInstance().getRenderer().getContext();

      for (int i = 0; i < this.categories.size(); i++) {
         CategoryComponent element = this.categories.get(i);
         if (this.closing) {
            element.animation.setEasing(Easing.IN_BACK);
            element.animation.setDuration(250L);
            if (this.stopwatch.elapsed(i * 50L)) {
               element.animation.process(0.0);
            } else {
               allFinished = false;
            }

            if (!element.animation.isFinished() || element.animation.getValue() > 0.0) {
               allFinished = false;
            }
         } else {
            element.animation.setEasing(Easing.OUT_QUART);
            element.animation.setDuration(500L);
            if (this.stopwatch.elapsed(i * 50L)) {
               element.animation.process(1.0);
            }

            allFinished = false;
         }

         float scale = (float)element.animation.getValue();
         if (!(scale <= 0.0F)) {
            context.push();
            context.translate(this.field_22789 / 2.0F * context.getScale(), this.field_22790 / 2.0F * context.getScale());
            context.scale(scale);
            context.translate(-(this.field_22789 / 2.0F * context.getScale()), -(this.field_22790 / 2.0F * context.getScale()));
            element.render(context, mouseX, mouseY);
            context.pop();
         }
      }

      if (this.closing && allFinished) {
         this.field_22787.method_1507(null);
         Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class).setEnabled(false);
      }
   }

   public static void requestTooltip(String text, float x, float y) {
      pendingTooltip = text;
      pendingX = x;
      pendingY = y;
   }

   public boolean method_25404(class_11908 event) {
      if (event.comp_4795() == 256 && !this.closing) {
         this.closing = true;
         this.stopwatch.reset();
         return true;
      } else {
         if (event.comp_4795() == 256) {
            Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class).setEnabled(false);
         }

         return super.method_25404(event);
      }
   }

   public boolean method_25421() {
      return false;
   }

   public boolean method_25402(@NonNull class_11909 event, boolean bl) {
      for (CategoryComponent element : this.categories) {
         element.mouseClicked(event);
      }

      return super.method_25402(event, bl);
   }

   public boolean method_25406(@NonNull class_11909 event) {
      for (CategoryComponent element : this.categories) {
         element.mouseReleased(event);
      }

      return super.method_25406(event);
   }
}
