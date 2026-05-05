package dev.ethane.mixin.accessor;

import net.minecraft.class_1268;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1309.class})
public interface LivingEntityAccessor {
   @Accessor("field_6252")
   void setSwinging(boolean var1);

   @Accessor("field_6279")
   void setSwingTime(int var1);

   @Accessor("field_6266")
   void setSwingingHand(class_1268 var1);
}
