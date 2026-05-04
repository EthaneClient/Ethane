package dev.dv4dclient.mixin.misc;

import dev.dv4dclient.event.EventCaller;
import dev.dv4dclient.event.impl.game.SlotChangeEvent;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInventory.class)
public final class PlayerInventoryMixin {

    @Inject(
            method = "setSelectedSlot",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/PlayerInventory;selectedSlot:I")
    )
    private void setSelectedSlot(int slot, CallbackInfo ci) {
        EventCaller.call(new SlotChangeEvent(slot));
    }

}
