package dev.ethane.feature.module.defined.other;

import dev.ethane.feature.helper.impl.ServerObserver;
import dev.ethane.feature.helper.impl.notification.Notification;
import dev.ethane.feature.helper.impl.notification.NotificationHelper;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;

public class AntiCheatSnifferModule extends Module {
   public AntiCheatSnifferModule() {
      super("Anti Cheat Sniffer", "Attempts to guess the anticheat the server is using.", ModuleCategory.OTHER);
   }

   @Override
   protected void onEnable() {
      NotificationHelper.getInstance().queue(new Notification("Anti Cheat Sniffer", ServerObserver.get().guessAntiCheat(), 4000L));
      this.toggle();
   }
}
