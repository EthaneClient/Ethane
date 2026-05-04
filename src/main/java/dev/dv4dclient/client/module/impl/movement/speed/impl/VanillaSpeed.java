package dev.dv4dclient.client.module.impl.movement.speed.impl;

import dev.dv4dclient.client.module.impl.movement.speed.SpeedModule;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;
import net.minecraft.text.Text;

public final class VanillaSpeed extends ModuleMode<SpeedModule> {
    public VanillaSpeed(SpeedModule module) {
        super(module);
    }

    @Override
    public Enum<?> getEnumValue() {
        return SpeedModule.Mode.VANILLA;
    }

    @Override
    public void onEnable() {
        mc.player.sendMessage(Text.of("vanilla speed"), false);

        super.onEnable();
    }
}
