package dev.dv4dclient.event.listener;

import dev.dv4dclient.event.EventCancellable;
import dev.dv4dclient.event.subscriber.IEventSubscriber;
import lombok.Getter;

import java.lang.invoke.CallSite;
import java.lang.invoke.MethodHandle;

public final class ListenerMethod {
    @Getter
    private final int priority;
    private @Getter final CallSite callSite;
    private final IEventSubscriber subscriber;
    private final MethodHandle dynamicInvoker;

    public ListenerMethod(final int priority, final CallSite callSite, final IEventSubscriber subscriber) {
        this.priority = -priority;
        this.callSite = callSite;
        this.subscriber = subscriber;
        this.dynamicInvoker = callSite.dynamicInvoker();
    }

    @SuppressWarnings("all")
    public boolean invoke(Object event) {
        if (subscriber.handleEvents()) {
            try {
                dynamicInvoker.invoke((Object) subscriber, event);
            } catch (Throwable throwable) {
                throwable.printStackTrace();
                throw new RuntimeException("Error invoking event", throwable);
            }
            return event instanceof EventCancellable cancellable && cancellable.isCancelled();
        }

        return false;
    }
}