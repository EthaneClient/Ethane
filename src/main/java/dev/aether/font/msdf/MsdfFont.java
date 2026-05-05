package dev.aether.font.msdf;

import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import dev.aether.font.msdf.data.MsdfFontData;
import dev.aether.font.msdf.data.MsdfGlyphData;
import dev.aether.helper.MgfxTextureHelper;
import dev.ethane.mixin.accessor.AbstractTextureAccessor;
import lombok.Generated;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3300;

public class MsdfFont {
   private static final String PRIMARY_NAMESPACE = "dv4d-client";
   private static final String[] FALLBACK_NAMESPACES = new String[]{"dv4d-client", "ethane"};
   private final String name;
   private final int textureId;
   private final float range;
   private final float ascender;
   private final float descender;
   private final float lineHeight;
   private final Map<Integer, MsdfGlyph> glyphMap;
   private final Map<Integer, Map<Integer, Float>> kerningMap;
   private float atlasWidth;
   private float atlasHeight;

   public static MsdfFont create(class_3300 manager, String name, String dataName, String atlasName) {
      String dataPath = "fonts/" + dataName + ".json";
      String atlasPath = "fonts/" + atlasName + ".png";
      MsdfFontData data = loadData(manager, dataPath);
      if (data == null) {
         throw new RuntimeException("Failed to read font data: " + dataPath);
      } else {
         class_2960 atlasLocation;
         try {
            atlasLocation = resolveLocation(manager, atlasPath);
         } catch (IOException e) {
            throw new RuntimeException("Failed to locate font atlas: " + atlasPath, e);
         }
         class_1044 abstractTexture = class_310.method_1551().method_1531().method_4619(atlasLocation);
         ((AbstractTextureAccessor)abstractTexture)
            .setSampler(
               RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false)
            );
         int textureId = MgfxTextureHelper.getTextureId(abstractTexture.method_68004());
         float aWidth = data.getAtlas().getWidth();
         float aHeight = data.getAtlas().getHeight();
         Map<Integer, MsdfGlyph> glyphs = data.getGlyphData()
            .stream()
            .collect(Collectors.toMap(MsdfGlyphData::getUnicode, glyph -> new MsdfGlyph(glyph, aWidth, aHeight)));
         Map<Integer, Map<Integer, Float>> kerningData = new HashMap<>();
         if (data.getKerningData() != null) {
            data.getKerningData()
               .forEach(kerning -> kerningData.computeIfAbsent(kerning.getLeftChar(), k -> new HashMap<>()).put(kerning.getRightChar(), kerning.getAdvance()));
         }

         return new MsdfFont(
            name,
            textureId,
            data.getAtlas().getRange(),
            data.getMetrics().getAscender(),
            data.getMetrics().getDescender(),
            data.getMetrics().getLineHeight(),
            glyphs,
            kerningData,
            aWidth,
            aHeight
         );
      }
   }

   public float lineHeight(float size) {
      return this.lineHeight * size;
   }

   public float width(String text, float size) {
      int prevChar = -1;
      float width = 0.0F;
      int len = text.length();

      for (int i = 0; i < text.length(); i++) {
         int _char = text.charAt(i);
         if (_char == 167 && i + 1 < len) {
            i++;
            prevChar = -1;
         } else {
            MsdfGlyph glyph = this.glyphMap.get(_char);
            if (glyph != null) {
               Map<Integer, Float> kerning = this.kerningMap.get(prevChar);
               if (kerning != null) {
                  width += kerning.getOrDefault(_char, 0.0F) * size;
               }

               width += glyph.getAdvance() * size;
               prevChar = _char;
            }
         }
      }

      return width;
   }

   private static MsdfFontData loadData(class_3300 manager, String path) {
      try {
         MsdfFontData var4;
         try (
            InputStream stream = getStream(manager, path);
            InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
         ) {
            var4 = (MsdfFontData)new Gson().fromJson(reader, MsdfFontData.class);
         }

         return var4;
      } catch (Exception var10) {
         var10.printStackTrace();
         return null;
      }
   }

   private static InputStream getStream(class_3300 manager, String path) throws IOException {
      class_2960 location = resolveLocation(manager, path);
      return manager.method_14486(location).orElseThrow(() -> new IOException("Resource not found: " + location)).method_14482();
   }

   private static class_2960 resolveLocation(class_3300 manager, String path) throws IOException {
      if (path.contains(":")) {
         class_2960 direct = class_2960.method_60654(path);
         if (manager.method_14486(direct).isPresent()) {
            return direct;
         }
         throw new IOException("Resource not found: " + direct);
      }

      for (String namespace : FALLBACK_NAMESPACES) {
         class_2960 loc = class_2960.method_60655(namespace, path);
         if (manager.method_14486(loc).isPresent()) {
            return loc;
         }
      }

      // As a last resort, preserve old behavior but with a better error.
      class_2960 primary = class_2960.method_60655(PRIMARY_NAMESPACE, path);
      throw new IOException("Resource not found in any namespace: " + primary);
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public int getTextureId() {
      return this.textureId;
   }

   @Generated
   public float getRange() {
      return this.range;
   }

   @Generated
   public float getAscender() {
      return this.ascender;
   }

   @Generated
   public float getDescender() {
      return this.descender;
   }

   @Generated
   public float getLineHeight() {
      return this.lineHeight;
   }

   @Generated
   public Map<Integer, MsdfGlyph> getGlyphMap() {
      return this.glyphMap;
   }

   @Generated
   public Map<Integer, Map<Integer, Float>> getKerningMap() {
      return this.kerningMap;
   }

   @Generated
   public float getAtlasWidth() {
      return this.atlasWidth;
   }

   @Generated
   public float getAtlasHeight() {
      return this.atlasHeight;
   }

   @Generated
   private MsdfFont(
      String name,
      int textureId,
      float range,
      float ascender,
      float descender,
      float lineHeight,
      Map<Integer, MsdfGlyph> glyphMap,
      Map<Integer, Map<Integer, Float>> kerningMap,
      float atlasWidth,
      float atlasHeight
   ) {
      this.name = name;
      this.textureId = textureId;
      this.range = range;
      this.ascender = ascender;
      this.descender = descender;
      this.lineHeight = lineHeight;
      this.glyphMap = glyphMap;
      this.kerningMap = kerningMap;
      this.atlasWidth = atlasWidth;
      this.atlasHeight = atlasHeight;
   }
}
