package dev.dv4dclient.client.module.impl.visual;

import dev.dv4dclient.client.module.Module;
import dev.dv4dclient.client.module.ModuleCategory;
import dev.dv4dclient.client.module.property.impl.BooleanProperty;
import dev.dv4dclient.client.module.property.impl.GroupProperty;
import dev.dv4dclient.client.module.property.impl.mode.ModeProperty;
import dev.dv4dclient.event.impl.render.RenderScreenEvent;
import dev.dv4dclient.event.subscriber.Subscribe;
import dev.dv4dclient.utility.misc.BlockUtil;
import lombok.AccessLevel;
import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

@Getter(AccessLevel.PUBLIC)
public class AnimationsModule extends Module {
    private final BooleanProperty swordBlocking = new BooleanProperty("Enabled", true);
    private final ModeProperty<BlockMode> blockAnimationMode = new ModeProperty<>("Block animation", BlockMode.V1_7);

    private final BooleanProperty alwaysHideShield = new BooleanProperty("Always hide", true);
    private final BooleanProperty hideShieldOffhandSlot = new BooleanProperty("Hide offhand slot", true);

    private final BooleanProperty oldSneaking = new BooleanProperty("Old sneaking", false);

    private final BooleanProperty spinningAnimation = new BooleanProperty("Spinning animation", false);
    private final BooleanProperty oldEquipAnimation = new BooleanProperty("Old equip animation", true);

    public AnimationsModule() {
        super("Animations", ModuleCategory.VISUAL);

        this.addProperties(
                new GroupProperty("Blocking", swordBlocking, blockAnimationMode),
                new GroupProperty("Shield", alwaysHideShield, hideShieldOffhandSlot),
                new GroupProperty("Player", oldSneaking),
                new GroupProperty("Item", spinningAnimation, oldEquipAnimation)
        );
    }

    @Subscribe
    public void onRenderScreen(RenderScreenEvent event) {
        if (isAnimating && lastMainHandItem.isEmpty()) {
            stopAnimation();
        }
    }

    @Override
    public String getSuffix() {
        return blockAnimationMode.getValue().toString();
    }

    public void applyTransformations(final MatrixStack matrices, final float swingProgress) {
        this.stopAnimation();

        final float convertedProgress = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float) Math.PI);
        final float f = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);

        switch (blockAnimationMode.getValue()) {
            case V1_7 -> {
                BlockUtil.applySwingTransformation(matrices, swingProgress, convertedProgress);
                BlockUtil.applyBlockTransformation(matrices);
            }

            case V1_8 -> {
                BlockUtil.applyBlockTransformation(matrices);
            }
        }
    }

    public void applySpinningAnimation(Hand hand, ItemStack currentItem, MatrixStack matrices) {
        if (!spinningAnimation.getValue() || hand != Hand.MAIN_HAND) return;

        if (!(lastMainHandItem.toString().equals(currentItem.toString())) && !currentItem.isEmpty()) {
            mc.player.sendMessage(Text.of(lastMainHandItem + " " + currentItem), false);
            startAnimation(currentItem);
        }

        if (isAnimating) {
            long elapsed = System.currentTimeMillis() - animationStartTime;
            if (elapsed < animationDuration) {
                float progress = (float) elapsed / animationDuration;
                float easedProgress = easeOutExpo(progress);
                float rotation = easedProgress * 360.0f;
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotation));
            } else {
                stopAnimation();
            }
        }
    }

    private void startAnimation(ItemStack item) {
        this.animationStartTime = System.currentTimeMillis();
        this.isAnimating = true;
        this.lastMainHandItem = item.copy();
    }

    private void stopAnimation() {
        this.isAnimating = false;
        this.animationStartTime = -1;
    }

    private float easeOutExpo(float t) {
        return t == 1.0f ? 1.0f : 1.0f - (float) Math.pow(2.0, -10.0 * t);
    }

    private final long animationDuration = 1000L;
    private long animationStartTime = -1;
    private boolean isAnimating = false;
    private ItemStack lastMainHandItem = ItemStack.EMPTY;

    public enum BlockMode {
        V1_7("1.7"),
        V1_8("1.8");

        private final String name;

        BlockMode(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
