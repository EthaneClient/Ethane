package dev.ethane.feature.module.defined.render;

import dev.ethane.Ethane;
import dev.ethane.event.defined.network.SendPacketEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.defined.render.elements.TargetHUDDraggableElement;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_2824;

import java.lang.reflect.Method;

public class TargetHUDModule extends Module {
    private class_1309 target;
    private long lastTargetTime;
    private long targetAcquiredTime;
    private long lastAttackTime;

    public TargetHUDModule() {
        super("Target HUD", "Displays information about your target.", ModuleCategory.RENDER);
        Ethane.getInstance().getDraggableRepository().register(new TargetHUDDraggableElement());
    }

    @Subscribe
    private void onSendPacket(SendPacketEvent event) {
        if (event.getPacket() instanceof class_2824 packet) {
            this.lastAttackTime = System.currentTimeMillis();
            class_1297 entity = resolvePacketTarget(packet);
            if (entity instanceof class_1309 targetEntity) {
                this.updateTarget(targetEntity);
            }
        }
    }

    public class_1309 getTarget() {
        tryUpdateFromKillAura();

        if (target != null && (System.currentTimeMillis() - lastTargetTime > 2000L || target.method_29504())) {
            target = null;
        }
        return target;
    }

    public long getTargetAliveMs() {
        if (this.getTarget() == null || targetAcquiredTime == 0L) {
            return 0L;
        }
        return Math.max(0L, System.currentTimeMillis() - targetAcquiredTime);
    }

    private void updateTarget(class_1309 newTarget) {
        long now = System.currentTimeMillis();
        if (this.target != newTarget) {
            this.targetAcquiredTime = now;
        }
        this.target = newTarget;
        this.lastTargetTime = now;
    }

    private void tryUpdateFromKillAura() {
        try {
            Module killAura = Ethane.getInstance().getModuleRepository().getModule("killaura");
            if (killAura == null || !killAura.isEnabled()) {
                return;
            }

            Method getTargetMethod = killAura.getClass().getMethod("getTarget");
            Object result = getTargetMethod.invoke(killAura);
            if (result instanceof class_1309 livingTarget) {
                this.updateTarget(livingTarget);
            }
        } catch (Throwable ignored) {
            // KillAura can be excluded in some build profiles.
        }
    }

    public long getMillisSinceLastAttack() {
        if (lastAttackTime == 0L) {
            return Long.MAX_VALUE;
        }
        return Math.max(0L, System.currentTimeMillis() - lastAttackTime);
    }

    private class_1297 resolvePacketTarget(class_2824 packet) {
        try {
            Object world = mc.field_1687;
            if (world == null) {
                return null;
            }

            for (Method method : packet.getClass().getMethods()) {
                if (method.getParameterCount() == 1) {
                    Class<?> paramType = method.getParameterTypes()[0];
                    if (paramType.isInstance(world) || paramType.isAssignableFrom(world.getClass())) {
                        Object result = method.invoke(packet, world);
                        if (result instanceof class_1297 entity) {
                            return entity;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
