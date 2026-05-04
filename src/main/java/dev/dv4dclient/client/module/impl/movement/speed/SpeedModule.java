package dev.dv4dclient.client.module.impl.movement.speed;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.impl.movement.speed.impl.StrafeSpeed;
import dev.dv4dclient.client.module.impl.movement.speed.impl.VanillaSpeed;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

public class SpeedModule extends Module {
    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", this, Mode.VANILLA);

    public SpeedModule() {
        super("Speed", ModuleCategory.MOVEMENT);

        this.addProperties(mode);
        this.addModuleModes(mode, new VanillaSpeed(this), new StrafeSpeed(this));
    }

    @Override
    public String getSuffix() {
        return mode.getValue().toString();
    }

    @AllArgsConstructor @Getter
    public enum Mode {
        VANILLA("Vanilla"),
        STRAFE("Strafe");

        private final String name;

        @Override
        public String toString() {
            return name;
        }
    }
}
