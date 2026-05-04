package dev.dv4dclient.mixin.render;

import dev.dv4dclient.accessors.BipedEntityRenderStateAccess;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BipedEntityRenderState.class)
public final class BipedEntityRenderStateMixin implements BipedEntityRenderStateAccess {

    @Unique
    public LivingEntity entity;

    @Override
    public LivingEntity dv4d$getEntity() {
        return entity;
    }

    @Override
    public void dv4d$setEntity(final LivingEntity entity) {
        this.entity = entity;
    }
}
