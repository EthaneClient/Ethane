package dev.dv4dclient.client.module.repository;

import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.exceptions.UnknownModuleException;
import com.google.common.collect.ClassToInstanceMap;
import com.google.common.collect.ImmutableClassToInstanceMap;
import com.google.common.collect.ImmutableMap;
import lombok.NoArgsConstructor;
import dev.dv4dclient.client.module.Module;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

public final class ModuleRepository {
    private final ClassToInstanceMap<Module> classMap;
    private final ImmutableMap<String, Module> idMap;

    private ModuleRepository(final ClassToInstanceMap<Module> classMap, final ImmutableMap<String, Module> idMap) {
        this.classMap = classMap;
        this.idMap = idMap;
    }

    public Collection<Module> getModules() {
        return classMap.values();
    }

    public <T extends Module> T getModule(final Class<T> clazz) {
        return classMap.getInstance(clazz);
    }

    public Module getModule(final String identifier) throws UnknownModuleException {
        final Module module = idMap.get(identifier);
        if (module == null) throw new UnknownModuleException(identifier);
        return module;
    }

    public Collection<Module> getModulesInCategory(final ModuleCategory category) {
        return classMap.values().stream()
                .filter(module -> Objects.equals(module.getCategory(), category))
                .toList();
    }

    public static ModuleRepository with(final Module... modules) {
        final var builder = builder();
        java.util.Arrays.stream(modules).forEach(builder::register);
        return builder.build();
    }

    public static Builder builder() {
        return new Builder();
    }

    @NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
    public static class Builder {
        private final ImmutableClassToInstanceMap.Builder<Module> classes = ImmutableClassToInstanceMap.builder();
        private final ImmutableMap.Builder<String, Module> identifiers = ImmutableMap.builder();

        @SuppressWarnings("unchecked")
        public Builder register(final Module module) {
            classes.put((Class<Module>) module.getClass(), module);
            identifiers.put(module.getId(), module);
            return this;
        }

        public ModuleRepository build() {
            return new ModuleRepository(classes.build(), identifiers.build());
        }
    }
}
