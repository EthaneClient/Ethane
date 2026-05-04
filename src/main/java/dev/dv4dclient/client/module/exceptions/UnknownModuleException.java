package dev.dv4dclient.client.module.exceptions;

import lombok.Getter;

@Getter
public final class UnknownModuleException extends Exception {
    private final String id;

    public UnknownModuleException(final String id) {
        super(String.format("Module with the id %s could not be found.", id));

        this.id = id;
    }
}
