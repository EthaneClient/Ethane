package dev.dv4dclient.event.impl.game;

import dev.dv4dclient.event.EventCancellable;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public final class SlowdownEvent extends EventCancellable {
    private float slowdown;

    public SlowdownEvent(final float slowdown) {
        this.slowdown = slowdown;
    }

}
