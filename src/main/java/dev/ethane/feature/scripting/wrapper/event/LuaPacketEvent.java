package dev.ethane.feature.scripting.wrapper.event;

import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.Set;
import dev.ethane.event.EventCancellable;
import dev.ethane.feature.scripting.wrapper.impl.DynamicLuaWrapper;
import net.minecraft.class_10182;
import net.minecraft.class_10185;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2568;
import net.minecraft.class_2596;
import net.minecraft.class_2604;
import net.minecraft.class_2708;
import net.minecraft.class_2709;
import net.minecraft.class_2716;
import net.minecraft.class_2743;
import net.minecraft.class_2797;
import net.minecraft.class_2828;
import net.minecraft.class_2851;
import net.minecraft.class_7438;
import net.minecraft.class_7439;
import net.minecraft.class_7827;
import net.minecraft.class_2568.class_10611;
import net.minecraft.class_2568.class_10612;
import net.minecraft.class_2568.class_10613;
import net.minecraft.class_2568.class_5248;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.ZeroArgFunction;

public class LuaPacketEvent extends DynamicLuaWrapper {
   public LuaPacketEvent(EventCancellable event, class_2596<?> packet) {
      this.register("packet_name", () -> LuaValue.valueOf(packet.getClass().getSimpleName()));
      this.register("packet_type", () -> LuaValue.valueOf(packet.method_65080().comp_2231().toString()));
      if (packet instanceof class_2743 p) {
         this.register("id", () -> LuaValue.valueOf(p.method_11818()));
         this.register("motion_x", () -> LuaValue.valueOf(p.method_73085().field_1352));
         this.register("motion_y", () -> LuaValue.valueOf(p.method_73085().field_1351));
         this.register("motion_z", () -> LuaValue.valueOf(p.method_73085().field_1350));
      } else if (packet instanceof class_2828 p) {
         this.register("x", () -> LuaValue.valueOf(p.method_12269(0.0)));
         this.register("y", () -> LuaValue.valueOf(p.method_12268(0.0)));
         this.register("z", () -> LuaValue.valueOf(p.method_12274(0.0)));
         this.register("yaw", () -> LuaValue.valueOf(p.method_12271(0.0F)));
         this.register("pitch", () -> LuaValue.valueOf(p.method_12270(0.0F)));
         this.register("on_ground", () -> LuaValue.valueOf(p.method_12273()));
      } else if (packet instanceof class_2797 p) {
         this.register("message", () -> LuaValue.valueOf(p.comp_945()));
      } else if (packet instanceof class_7439 p) {
         this.register("content", () -> LuaValue.valueOf(p.comp_763().getString()));
         this.register("hover_texts", () -> {
            LuaTable table = new LuaTable();
            this.collectHoverTexts(p.comp_763(), table);
            return table;
         });
      } else if (packet instanceof class_7438 p) {
         this.register("content", () -> {
            class_2561 c = p.comp_1103();
            if (c == null) {
               c = class_2561.method_43470(p.comp_1102().comp_1090());
            }

            return LuaValue.valueOf(c.getString());
         });
         this.register("hover_texts", () -> {
            LuaTable table = new LuaTable();
            class_2561 c = p.comp_1103();
            if (c != null) {
               this.collectHoverTexts(c, table);
            }

            return table;
         });
      } else if (packet instanceof class_7827 p) {
         this.register("content", () -> LuaValue.valueOf(p.comp_1097().getString()));
         this.register("hover_texts", () -> {
            LuaTable table = new LuaTable();
            this.collectHoverTexts(p.comp_1097(), table);
            return table;
         });
      } else if (packet instanceof class_2604 p) {
         this.register("id", () -> LuaValue.valueOf(p.method_11167()));
         this.register("uuid", () -> LuaValue.valueOf(p.method_11164().toString()));
         this.register("x", () -> LuaValue.valueOf(p.method_11175()));
         this.register("y", () -> LuaValue.valueOf(p.method_11174()));
         this.register("z", () -> LuaValue.valueOf(p.method_11176()));
         this.register("yaw", () -> LuaValue.valueOf(p.method_11168()));
         this.register("pitch", () -> LuaValue.valueOf(p.method_11171()));
      } else if (packet instanceof class_2851 var10) {
         class_2851 var10000 = var10;

         try {
            var25 = var10000.comp_3139();
         } catch (Throwable var21) {
            throw new MatchException(var21.toString(), var21);
         }

         class_10185 var17 = var25;
         class_10185 input = var17;
         this.register("forward", () -> LuaValue.valueOf(input.comp_3159()));
         this.register("backward", () -> LuaValue.valueOf(input.comp_3160()));
         this.register("left", () -> LuaValue.valueOf(input.comp_3161()));
         this.register("right", () -> LuaValue.valueOf(input.comp_3162()));
         this.register("jump", () -> LuaValue.valueOf(input.comp_3163()));
         this.register("shift", () -> LuaValue.valueOf(input.comp_3164()));
      } else if (packet instanceof class_2716 p) {
         this.register("ids", () -> {
            LuaTable ids = new LuaTable();
            int i = 1;
            IntListIterator var3x = p.method_36548().iterator();

            while (var3x.hasNext()) {
               int idx = (Integer)var3x.next();
               ids.set(i++, LuaValue.valueOf(idx));
            }

            return ids;
         });
      } else if (packet instanceof class_2708 var13) {
         class_2708 var26 = var13;

         try {
            var27 = var26.comp_3133();
         } catch (Throwable var20) {
            throw new MatchException(var20.toString(), var20);
         }

         int var22 = var27;
         int id = var22;
         var26 = var13;

         try {
            var29 = var26.comp_3228();
         } catch (Throwable var19) {
            throw new MatchException(var19.toString(), var19);
         }

         class_10182 var23 = var29;
         var26 = var13;

         try {
            var31 = var26.comp_3229();
         } catch (Throwable var18) {
            throw new MatchException(var18.toString(), var18);
         }

         Set var24 = var31;
         this.register("id", () -> LuaValue.valueOf(id));
         this.register("x", () -> LuaValue.valueOf(var23.comp_3148().field_1352));
         this.register("y", () -> LuaValue.valueOf(var23.comp_3148().field_1351));
         this.register("z", () -> LuaValue.valueOf(var23.comp_3148().field_1350));
         this.register("delta_x", () -> LuaValue.valueOf(var23.comp_3149().field_1352));
         this.register("delta_y", () -> LuaValue.valueOf(var23.comp_3149().field_1351));
         this.register("delta_z", () -> LuaValue.valueOf(var23.comp_3149().field_1350));
         this.register("yaw", () -> LuaValue.valueOf(var23.comp_3150()));
         this.register("pitch", () -> LuaValue.valueOf(var23.comp_3151()));
         this.register("relatives", () -> {
            LuaTable relatives = new LuaTable();
            int i = 1;

            for (class_2709 relative : var24) {
               relatives.set(i++, LuaValue.valueOf(relative.name()));
            }

            return relatives;
         });
      }

      this.registerMethod("cancel", new ZeroArgFunction() {
         public LuaValue call() {
            event.setCancelled();
            return LuaValue.NIL;
         }
      });
   }

   private void collectHoverTexts(class_2561 component, LuaTable table) {
      class_2568 hoverEvent = component.method_10866().method_10969();
      if (hoverEvent instanceof class_10613 var4) {
         class_10613 var10000 = var4;

         try {
            var19 = var10000.comp_3510();
         } catch (Throwable var14) {
            throw new MatchException(var14.toString(), var14);
         }

         class_2561 var10 = var19;
         table.set(table.length() + 1, LuaValue.valueOf(var10.getString()));
      } else if (hoverEvent instanceof class_10611 var6) {
         class_10611 var20 = var6;

         try {
            var21 = var20.comp_3508();
         } catch (Throwable var13) {
            throw new MatchException(var13.toString(), var13);
         }

         class_5248 var16 = var21;

         for (class_2561 line : var16.method_27682()) {
            table.set(table.length() + 1, LuaValue.valueOf(line.getString()));
         }
      } else if (hoverEvent instanceof class_10612 var8) {
         class_10612 var22 = var8;

         try {
            var23 = var22.comp_3509();
         } catch (Throwable var12) {
            throw new MatchException(var12.toString(), var12);
         }

         class_1799 var18 = var23;
         table.set(table.length() + 1, LuaValue.valueOf(var18.method_7964().getString()));
      }

      for (class_2561 sibling : component.method_10855()) {
         this.collectHoverTexts(sibling, table);
      }
   }
}
