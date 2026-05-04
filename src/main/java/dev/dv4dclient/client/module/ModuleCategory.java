package dev.dv4dclient.client.module;

import dev.dv4dclient.utility.interfaces.INameable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter @RequiredArgsConstructor
public enum ModuleCategory implements INameable {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    PLAYER("Player"),
    VISUAL("Visual"),
    MISC("Misc");

    private final String name;
}
