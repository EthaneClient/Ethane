package dev.dv4dclient.client.module.impl.movement;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.event.impl.game.PreGameTickEvent;
import dev.dv4dclient.event.subscriber.Subscribe;

public class SafeWalkModule extends Module {
    public SafeWalkModule() {
        super("Safe Walk", ModuleCategory.MOVEMENT);
    }

    @Subscribe
    private void onPreTick(final PreGameTickEvent event) {
        if (mc.player == null) {
            return;
        }

        mc.options.sneakKey.setPressed(mc.world.getBlockState(mc.player.getBlockPos().add(0, -1, 0)).isAir());
    }
}
