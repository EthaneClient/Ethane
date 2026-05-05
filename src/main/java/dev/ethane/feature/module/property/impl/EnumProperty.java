package dev.ethane.feature.module.property.impl;

import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;

public class EnumProperty<T> extends Property<T> {
   private final T[] values;

   public EnumProperty(String name, T value) {
      super(name);
      this.setValue(value);
      this.values = (T[])value.getClass().getEnumConstants();
   }

   public EnumProperty(String name, T value, T[] values) {
      super(name);
      this.setValue(value);
      this.values = values;
   }

   public EnumProperty(String name, ModuleMode<?> parent, T value) {
      super(name, parent);
      this.setValue(value);
      this.values = (T[])value.getClass().getEnumConstants();
   }

   public void increment() {
      int index = this.getCurrentEnumIndex();
      int nextIndex = (index + 1) % this.values.length;
      this.setValue(this.values[nextIndex]);
   }

   public void decrement() {
      int index = this.getCurrentEnumIndex();
      int prevIndex = (index - 1 + this.values.length) % this.values.length;
      this.setValue(this.values[prevIndex]);
   }

   public T[] enumValues() {
      return this.values;
   }

   public int getCurrentEnumIndex() {
      T currentValue = this.getValue();

      for (int i = 0; i < this.values.length; i++) {
         if (this.values[i].equals(currentValue)) {
            return i;
         }
      }

      return -1;
   }

   @Override
   public void applyValue(Object propertyValue) {
      if (propertyValue instanceof String strVal) {
         for (T val : this.values) {
            String name = val instanceof Enum<?> e ? e.name() : String.valueOf(val);
            if (name.equalsIgnoreCase(strVal)) {
               this.setValue(val);
               return;
            }
         }
      }
   }
}
