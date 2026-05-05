package dev.aether;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class MgfxQueueRenderer {
   private static final Queue<Runnable> callbackQueue = new ConcurrentLinkedQueue<>();

   public static void request(Runnable callback) {
      if (callback != null) {
         callbackQueue.offer(callback);
      }
   }

   public static void flush() {
      if (!callbackQueue.isEmpty()) {
         try {
            Runnable[] callbackArray = callbackQueue.toArray(new Runnable[0]);
            callbackQueue.clear();

            for (Runnable callback : callbackArray) {
               try {
                  callback.run();
               } catch (Exception var6) {
                  var6.printStackTrace();
               }
            }
         } catch (Throwable var7) {
            var7.printStackTrace();
         }
      }
   }
}
