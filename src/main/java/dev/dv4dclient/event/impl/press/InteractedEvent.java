package dev.dv4dclient.event.impl.press;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Getter
class InteractedEvent {
    private final int interactionCode;
}
