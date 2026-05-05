package dev.ethane.utils.data;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;

public class FileUtil {
   public static String readFile(File file) {
      try {
         if (file.exists() && file.isFile()) {
            InputStream is = Files.newInputStream(file.toPath());
            StringBuilder stringBuilder = new StringBuilder();

            int b;
            while ((b = is.read()) != -1) {
               stringBuilder.append((char)b);
            }

            is.close();
            return stringBuilder.toString();
         } else {
            return null;
         }
      } catch (Exception var4) {
         throw new RuntimeException(var4);
      }
   }
}
