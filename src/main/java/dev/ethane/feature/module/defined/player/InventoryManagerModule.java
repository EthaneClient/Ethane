package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.utils.misc.Stopwatch;
import net.minecraft.class_1713; // SlotActionType
import net.minecraft.class_1799; // ItemStack
import net.minecraft.class_7923; // Registries

public class InventoryManagerModule extends Module {
    private final Property<Double> ticksBeforeFirst = new NumberProperty("First Delay", 8.0, 0.0, 20.0, 1.0);
    private final Property<Double> ticksBetweenItems = new NumberProperty("Item Delay", 4.0, 0.0, 20.0, 1.0);
    private final Property<Boolean> autoClose = new BooleanProperty("Auto Close", true);
    private final Property<Boolean> throwJunk = new BooleanProperty("Throw Junk", true);
    private final Stopwatch stopwatch = new Stopwatch();

    public InventoryManagerModule() {
        super("Inventory Manager", "Sorts your inventory.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.ticksBeforeFirst, this.ticksBetweenItems, this.autoClose, this.throwJunk});
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null || mc.field_1755 != null) return;
        
        if (throwJunk.getValue()) {
            for (int i = 9; i < 45; i++) {
                class_1799 stack = mc.field_1724.field_7512.method_7611(i).method_7677();
                if (!stack.method_7960() && isJunk(stack)) {
                    if (stopwatch.elapsed(ticksBetweenItems.getValue().longValue() * 50)) {
                        mc.field_1761.method_2906(mc.field_1724.field_7512.field_7763, i, 1, class_1713.field_7795, mc.field_1724); // THROW whole stack
                        stopwatch.reset();
                        return;
                    }
                }
            }
        }
    }
    
    private boolean isJunk(class_1799 stack) {
        String itemId = class_7923.field_41178.method_10221(stack.method_7909()).toString();
        return itemId.equals("minecraft:rotten_flesh")
            || itemId.equals("minecraft:poisonous_potato")
            || itemId.equals("minecraft:spider_eye")
            || itemId.equals("minecraft:bowl");
    }
}
