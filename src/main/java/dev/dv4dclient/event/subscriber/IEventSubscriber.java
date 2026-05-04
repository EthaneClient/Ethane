package dev.dv4dclient.event.subscriber;

public interface IEventSubscriber {
    default boolean handleEvents() {
        return true;
    }
}
