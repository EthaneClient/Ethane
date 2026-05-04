package dev.dv4dclient.client.module.impl.movement.speed.impl;

import dev.dv4dclient.client.module.impl.movement.speed.SpeedModule;
import dev.dv4dclient.client.module.property.impl.mode.ModuleMode;
import dev.dv4dclient.event.impl.render.RenderScreenEvent;
import dev.dv4dclient.event.subscriber.Subscribe;
import dev.dv4dclient.utility.player.movement.PlayerMovementUtils;

public final class StrafeSpeed extends ModuleMode<SpeedModule> {
    public StrafeSpeed(SpeedModule module) {
        super(module);
    }

    @Override
    public Enum<?> getEnumValue() {
        return SpeedModule.Mode.STRAFE;
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    //TODO: change event lmfao
    @Subscribe
    public void onRenderScreen(final RenderScreenEvent event) {
        if (mc.player == null) return;
        PlayerMovementUtils.strafe(0.285512f);
        if (mc.player.isOnGround()) mc.player.jump();
    }
}
