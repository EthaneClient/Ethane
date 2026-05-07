package dev.ethane.feature.module.defined.combat;

import dev.ethane.event.defined.combat.AttackEvent;
import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.EnumProperty;
import dev.ethane.feature.module.property.impl.NumberProperty;
import net.minecraft.class_2848;
import net.minecraft.class_2848.class_2849;

public class WTapModule extends Module {
    private final Property<WTapMode> mode = new EnumProperty<>("Mode", WTapMode.LEGIT);
    private final Property<Double> chance = new NumberProperty("WTap Chance", 100.0, 0.0, 100.0, 1.0);
    private final Property<Double> resprintDelay = new NumberProperty("Re-Sprint Delay", 1.0, 0.0, 10.0, 1.0);

    private int delayTicker = 0;
    private boolean pendingResprint = false;

    public WTapModule() {
        super("WTap", "Your fingees can rest now.", ModuleCategory.COMBAT);
        this.addProperties(this.mode, this.chance, this.resprintDelay);
    }

    public enum WTapMode {
        LEGIT, SILENT
    }

    @Subscribe
    private void onAttack(AttackEvent event) {
        if (this.mc.field_1724 == null) return;
        if (!this.mc.field_1724.method_5624()) return;

        if (Math.random() * 100 > this.chance.getValue()) return;

        switch (this.mode.getValue()) {
            case LEGIT:
                this.legitWTap();
                break;
            case SILENT:
                this.silentWTap();
                break;
        }
    }

    private void legitWTap() {
        this.mc.field_1724.method_5728(false);
        this.pendingResprint = true;
        this.delayTicker = this.resprintDelay.getValue().intValue();
    }

    private void silentWTap() {
        // Send STOP_SPRINTING then START_SPRINTING via network handler
        this.mc.method_1562().method_48296().method_10743(
            new class_2848(this.mc.field_1724, class_2849.field_12984)
        );
        this.mc.method_1562().method_48296().method_10743(
            new class_2848(this.mc.field_1724, class_2849.field_12981)
        );
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (this.mc.field_1724 == null) return;

        if (this.pendingResprint) {
            if (this.delayTicker <= 0) {
                this.mc.field_1724.method_5728(true);
                this.pendingResprint = false;
            } else {
                this.delayTicker--;
            }
        }
    }

    @Override
    protected void onEnable() {
        this.pendingResprint = false;
        this.delayTicker = 0;
        super.onEnable();
    }

    @Override
    protected void onDisable() {
        if (this.mc.field_1724 != null && this.pendingResprint) {
            this.mc.field_1724.method_5728(true);
        }
        this.pendingResprint = false;
        this.delayTicker = 0;
        super.onDisable();
    }
}
