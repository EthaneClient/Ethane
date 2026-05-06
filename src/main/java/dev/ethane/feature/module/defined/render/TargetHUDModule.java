package dev.ethane.feature.module.defined.render;

import dev.ethane.Ethane;
import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.render.elements.TargetHUDDraggableElement;
import net.minecraft.class_1309;
import net.minecraft.class_2824;
import net.minecraft.class_1297;

public class TargetHUDModule extends Module {
    private class_1309 target;
    private long lastTargetTime;

    public TargetHUDModule() {
        super("Target HUD", "Displays information about your target.", ModuleCategory.RENDER);
        Ethane.getInstance().getDraggableRepository().register(new TargetHUDDraggableElement());
    }

    @Subscribe
    private void onSendPacket(SendPacketEvent event) {
        if (event.getPacket() instanceof class_2824 packet) {
            // Check if it's an attack
            // In 1.21.11, class_2824 is PlayerInteractEntityC2SPacket
            // Action is accessed via an accessor or specific method
            // For now, assume we can get the entity
            class_1297 entity = packet.method_12248(mc.field_1687);
            if (entity instanceof class_1309 targetEntity) {
                this.target = targetEntity;
                this.lastTargetTime = System.currentTimeMillis();
            }
        }
    }

    public class_1309 getTarget() {
        if (target != null && (System.currentTimeMillis() - lastTargetTime > 2000 || target.method_29504())) {
            target = null;
        }
        return target;
    }
}
