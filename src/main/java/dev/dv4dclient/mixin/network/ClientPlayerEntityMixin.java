package dev.dv4dclient.mixin.network;

import dev.dv4dclient.accessors.ClientPlayerEntityAccess;
import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.impl.game.SlowdownEvent;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin extends AbstractClientPlayerEntity implements ClientPlayerEntityAccess {
    public ClientPlayerEntityMixin(ClientWorld world, GameProfile profile) {
        super(world, profile);
    }

    @Redirect(method = "applyMovementSpeedFactors", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/Vec2f;multiply(F)Lnet/minecraft/util/math/Vec2f;", ordinal = 1))
    private Vec2f redirectUseSlowdown(Vec2f instance, float value) {
        final SlowdownEvent slowdownEvent = new SlowdownEvent(value);
        EventCaller.call(slowdownEvent);

        return instance.multiply(slowdownEvent.isCancelled() ? 1 : slowdownEvent.getSlowdown());
    }

    @Unique
    @Override
    public void client$swingHandClientSide(Hand hand) {
        super.swingHand(hand);
    }
}
