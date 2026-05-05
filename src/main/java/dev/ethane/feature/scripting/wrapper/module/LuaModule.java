package dev.ethane.feature.scripting.wrapper.module;

import java.util.HashMap;
import java.util.Map;
import dev.ethane.event.defined.combat.AttackEvent;
import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.defined.player.PlayerMovementTickEvent;
import dev.ethane.event.defined.render.Render2DEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.scripting.wrapper.Scripting;
import dev.ethane.feature.scripting.wrapper.event.LuaAttackEvent;
import dev.ethane.feature.scripting.wrapper.event.LuaMotionEvent;
import dev.ethane.feature.scripting.wrapper.event.LuaPacketEvent;
import dev.ethane.feature.scripting.wrapper.event.LuaRender2DEvent;
import dev.ethane.feature.scripting.wrapper.event.LuaTickEvent;
import org.luaj.vm2.LuaClosure;
import org.luaj.vm2.LuaValue;

@Scripting
public class LuaModule extends Module {
   private final Map<String, LuaClosure> eventHandlers = new HashMap<>();

   public LuaModule(String name, String description, String category) {
      super(name, description, ModuleCategory.valueOf(category.toUpperCase()));
   }

   @Override
   public void onEnable() {
      this.callEvent("enable", null);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.callEvent("disable", null);
      super.onDisable();
   }

   @Subscribe
   private void onRender2D(Render2DEvent event) {
      this.callEvent("render2D", event);
   }

   @Subscribe
   private void onTick(PreGameTickEvent event) {
      this.callEvent("tick", event);
   }

   @Subscribe
   private void onMotion(PlayerMovementTickEvent event) {
      this.callEvent("motion", event);
   }

   @Subscribe
   private void onPacketSend(SendPacketEvent event) {
      this.mc.execute(() -> this.callEvent("packet_send", event));
   }

   @Subscribe
   private void onPacketReceive(ReceivePacketEvent event) {
      this.mc.execute(() -> this.callEvent("packet_receive", event));
   }

   @Subscribe
   private void onAttack(AttackEvent event) {
      this.callEvent("attack", event);
   }

   public void event_callback(String eventName, LuaClosure function) {
      this.eventHandlers.put(eventName, function);
   }

   private void callEvent(String name, Object event) {
      LuaClosure function = this.eventHandlers.getOrDefault(name, null);
      if (function != null) {
         try {
            function.call(javaEventToLua(event));
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }
   }

   private static LuaValue javaEventToLua(Object event) {
      return (LuaValue)(switch (event) {
         case Render2DEvent render2DEvent -> new LuaRender2DEvent(render2DEvent);
         case PreGameTickEvent preGameTickEvent -> new LuaTickEvent(preGameTickEvent);
         case PlayerMovementTickEvent playerMovementTickEvent -> new LuaMotionEvent(playerMovementTickEvent);
         case SendPacketEvent sendPacketEvent -> new LuaPacketEvent(sendPacketEvent, sendPacketEvent.getPacket());
         case ReceivePacketEvent receivePacketEvent -> new LuaPacketEvent(receivePacketEvent, receivePacketEvent.getPacket());
         case AttackEvent attackEvent -> new LuaAttackEvent(attackEvent);
         case null, default -> LuaValue.NIL;
      });
   }
}
