package dev.ethane.feature.module.defined.render;

import dev.ethane.Ethane;
import dev.ethane.click.dropdown.DropdownClickGUI;
import dev.ethane.event.defined.render.RenderBloomEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.binding.type.InputType;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import lombok.Generated;

public class ClickGUIModule extends Module {
   public final Property<ClickGUIModule.Sorting> sortingProperty = new EnumProperty<>("Sorting", ClickGUIModule.Sorting.LENGTH);
   public final Property<Boolean> lowerCaseProperty = new BooleanProperty("Lower Case", false);
   public DropdownClickGUI dropdownClickGUI;
   public static boolean drawingBloom;

   public ClickGUIModule() {
      super("Click GUI", "Hi", ModuleCategory.RENDER);
      this.addProperties(new Property[]{this.sortingProperty, this.lowerCaseProperty});
      Ethane.getInstance().getBindRepository().getBindingService().register(344, this, InputType.KEYBOARD);
   }

   @Override
   protected void onEnable() {
      if (this.mc.field_1724 != null) {
         this.mc.execute(() -> {
            if (this.dropdownClickGUI == null) {
               this.dropdownClickGUI = new DropdownClickGUI();
            }

            this.mc.method_1507(this.dropdownClickGUI);
         });
      }
   }

   @Override
   protected void onDisable() {
      if (this.dropdownClickGUI != null) {
         if (this.mc.field_1755 == this.dropdownClickGUI) {
            this.dropdownClickGUI.exit();
         } else {
            this.mc.method_1507(null);
         }
      }
   }

   @Subscribe
   private void onRenderBloom(RenderBloomEvent event) {
      if (this.mc.field_1755 == this.dropdownClickGUI) {
         drawingBloom = true;
         this.dropdownClickGUI.method_25394(event.getGraphics(), 0, 0, event.getDelta());
         drawingBloom = false;
      }
   }

   public static enum Sorting {
      LENGTH("Length"),
      ALPHABETICAL("Alphabetical");

      private final String name;

      @Override
      public String toString() {
         return this.name;
      }

      @Generated
      private Sorting(final String name) {
         this.name = name;
      }
   }
}
