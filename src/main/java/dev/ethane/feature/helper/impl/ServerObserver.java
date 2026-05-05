package dev.ethane.feature.helper.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import dev.ethane.event.EventDispatcher;
import dev.ethane.event.defined.network.ReceivePacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.helper.IHelper;
import net.minecraft.class_2678;
import net.minecraft.class_6373;

public final class ServerObserver implements IHelper {
   private final List<Integer> transactions = new CopyOnWriteArrayList<>();
   private boolean sniffTransactions;
   private static ServerObserver instance;

   private ServerObserver() {
   }

   @Subscribe
   private void onPacketReceive(ReceivePacketEvent event) {
      switch (event.getPacket()) {
         case class_6373 ping:
            if (this.sniffTransactions) {
               this.transactions.add(ping.method_36950());
               if (this.transactions.size() >= 5) {
                  this.sniffTransactions = false;
               }
            }
            break;
         case class_2678 ignored:
            this.transactions.clear();
            this.sniffTransactions = true;
            break;
         default:
      }
   }

   public String guessAntiCheat() {
      if (this.transactions.size() < 5) {
         return "Failed (too few samples)";
      } else {
         List<Integer> diffs = new ArrayList<>();

         for (int i = 0; i < this.transactions.size() - 1; i++) {
            diffs.add(this.transactions.get(i + 1) - this.transactions.get(i));
         }

         int first = this.transactions.getFirst();
         boolean allDiffsEqual = true;
         if (!diffs.isEmpty()) {
            int firstDiff = diffs.getFirst();

            for (Integer diff : diffs) {
               if (!Objects.equals(diff, firstDiff)) {
                  allDiffsEqual = false;
                  break;
               }
            }

            if (allDiffsEqual) {
               int constantDiff = diffs.getFirst();
               if (constantDiff == 1) {
                  if (first >= -23772 && first <= -23762) {
                     return "Vulcan";
                  }

                  if ((first < 95 || first > 105) && (first < -20005 || first > -19995)) {
                     if (first >= -32773 && first <= -32762) {
                        return "Grizzly";
                     }

                     return "Verus";
                  }

                  return "Matrix";
               }

               if (constantDiff == -1) {
                  if (first >= -8287 && first <= -8280) {
                     return "Errata";
                  }

                  if (first < -3000) {
                     return "Intave";
                  }

                  if (first >= -5 && first <= 0) {
                     return "Grim";
                  }

                  if (first >= -3000 && first <= -2995) {
                     return "Karhu";
                  }

                  return "Polar";
               }

               return "Failed";
            }
         }

         boolean verusStart = this.transactions.get(0).equals(this.transactions.get(1));
         boolean verusRest = true;

         for (int i = 2; i < this.transactions.size() - 1; i++) {
            if (this.transactions.get(i + 1) - this.transactions.get(i) != 1) {
               verusRest = false;
               break;
            }
         }

         if (verusStart && verusRest) {
            return "Verus";
         } else {
            if (diffs.size() >= 2) {
               boolean polarStart = diffs.get(0) >= 100 && diffs.get(1) == -1;
               boolean polarRest = true;

               for (int ix = 2; ix < diffs.size(); ix++) {
                  if (diffs.get(ix) != -1) {
                     polarRest = false;
                     break;
                  }
               }

               if (polarStart && polarRest) {
                  return "Polar";
               }
            }

            if (first < -3000 && this.transactions.contains(0)) {
               return "Intave";
            } else {
               if (this.transactions.size() >= 3) {
                  boolean vulcanStart = this.transactions.get(0) == -30767 && this.transactions.get(1) == -30766 && this.transactions.get(2) == -25767;
                  boolean vulcanRest = true;

                  for (int ixx = 3; ixx < this.transactions.size() - 1; ixx++) {
                     if (this.transactions.get(ixx + 1) - this.transactions.get(ixx) != 1) {
                        vulcanRest = false;
                        break;
                     }
                  }

                  if (vulcanStart && vulcanRest) {
                     return "Old Vulcan";
                  }
               }

               return "Unknown";
            }
         }
      }
   }

   public static ServerObserver get() {
      return instance;
   }

   public static void setInstance() {
      instance = new ServerObserver();
      EventDispatcher.subscribe(instance);
   }
}
