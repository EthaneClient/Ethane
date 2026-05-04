package dev.dv4dclient.client.module.impl.movement.noSlowdown;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.impl.movement.noSlowdown.impl.FakeNoSlowdown;
import dev.dv4dclient.client.module.impl.movement.noSlowdown.impl.VanillaNoSlowdown;
import dev.dv4dclient.client.module.property.impl.BooleanProperty;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import dev.dv4dclient.event.impl.game.PreGameTickEvent;
import dev.dv4dclient.event.subscriber.Subscribe;
import lombok.Getter;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;

@SuppressWarnings("all")
public class NoSlowdownModule extends Module {
    private final ModeProperty<Mode> mode = new ModeProperty<>("Mode", this, Mode.VANILLA);
    private final BooleanProperty allowSprinting = new BooleanProperty("Allow sprinting", true);

    @Getter
    private Action action = Action.NONE;

    public NoSlowdownModule() {
        super("No Slowdown", ModuleCategory.MOVEMENT);

        this.addProperties(mode, allowSprinting);
        this.addModuleModes(mode, new VanillaNoSlowdown(this), new FakeNoSlowdown(this));
    }

    @Override
    public String getSuffix() {
        return mode.getValue().toString();
    }

    @Subscribe(priority = 2)
    public void onPreGameTick(final PreGameTickEvent event) {
        if (mc.player == null || mc.currentScreen != null || mc.getOverlay() != null) {
            this.action = Action.NONE;
            return;
        }

        ItemStack mainHandStack = mc.player.getMainHandStack();
        switch (mainHandStack.getUseAction()) {
            case BLOCK -> action = Action.BLOCKABLE;
            case NONE -> action = mainHandStack.isIn(ItemTags.SWORDS) ? Action.BLOCKABLE : Action.NONE;
            case BOW -> action = Action.BOW;
            default -> action = Action.USEABLE;
        }
    }

    public enum Mode {
        VANILLA("Vanilla"),
        FAKE("Fake");

        private final String name;

        Mode(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public enum Action {
        BLOCKABLE,
        USEABLE,
        BOW,
        NONE
    }
}
