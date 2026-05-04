package dev.dv4dclient.event;

import lombok.Getter;

@Getter
public class EventCancellable {
    private boolean cancelled;

    public void cancel() {
        cancelled = true;
    }
}
