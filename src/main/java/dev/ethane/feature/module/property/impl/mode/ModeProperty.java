package dev.ethane.feature.module.property.impl.mode;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.property.Property;
import lombok.Generated;

public class ModeProperty<T extends Enum<T>> extends Property<T> {
   private final T[] values;
   private Module module;

   public ModeProperty(String name, T value) {
      super(name);
      this.setValue(value);
      this.values = this.getEnumConstants();
   }

   public ModeProperty(String name, T value, T[] values) {
      super(name);
      this.setValue(value);
      this.values = values;
   }

   public ModeProperty(String name, Module module, T value, T[] values) {
      super(name);
      this.setValue(value);
      this.values = values;
      this.module = module;
      module.setModeProperty(this);
   }

   public ModeProperty(String name, ModuleMode<?> parent, T value) {
      super(name, parent);
      this.setValue(value);
      this.values = this.getEnumConstants();
   }

   public ModeProperty(String name, Module module, T value) {
      super(name);
      this.setValue(value);
      this.values = this.getEnumConstants();
      this.module = module;
      module.setModeProperty(this);
   }

   private T[] getEnumConstants() {
      return (T[])this.getValue().getClass().getEnumConstants();
   }

   public void setModule(Module module) {
      this.module = module;
   }

   public void setValueOrdinal(int value) {
      if (this.module != null && this.module.isEnabled()) {
         this.module.getModuleModeList().forEach(ModuleMode::onDisable);
      }

      this.setValue(this.values[value]);
      if (this.module != null) {
         for (ModuleMode<?> mode : this.module.getModuleModeList()) {
            if (mode.getValue().ordinal() == value && this.module.isEnabled()) {
               mode.onEnable();
               break;
            }
         }
      }
   }

   public void cycle(boolean forwards) {
      int currentIndex = this.getValue().ordinal();
      int nextIndex = (currentIndex + (forwards ? 1 : this.values.length - 1)) % this.values.length;
      this.setValueOrdinal(nextIndex);
   }

   public boolean is(T value) {
      return this.getValue() == value;
   }

   @Override
   public void applyValue(Object propertyValue) {
      if (propertyValue instanceof String valueString) {
         for (T possibleValue : this.values) {
            if (possibleValue.name().equals(valueString)) {
               this.setValueOrdinal(possibleValue.ordinal());
               break;
            }
         }
      }
   }

   @Generated
   public T[] getValues() {
      return this.values;
   }
}
