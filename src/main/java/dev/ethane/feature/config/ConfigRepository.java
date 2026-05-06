package dev.ethane.feature.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ibm.icu.impl.Pair;
import dev.ethane.Ethane;
import dev.ethane.feature.binding.repository.BindRepository;
import dev.ethane.feature.binding.type.InputType;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.ColorProperty;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;

import java.awt.Desktop;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages Ethane config files on disk.
 *
 * <p>Configs are stored as JSON inside:
 * <pre>  &lt;run folder&gt;/ethane/configs/&lt;name&gt;.ethane</pre>
 *
 * <p>Each file is a JSON object whose keys are module IDs and whose values are
 * {@link ConfigEntry} objects.
 */
public class ConfigRepository {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String EXTENSION = ".ethane";

    /** Folder where config files live – created lazily on first use. */
    private final File configDir;

    public ConfigRepository(File runFolder) {
        this.configDir = new File(runFolder, "ethane/configs");
    }

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    /**
     * Saves the current state of every module (properties + bind) to
     * {@code <configDir>/<name>.ethane}.
     *
     * @param name config file name (without extension)
     * @throws IOException if the file cannot be written
     */
    public void save(String name) throws IOException {
        ensureDirectoryExists();

        Map<String, ConfigEntry> data = new LinkedHashMap<>();

        for (Module module : Ethane.getInstance().getModuleRepository().getModules()) {
            ConfigEntry entry = new ConfigEntry();
            entry.enabled = module.isEnabled();
            entry.visible = module.isVisible();

            // --- bind ---
            Optional<Pair<Integer, InputType>> bindPair =
                    Ethane.getInstance().getBindRepository()
                            .getBindingService()
                            .getKeyFromBindable(module);

            if (bindPair.isPresent()) {
                Pair<Integer, InputType> pair = bindPair.get();
                String keyName = resolveKeyName(pair.first, pair.second);
                entry.bind = new ConfigEntry.BindEntry(keyName, pair.second.name());
            }

            // --- properties ---
            for (Property<?> property : module.getPropertyList()) {
                Object raw = serializeValue(property);
                if (raw != null) {
                    entry.properties.put(property.getId(), raw);
                }
            }

            data.put(module.getId(), entry);
        }

        File file = configFile(name);
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(data, writer);
        }
    }

    /**
     * Loads a config by name and applies it to all matching modules.
     *
     * @param name config file name (without extension)
     * @throws IOException              if the file cannot be read
     * @throws IllegalArgumentException if no config with that name exists
     */
    public void load(String name) throws IOException {
        File file = configFile(name);
        if (!file.exists()) {
            throw new IllegalArgumentException("Config not found: " + name);
        }

        Type type = new TypeToken<Map<String, ConfigEntry>>() {}.getType();
        Map<String, ConfigEntry> data;
        try (FileReader reader = new FileReader(file)) {
            data = GSON.fromJson(reader, type);
        }

        if (data == null) return;

        BindRepository bindRepo = Ethane.getInstance().getBindRepository();

        for (Map.Entry<String, ConfigEntry> mapEntry : data.entrySet()) {
            String moduleId    = mapEntry.getKey();
            ConfigEntry entry  = mapEntry.getValue();

            Module module;
            try {
                module = Ethane.getInstance().getModuleRepository().getModule(moduleId);
            } catch (dev.ethane.feature.module.UnknownModuleException e) {
                // Module no longer exists – skip gracefully
                continue;
            }

            // --- enabled / visible ---
            module.setEnabled(entry.enabled);
            module.setVisible(entry.visible);

            // --- properties ---
            if (entry.properties != null) {
                for (Property<?> property : module.getPropertyList()) {
                    Object raw = entry.properties.get(property.getId());
                    if (raw != null) {
                        property.applyValue(raw);
                    }
                }
            }

            // --- bind ---
            bindRepo.getBindingService().clearBindings(module);
            if (entry.bind != null) {
                Integer code = bindRepo.getNamedBindingMap().get(entry.bind.key.toUpperCase());
                if (code != null) {
                    InputType inputType = parseInputType(entry.bind.type);
                    bindRepo.getBindingService().register(code, module, inputType);
                }
            }
        }
    }

    /**
     * Returns the names of all saved configs (without file extension), sorted alphabetically.
     */
    public List<String> listConfigs() {
        ensureDirectoryExists();
        List<String> names = new ArrayList<>();
        File[] files = configDir.listFiles(
                (dir, n) -> n.endsWith(EXTENSION)
        );
        if (files != null) {
            for (File f : files) {
                names.add(f.getName().replace(EXTENSION, ""));
            }
            names.sort(String.CASE_INSENSITIVE_ORDER);
        }
        return names;
    }

    /**
     * Attempts to open the configs folder in the OS file explorer.
     *
     * @throws IOException if the desktop is not supported or the folder cannot be opened
     */
    public void openFolder() throws IOException {
        ensureDirectoryExists();
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(configDir);
        } else {
            throw new IOException("Desktop API is not supported on this platform.");
        }
    }

    /** Returns whether a config with the given name exists on disk. */
    public boolean exists(String name) {
        return configFile(name).exists();
    }

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------

    private File configFile(String name) {
        return new File(configDir, name + EXTENSION);
    }

    private void ensureDirectoryExists() {
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
    }

    /**
     * Converts a property's current value to a JSON-friendly type that Gson
     * can serialize and that {@link Property#applyValue(Object)} can consume
     * after a Gson round-trip (where numbers come back as {@code Double}).
     */
    private static Object serializeValue(Property<?> property) {
        Object val = property.getValue();
        if (val == null) return null;

        if (property instanceof ColorProperty cp) {
            // Store as hex string with alpha so it survives Gson's double coercion
            return String.format("%08X", cp.getRGB());
        }
        if (property instanceof ModeProperty<?> || property instanceof EnumProperty<?>) {
            // Enum name string
            if (val instanceof Enum<?> e) return e.name();
            return String.valueOf(val);
        }
        // Boolean, Double – Gson handles these natively
        return val;
    }

    /**
     * Reverse-looks up the human-readable key name from the bind code.
     * Falls back to the numeric code as a string if no name mapping exists.
     */
    private static String resolveKeyName(int code, InputType type) {
        BindRepository bindRepo = Ethane.getInstance().getBindRepository();
        for (Map.Entry<String, Integer> entry : bindRepo.getNamedBindingMap().entrySet()) {
            if (entry.getValue().equals(code)) {
                return entry.getKey();
            }
        }
        // Fallback – shouldn't happen for well-formed binds
        return (type == InputType.MOUSE ? "MOUSE_" : "") + code;
    }

    private static InputType parseInputType(String typeString) {
        try {
            return InputType.valueOf(typeString.toUpperCase());
        } catch (IllegalArgumentException e) {
            return InputType.KEYBOARD;
        }
    }
}