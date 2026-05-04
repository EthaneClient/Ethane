package dev.dv4dclient.utility.render.openGL;

import lombok.experimental.UtilityClass;

import java.util.LinkedList;
import java.util.Queue;

@UtilityClass
public final class MinecraftRenderer {
    private final Queue<Runnable> RENDER_QUEUE = new LinkedList<>();

    public void addToQueue(final Runnable runnable) {
        RENDER_QUEUE.add(runnable);
    }

    public void render() {
        while (!RENDER_QUEUE.isEmpty()) {
            RENDER_QUEUE.poll().run();
        }
    }
}
