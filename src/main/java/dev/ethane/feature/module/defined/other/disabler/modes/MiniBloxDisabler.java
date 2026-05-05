package dev.ethane.feature.module.defined.other.disabler.modes;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_8to1_9.packet.ServerboundPackets1_8;
import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.defined.other.disabler.DisablerModule;
import dev.ethane.feature.module.property.impl.mode.ModuleMode;

public class MiniBloxDisabler extends ModuleMode<DisablerModule> {
   public MiniBloxDisabler(DisablerModule module) {
      super(module);
   }

   @Subscribe
   private void onGameTick(PreGameTickEvent event) {
      if (this.mc.field_1724 != null) {
         ProtocolVersion version = ViaFabricPlus.getImpl().getTargetVersion();
         if (version.equalTo(ProtocolVersion.v1_8)) {
            PacketWrapper packet = PacketWrapper.create(ServerboundPackets1_8.PLAYER_INPUT, ViaFabricPlus.getImpl().getPlayNetworkUserConnection());
            packet.write(Types.FLOAT, this.mc.field_1724.field_3913.method_3128().field_1342);
            packet.write(Types.FLOAT, this.mc.field_1724.field_3913.method_3128().field_1343);
            byte b = 0;
            if (this.mc.field_1724.field_3913.field_54155.comp_3163()) {
               b = (byte)(b | 1);
            }

            if (this.mc.field_1724.field_3913.field_54155.comp_3164()) {
               b = (byte)(b | 2);
            }

            packet.write(Types.BYTE, b);
         }
      }
   }

   @Override
   public Enum<?> getValue() {
      return DisablerModule.Mode.MINI$BLOX;
   }
}
