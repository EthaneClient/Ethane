package dev.dv4dclient.mixin.entity;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.combat.ReachModule;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
    @Inject(method = "getEntityInteractionRange", at = @At("HEAD"), cancellable = true)
    private void hookEntityReach(CallbackInfoReturnable<Double> cir) {
        final ReachModule reachModule = Client.getInstance().getModuleRepository().getModule(ReachModule.class);

        if (reachModule.isEnabled()) {
            cir.setReturnValue(reachModule.getEntityInteractionRange().getValue());
        }
    }

    @Inject(method = "getBlockInteractionRange", at = @At("HEAD"), cancellable = true)
    private void hookBlockReach(CallbackInfoReturnable<Double> cir) {
        final ReachModule reachModule = Client.getInstance().getModuleRepository().getModule(ReachModule.class);

        if (reachModule.isEnabled()) {
            cir.setReturnValue(reachModule.getBlockInteractionRange().getValue());
        }
    }
}
