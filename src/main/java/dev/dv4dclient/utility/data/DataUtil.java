package dev.dv4dclient.utility.data;

import com.google.gson.*;
import com.google.gson.internal.LinkedTreeMap;
import com.ibm.icu.impl.Pair;
import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.binding.BindingService;
import dev.dv4dclient.client.module.binding.IBindable;
import dev.dv4dclient.client.module.binding.type.InputType;
import dev.dv4dclient.client.module.exceptions.UnknownModuleException;
import lombok.NoArgsConstructor;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

import static dev.dv4dclient.client.Client.DIRECTORY;

@NoArgsConstructor
public final class DataUtil {

    private static final Logger LOGGER = Logger.getLogger(DataUtil.class.getName());

    private static final Gson GSON = new GsonBuilder()
            .excludeFieldsWithoutExposeAnnotation()
            .setPrettyPrinting()
            .create();

    private static final BindingService BINDING_SERVICE = Client.getInstance().getBindingRepository().getBindingService();

    public static void loadBindings() {
        final File file = new File(DIRECTORY, "bindings.json");
        if (!file.exists()) return;

        try (final FileReader reader = new FileReader(file)) {
            final JsonArray bindingsArray = JsonParser.parseReader(reader).getAsJsonArray();

            bindingsArray.forEach(element -> {
                final JsonObject json = element.getAsJsonObject();
                final int keyCode = json.get("keyCode").getAsInt();

                json.getAsJsonArray("bindables").forEach(bindableElement -> {
                    final JsonObject bindableJson = bindableElement.getAsJsonObject();
                    if (bindableJson.has("module")) {
                        try {
                            final String moduleID = bindableJson.get("module").getAsString();
                            final Module module = Client.getInstance().getModuleRepository().getModule(moduleID);
                            BINDING_SERVICE.register(keyCode, module, InputType.KEYBOARD);
                        } catch (UnknownModuleException ignored) {
                            // Module might have been removed
                        }
                    }
                });
            });
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load bindings", e);
        }
    }

    public static void saveBindings() {
        if (!DIRECTORY.exists() && !DIRECTORY.mkdirs()) {
            LOGGER.warning("Failed to create directory: " + DIRECTORY.getAbsolutePath());
            return;
        }

        final JsonArray bindingsArray = new JsonArray();

        // Ensure getMap() returns a Map<Pair<Integer, ...>, Collection<IBindable>>
        BINDING_SERVICE.getMap().forEach((binding, bindables) -> {
            final JsonObject bindingJson = new JsonObject();
            bindingJson.addProperty("keyCode", (Number) binding.first);

            final JsonArray bindablesArray = new JsonArray();

            // Cast to Collection to use stream()
            if (bindables instanceof Collection) {
                ((Collection<?>) bindables).stream()
                        .filter(Module.class::isInstance)
                        .map(Module.class::cast)
                        .forEach(module -> {
                            final JsonObject moduleJson = new JsonObject();
                            moduleJson.addProperty("module", module.getId()); // Ensure Module.getId() exists
                            bindablesArray.add(moduleJson);
                        });
            }

            bindingJson.add("bindables", bindablesArray);
            bindingsArray.add(bindingJson);
        });

        try {
            Files.writeString(new File(DIRECTORY, "bindings.json").toPath(), GSON.toJson(bindingsArray));
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save bindings", e);
        }
    }

    public static void saveConfig(final String name) {
        if (!DIRECTORY.exists() && !DIRECTORY.mkdirs()) {
            LOGGER.warning("Failed to create directory: " + DIRECTORY.getAbsolutePath());
            return;
        }

        try {
            final String json = GSON.toJson(Client.getInstance().getModuleRepository().getModules());
            Files.writeString(new File(DIRECTORY, name + ".json").toPath(), json);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save config: " + name, e);
        }
    }

    public static boolean loadConfig(final String name) {
        final File file = new File(DIRECTORY, name + ".json");
        if (!file.exists()) return false;

        try (final FileReader reader = new FileReader(file)) {
            final List<?> modules = GSON.fromJson(reader, List.class);

            if (modules != null) {
                modules.stream()
                        .map(LinkedTreeMap.class::cast)
                        .forEach(json -> {
                            final String id = (String) json.get("name");
                            final Boolean enabled = (Boolean) json.get("enabled");
                            final List<?> properties = (List<?>) json.get("properties");

                            Client.getInstance().getModuleRepository().getModules().stream()
                                    .filter(module -> Objects.equals(module.getId(), id))
                                    .findFirst()
                                    .ifPresent(module -> {
                                        if (enabled != null) module.setEnabled(enabled);
                                        if (properties != null) {
                                            properties.stream()
                                                    .map(LinkedTreeMap.class::cast)
                                                    .forEach(propJson -> {
                                                        final String propId = (String) propJson.get("name");
                                                        final Object propValue = propJson.get("value");

                                                        module.getPropertyList().stream()
                                                                .filter(p -> Objects.equals(p.getId(), propId))
                                                                .findFirst()
                                                                .ifPresent(p -> p.applyValue(propValue));
                                                    });
                                        }
                                    });
                        });
                return true;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load config: " + name, e);
        }
        return false;
    }
}