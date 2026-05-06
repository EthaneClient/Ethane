package dev.ethane.feature.command.defined;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.ethane.Ethane;
import dev.ethane.feature.command.Command;
import dev.ethane.feature.module.defined.render.ClickGUIModule;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.utils.misc.ChatUtil;
import net.minecraft.class_124;
import net.minecraft.class_637;

/**
 * .clickgui             – show current style
 * .clickgui dropdown    – switch to Dropdown
 * .clickgui compact     – switch to Compact
 */
public class ClickGUICommand extends Command {

    public ClickGUICommand() {
        super("clickgui");
    }

    @Override
    protected void onCommand(LiteralArgumentBuilder<class_637> builder) {

        // .clickgui → show current
        builder.executes(context -> {
            ClickGUIModule.Style current = getModule().styleProperty.getValue();
            ChatUtil.sendMessage("Current style: " + class_124.field_1068 + current.toString()
                    + class_124.field_1076 + " | Use " + class_124.field_1068
                    + ".clickgui dropdown" + class_124.field_1076 + " or "
                    + class_124.field_1068 + ".clickgui compact");
            return 1;
        });

        // .clickgui dropdown
        builder.then(literal("dropdown").executes(context -> {
            setStyle(ClickGUIModule.Style.DROPDOWN);
            return 1;
        }));

        // .clickgui compact
        builder.then(literal("compact").executes(context -> {
            setStyle(ClickGUIModule.Style.COMPACT);
            return 1;
        }));
    }

    private static void setStyle(ClickGUIModule.Style style) {
        ClickGUIModule module = getModule();
        if (module.styleProperty.getValue() == style) {
            ChatUtil.sendMessage("Style is already set to " + class_124.field_1068 + style.toString());
            return;
        }
        ((EnumProperty<ClickGUIModule.Style>) module.styleProperty).setValue(style);
        ChatUtil.sendMessage("Switched to " + class_124.field_1068 + style.toString() + class_124.field_1076 + " style.");
    }

    private static ClickGUIModule getModule() {
        return Ethane.getInstance().getModuleRepository().getModule(ClickGUIModule.class);
    }
}