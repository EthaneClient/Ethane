package dev.dv4dclient.event.impl.game;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
public final class SlotChangeEvent {
    private @Getter @Setter int slot;
}
