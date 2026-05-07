package dev.ethane.feature.module.defined.player;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.BooleanProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import dev.ethane.feature.module.property.impl.mode.ModeProperty;
import dev.ethane.utils.misc.Stopwatch;
import net.minecraft.class_1703; // ScreenHandler
import net.minecraft.class_1713; // SlotActionType
import net.minecraft.class_1733; // GenericContainerScreenHandler

public class ChestStealerModule extends Module {
    private final Property<Double> delay = new NumberProperty("Delay", 50.0, 0.0, 500.0, 10.0);
    private final ModeProperty<StealMode> mode = new ModeProperty<>("Mode", this, StealMode.SHIFT_CLICK);
    private final Property<Boolean> autoClose = new BooleanProperty("Auto Close", true);
    private final Stopwatch stopwatch = new Stopwatch();

    public ChestStealerModule() {
        super("ChestStealer", "Steals items from chests.", ModuleCategory.PLAYER);
        this.addProperties(new Property[]{this.delay, this.mode, this.autoClose});
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1724 == null || mc.field_1724.field_7512 == null) return;
        
        class_1703 handler = mc.field_1724.field_7512;
        if (handler instanceof class_1733) {
            class_1733 container = (class_1733) handler;
            int rows = container.method_17388(); // getRows
            int size = rows * 9;
            
            for (int i = 0; i < size; i++) {
                if (!container.method_7611(i).method_7677().method_7960()) { // getSlot(i).getStack().isEmpty()
                    if (stopwatch.elapsed(delay.getValue().longValue())) {
                        mc.field_1761.method_2906(container.field_7763, i, 0, class_1713.field_7794, mc.field_1724); // QUICK_MOVE
                        stopwatch.reset();
                        return;
                    }
                }
            }
            
            if (autoClose.getValue() && isContainerEmpty(container, size)) {
                mc.field_1724.method_3137(); // closeScreen
            }
        }
    }
    
    private boolean isContainerEmpty(class_1733 container, int size) {
        for (int i = 0; i < size; i++) {
            if (!container.method_7611(i).method_7677().method_7960()) return false;
        }
        return true;
    }

    public enum StealMode { SHIFT_CLICK, THROW_ALL }
}
