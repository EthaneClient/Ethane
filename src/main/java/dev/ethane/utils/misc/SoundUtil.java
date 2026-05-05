package dev.ethane.utils.misc;

import java.io.BufferedInputStream;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import dev.ethane.Ethane;
import lombok.Generated;

public final class SoundUtil {
   public static void play(String name) {
      try {
         Clip clip = AudioSystem.getClip();

         try (InputStream is = Ethane.class.getClassLoader().getResourceAsStream("assets/ethane/sounds/" + name + ".wav")) {
            if (is == null) {
               throw new RuntimeException("Sound not found!");
            }

            AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(is));
            clip.open(ais);
            clip.start();
         }
      } catch (Exception var7) {
         throw new RuntimeException(var7);
      }
   }

   @Generated
   private SoundUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
