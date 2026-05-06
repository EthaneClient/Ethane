package dev.ethane.feature.config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents the serialized state of a single module inside a config file.
 */
public class ConfigEntry {

    /** Whether the module was enabled. */
    public boolean enabled;

    /** Whether the module was visible on the array list. */
    public boolean visible;

    /**
     * Bind info. Null when there was no bind.
     * Format: { "key": "R", "type": "KEYBOARD" }  or  { "key": "MOUSE_4", "type": "MOUSE" }
     */
    public BindEntry bind;

    /**
     * Property values keyed by property id (matches {@link dev.ethane.feature.module.property.Property#getId()}).
     * Values are stored as their raw Java types so Gson can round-trip them cleanly:
     *   BooleanProperty  → Boolean
     *   NumberProperty   → Double
     *   ColorProperty    → Integer  (ARGB packed)
     *   EnumProperty / ModeProperty → String  (enum name)
     */
    public Map<String, Object> properties = new LinkedHashMap<>();

    public static class BindEntry {
        public String key;   // e.g. "R" or "MOUSE_4"
        public String type;  // "KEYBOARD" or "MOUSE"

        public BindEntry(String key, String type) {
            this.key = key;
            this.type = type;
        }
    }
}