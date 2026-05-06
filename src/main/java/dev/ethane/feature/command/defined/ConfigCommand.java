package dev.ethane.feature.command.defined;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.ethane.Ethane;
import dev.ethane.feature.command.Command;
import dev.ethane.feature.config.ConfigRepository;
import dev.ethane.utils.misc.ChatUtil;
import net.minecraft.class_124;
import net.minecraft.class_2172;
import net.minecraft.class_637;

import java.util.List;

/**
 * .config save  <name>    – save current settings to a named config
 * .config load  <name>    – load a config by name
 * .config list            – list all saved configs
 * .config folder          – open the configs folder in the file explorer
 */
public class ConfigCommand extends Command {

    public ConfigCommand() {
        super("config");
    }

    @Override
    protected void onCommand(LiteralArgumentBuilder<class_637> builder) {

        // .config (no args) → show usage
        builder.executes(context -> {
            sendUsage();
            return 1;
        });

        // .config save <name>
        builder.then(
                literal("save")
                        .executes(context -> {
                            ChatUtil.sendMessage("Usage: .config save <name>");
                            return 1;
                        })
                        .then(
                                argument("name", StringArgumentType.word())
                                        .executes(context -> {
                                            String name = StringArgumentType.getString(context, "name");
                                            return handleSave(name);
                                        })
                        )
        );

        // .config load <name>
        builder.then(
                literal("load")
                        .executes(context -> {
                            ChatUtil.sendMessage("Usage: .config load <name>");
                            return 1;
                        })
                        .then(
                                argument("name", StringArgumentType.word())
                                        // Tab-complete from existing configs on disk
                                        .suggests((context, b) ->
                                                class_2172.method_9264(
                                                        configRepo().listConfigs().stream(),
                                                        b
                                                )
                                        )
                                        .executes(context -> {
                                            String name = StringArgumentType.getString(context, "name");
                                            return handleLoad(name);
                                        })
                        )
        );

        // .config list
        builder.then(
                literal("list")
                        .executes(context -> handleList())
        );

        // .config folder
        builder.then(
                literal("folder")
                        .executes(context -> handleFolder())
        );
    }

    // -----------------------------------------------------------------------
    // Handlers
    // -----------------------------------------------------------------------

    private int handleSave(String name) {
        try {
            boolean overwriting = configRepo().exists(name);
            configRepo().save(name);
            if (overwriting) {
                ChatUtil.sendMessage("Overwritten config: " + class_124.field_1068 + name);
            } else {
                ChatUtil.sendMessage("Saved config: " + class_124.field_1068 + name);
            }
        } catch (Exception e) {
            ChatUtil.sendErrorMessage("Failed to save config '" + name + "': " + e.getMessage());
        }
        return 1;
    }

    private int handleLoad(String name) {
        if (!configRepo().exists(name)) {
            ChatUtil.sendErrorMessage("Config not found: " + name);
            return 0;
        }
        try {
            configRepo().load(name);
            ChatUtil.sendMessage("Loaded config: " + class_124.field_1068 + name);
        } catch (Exception e) {
            ChatUtil.sendErrorMessage("Failed to load config '" + name + "': " + e.getMessage());
        }
        return 1;
    }

    private int handleList() {
        List<String> configs = configRepo().listConfigs();
        if (configs.isEmpty()) {
            ChatUtil.sendMessage("No configs saved yet. Use .config save <name> to create one.");
            return 1;
        }
        ChatUtil.sendMessage("Saved configs (" + configs.size() + "):");
        for (String cfg : configs) {
            ChatUtil.sendMessage(class_124.field_1080 + " - " + class_124.field_1068 + cfg);
        }
        return 1;
    }

    private int handleFolder() {
        try {
            configRepo().openFolder();
            ChatUtil.sendMessage("Opened configs folder.");
        } catch (Exception e) {
            ChatUtil.sendErrorMessage("Could not open folder: " + e.getMessage());
        }
        return 1;
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private static void sendUsage() {
        ChatUtil.sendMessage("Config commands:");
        ChatUtil.sendMessage(class_124.field_1080 + " .config save <name>");
        ChatUtil.sendMessage(class_124.field_1080 + " .config load <name>");
        ChatUtil.sendMessage(class_124.field_1080 + " .config list");
        ChatUtil.sendMessage(class_124.field_1080 + " .config folder");
    }

    private static ConfigRepository configRepo() {
        return Ethane.getInstance().getConfigRepository();
    }
}