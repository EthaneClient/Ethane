package dev.dv4dclient.utility.misc;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.visual.AnimationsModule;
import lombok.experimental.UtilityClass;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.consume.UseAction;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

@UtilityClass
public class BlockUtil {
    public void applyBlockTransformation(final MatrixStack matrices) {
        matrices.translate(-0.15F, 0.16F, 0.15F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-18.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(82.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(112.0F));
    }

    public void applySwingTransformation(final MatrixStack matrices, final float swingProgress, final float convertedProgress) {
        final float f = MathHelper.sin(swingProgress * swingProgress * (float) Math.PI);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45.0F + f * -20.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(convertedProgress * -20.0F));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(convertedProgress * -80.0F));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-45.0F));
    }

    public boolean isBlockUseState(final PlayerEntity player) {
        return player.getMainHandStack().isIn(ItemTags.SWORDS) && player.getMainHandStack().getUseAction().equals(UseAction.BLOCK) && player.getItemUseTime() > 0;
    }

    public static boolean isForceBlockUseState(final PlayerEntity player) {
        final AnimationsModule animationsModule = Client.getInstance().getModuleRepository().getModule(AnimationsModule.class);
        return player.getMainHandStack().isIn(ItemTags.SWORDS) && player.getActiveItem().getItem() instanceof ShieldItem && player.getItemUseTime() > 0 && animationsModule.isEnabled() && animationsModule.getSwordBlocking().getValue() && !isBlockUseState(player);
    }
}
