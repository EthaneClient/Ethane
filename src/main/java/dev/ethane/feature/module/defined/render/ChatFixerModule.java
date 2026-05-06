package dev.ethane.feature.module.defined.render;

import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;

public class ChatFixerModule extends Module {
    public final Property<Boolean> noClear = new BooleanProperty("No Clear", true);
    public final Property<Boolean> limitedChat = new BooleanProperty("Limited Chat", false);
    public final Property<Double> chatHistoryLength = new NumberProperty("History Length", 100.0, 1.0, 5000.0, 10.0);

    public ChatFixerModule() {
        super("Chat Fixer", "Fixes chat clearing and length.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.noClear, this.limitedChat, this.chatHistoryLength});
    }
}
