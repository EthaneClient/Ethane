package dev.aether.helper;

import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.class_10868;

public class MgfxTextureHelper {
   public static int getTextureId(GpuTexture texture) {
      return texture instanceof class_10868 glTexture ? glTexture.method_68427() : 0;
   }
}
