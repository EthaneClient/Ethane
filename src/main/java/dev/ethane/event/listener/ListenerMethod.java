package dev.ethane.event.listener;

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;
import dev.ethane.event.EventCancellable;
import dev.ethane.event.subscriber.IEventSubscriber;
import lombok.Generated;

public final class ListenerMethod {
   private final int priority;
   private final CallSite callSite;
   private final IEventSubscriber subscriber;
   private final MethodHandle dynamicInvoker;

   public ListenerMethod(int priority, CallSite callSite, IEventSubscriber subscriber) {
      this.priority = -priority;
      this.callSite = callSite;
      this.subscriber = subscriber;
      this.dynamicInvoker = callSite.dynamicInvoker();
   }

   public boolean invoke(Object event) {
      if (this.subscriber.isHandlingEvents()) {
         try {
            this.dynamicInvoker.invoke((Object)this.subscriber, (Object)event);
         } catch (Throwable var3) {
            var3.printStackTrace();
            throw new RuntimeException("Error invoking event", var3);
         }

         return event instanceof EventCancellable cancellable && cancellable.isCancelled();
      } else {
         return false;
      }
   }

   @Generated
   public int getPriority() {
      return this.priority;
   }

   @Generated
   public CallSite getCallSite() {
      return this.callSite;
   }

   @Generated
   public IEventSubscriber getSubscriber() {
      return this.subscriber;
   }
}
