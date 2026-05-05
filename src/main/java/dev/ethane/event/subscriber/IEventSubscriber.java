package dev.ethane.event.subscriber;

public interface IEventSubscriber {
   default boolean isHandlingEvents() {
      return true;
   }
}
