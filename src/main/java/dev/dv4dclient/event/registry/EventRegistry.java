package dev.dv4dclient.event.registry;

import dev.dv4dclient.event.listener.ListenerMethod;
import dev.dv4dclient.event.subscriber.IEventSubscriber;
import dev.dv4dclient.event.subscriber.Subscribe;

import java.lang.invoke.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("all")
public final class EventRegistry {
    private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
    private final Map<Class<?>, List<ListenerMethod>> listenerMap = new ConcurrentHashMap<>();

    public void subscribe(final Object subscriber) {
        Class<?> current = subscriber.getClass();
        while (current != null && current != Object.class) {
            registerMethods(subscriber, current);
            current = current.getSuperclass();
        }
        sortSubscribers();
    }

    private void registerMethods(final Object instance, final Class<?> clazz) {
        if (!(instance instanceof IEventSubscriber subscriber)) return;

        Arrays.stream(clazz.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(Subscribe.class))
                .filter(method -> !Modifier.isStatic(method.getModifiers()))
                .filter(method -> method.getParameterCount() == 1)
                .forEach(method -> {
                    try {
                        final Subscribe annotation = method.getDeclaredAnnotation(Subscribe.class);
                        final Class<?> eventType = method.getParameterTypes()[0];
                        final MethodType type = MethodType.methodType(void.class, eventType);
                        final MethodHandles.Lookup lookup = Modifier.isPrivate(method.getModifiers())
                                ? MethodHandles.privateLookupIn(clazz, LOOKUP)
                                : LOOKUP;

                        final MethodHandle handle = lookup.findVirtual(clazz, method.getName(), type);
                        final ListenerMethod listenerMethod = new ListenerMethod(annotation.priority(), new ConstantCallSite(handle), subscriber);

                        listenerMap.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(listenerMethod);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to register event listener: " + method.getName(), e);
                    }
                });
    }

    private void sortSubscribers() {
        listenerMap.values().forEach(list -> list.sort(Comparator.comparingInt(ListenerMethod::getPriority)));
    }

    public void call(final Object event) {
        final List<ListenerMethod> listeners = listenerMap.get(event.getClass());
        if (listeners == null) return;

        for (final ListenerMethod listener : listeners) {
            if (listener.invoke(event)) break;
        }
    }
}
