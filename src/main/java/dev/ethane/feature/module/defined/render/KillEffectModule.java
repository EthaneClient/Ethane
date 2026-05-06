package dev.ethane.feature.module.defined.render;

import dev.ethane.event.defined.game.PreGameTickEvent;
import dev.ethane.event.subscriber.Subscribe;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.ModuleCategory;
import dev.ethane.feature.module.property.Property;
import dev.ethane.feature.module.property.impl.EnumProperty;
import net.minecraft.class_1309;
import net.minecraft.class_1297;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_1533;

import java.util.HashSet;
import java.util.Set;

public class KillEffectModule extends Module {
    public final Property<Effect> effect = new EnumProperty<>("Effect", Effect.LIGHTNING);
    private final Set<Integer> killedEntities = new HashSet<>();

    public KillEffectModule() {
        super("Kill Effect", "Plays a visual effect when you kill someone.", ModuleCategory.RENDER);
        this.addProperties(new Property[]{this.effect});
    }

    @Subscribe
    private void onTick(PreGameTickEvent event) {
        if (mc.field_1687 == null) return;

        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (entity instanceof class_1309 living && living.method_29504() && !killedEntities.contains(entity.method_5628())) {
                killedEntities.add(entity.method_5628());
                playEffect(entity);
            }
        }
        
        // Clean up
        killedEntities.removeIf(id -> mc.field_1687.method_8469(id) == null);
    }

    private void playEffect(class_1297 entity) {
        if (effect.getValue() == Effect.LIGHTNING) {
            class_1533 lightning = new class_1533(mc.field_1687, entity.method_23317(), entity.method_23318(), entity.method_23321());
            mc.field_1687.method_8398(lightning);
        }
    }

    public enum Effect {
        LIGHTNING, EXPLOSION
    }
}
