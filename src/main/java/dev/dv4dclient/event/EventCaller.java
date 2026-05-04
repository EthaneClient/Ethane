package dev.dv4dclient.event;

import dev.dv4dclient.event.registry.EventRegistry;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public final class EventCaller {
    private static final EventRegistry EVENT_REGISTRY = new EventRegistry();

    public static void subscribe(final Object subscriber) {
        EVENT_REGISTRY.subscribe(subscriber);
    }

    public static void call(final Object event) {
        EVENT_REGISTRY.call(event);
    }
}
