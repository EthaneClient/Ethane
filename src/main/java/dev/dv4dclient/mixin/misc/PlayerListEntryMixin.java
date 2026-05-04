package dev.dv4dclient.mixin.misc;

import dev.dv4dclient.client.Client;
import dev.dv4dclient.client.module.impl.visual.CapeModule;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListEntry.class)
public final class PlayerListEntryMixin {

    @Inject(method = "getSkinTextures", at = @At("TAIL"), cancellable = true)
    private void hookSkinTextures(final CallbackInfoReturnable<SkinTextures> cir) {
        final CapeModule.CapeType capeType;
        final CapeModule capeModule = Client.getInstance().getModuleRepository().getModule(CapeModule.class);
        capeType = capeModule.isEnabled() ? capeModule.getType().getValue() : null;

        if (capeType == null) {
            return;
        }

        final SkinTextures oldTextures = cir.getReturnValue();

        cir.setReturnValue(
                new SkinTextures(
                        oldTextures.body(),
                        new AssetInfo.SkinAssetInfo(capeType.getIdentifier(), ""),
                        oldTextures.elytra(),
                        oldTextures.model(),
                        oldTextures.secure()
                )
        );
    }

}