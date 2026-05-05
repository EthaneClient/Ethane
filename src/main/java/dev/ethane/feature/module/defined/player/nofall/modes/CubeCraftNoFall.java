package dev.ethane.feature.module.defined.player.nofall.modes;

import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.player.nofall.NoFallModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;
import dev.ethane.mixin.accessor.ServerboundPlayerMovePacketAccessor;
import net.minecraft.class_2828;
import net.minecraft.class_2350.class_2351;

public class CubeCraftNoFall extends ModuleMode<NoFallModule> {
   public CubeCraftNoFall(NoFallModule module) {
      super(module);
   }

   @Subscribe
   private void onSendPacket(SendPacketEvent event) {
      if (event.getPacket() instanceof class_2828 packet && this.mc.field_1724.field_6017 >= 2.5) {
         ((ServerboundPlayerMovePacketAccessor)packet).setY(packet.method_12268(0.0) - packet.method_12268(0.0) % 0.015625);
         ((ServerboundPlayerMovePacketAccessor)packet).setGround(true);
         this.mc.field_1724.method_5814(this.mc.field_1724.field_6014, this.mc.field_1724.field_6036, this.mc.field_1724.field_5969);
         this.mc
            .field_1724
            .method_18799(this.mc.field_1724.method_18798().method_38499(class_2351.field_11052, this.mc.field_1724.method_18798().field_1351 + 0.1));
         this.mc.field_1724.field_6017 = 0.0;
      }
   }

   @Override
   public Enum<?> getValue() {
      return NoFallModule.Mode.CUBE$CRAFT;
   }
}
