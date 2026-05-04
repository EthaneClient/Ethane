package dev.dv4dclient.mixin.misc;

import com.mojang.authlib.yggdrasil.YggdrasilUserApiService;
import com.mojang.authlib.yggdrasil.response.UserAttributesResponse;
import lombok.NoArgsConstructor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NoArgsConstructor
@Mixin(YggdrasilUserApiService.class)
public final class YggdrasilUserApiServiceMixin {
    @Redirect(method = "fetchProperties", at = @At(value = "INVOKE", target = "Lcom/mojang/authlib/yggdrasil/response/UserAttributesResponse$Privileges;getTelemetry()Z", remap = false), remap = false, require = 0)
    private boolean fetchProperties(UserAttributesResponse.Privileges instance) {
        return false;
    }
}
