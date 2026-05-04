package dev.dv4dclient.client.module.binding.repository;

import dev.dv4dclient.client.module.binding.BindingService;
import dev.dv4dclient.client.module.binding.type.InputType;
import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.impl.press.KeyPressEvent;
import dev.dv4dclient.event.subscriber.IEventSubscriber;
import dev.dv4dclient.event.subscriber.Subscribe;
import lombok.Getter;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;

public class BindingRepository implements IEventSubscriber {
    private @Getter final Map<String, Integer> namedBindingMap = new HashMap<>();
    private @Getter final BindingService bindingService = new BindingService();

    @SuppressWarnings("all")
    public BindingRepository() {
        Arrays.stream(GLFW.class.getDeclaredFields())
                .filter(f -> f.getName().startsWith(GLFW_KEY_PREFIX))
                .forEach(f -> {
                    try {
                        namedBindingMap.put(f.getName().substring(GLFW_KEY_PREFIX.length()), f.getInt(null));
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                });
        IntStream.range(0, 10).forEach(i -> namedBindingMap.put("MOUSE_" + i, i));

        namedBindingMap.put("CLEAR", -1);

        EventCaller.subscribe(this);
    }

    @Subscribe
    public void onKeyPress(final KeyPressEvent event) {
        bindingService.dispatch(event.getInteractionCode(), InputType.KEYBOARD);
    }

    public static final String GLFW_KEY_PREFIX = "GLFW_KEY_";
}
