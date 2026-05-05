package dev.ethane.feature.scripting.registry;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import dev.ethane.feature.scripting.Script;
import dev.ethane.feature.scripting.wrapper.module.LuaModule;
import dev.ethane.utils.math.Measurement;
import dev.ethane.utils.misc.ChatUtil;
import lombok.Generated;
import net.minecraft.class_310;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScriptRepository implements IScriptRepository<Script> {
   @Generated
   private static final Logger log = LogManager.getLogger(ScriptRepository.class);
   public static final String API_VERSION = "1.0.0";
   private final Map<String, Script> scriptMap = new ConcurrentHashMap<>();
   private File directory;

   @Override
   public void init() {
      this.directory = new File(class_310.method_1551().field_1697, File.separator + "ethane" + File.separator + "scripts" + File.separator);
      if (!this.directory.exists()) {
         boolean result = this.directory.mkdir();
         log.info("Created {} {}", this.directory, result ? "successfully" : "unsuccessfully");
      }

      log.info("Loading scripts from {}", this.directory);
      this.loadScripts();
   }

   public void loadScripts() {
      this.unloadScripts();
      File[] files = this.directory.listFiles();
      if (files != null && files.length != 0) {
         for (File file : files) {
            if (file.getName().endsWith(".lua")) {
               this.loadScript(file);
            }
         }
      } else {
         log.info("No scripts to load");
      }
   }

   public void loadScript(File file) {
      try {
         Measurement.begin(() -> this.add(new Script(file)), log, "Script " + file.getName() + " evaluated in {}");
      } catch (Exception var3) {
         ChatUtil.sendErrorMessage("Failed to load script " + file.getName() + ": " + var3.getMessage());
         log.error("Failed to load a script from file {}", file);
         var3.printStackTrace();
      }
   }

   public void unloadScripts() {
      for (Script script : this.scriptMap.values()) {
         this.unloadScript(script);
      }
   }

   public void unloadScript(Script script) {
      Measurement.begin(() -> this.remove(script), log, "Unloaded script file " + script.getFile() + " in {}");
   }

   public void reloadScript(Script script) {
      File file = script.getFile();
      this.unloadScript(script);
      this.loadScript(file);
   }

   public Script get(String name) {
      return this.scriptMap.getOrDefault(name, null);
   }

   public void add(Script... elements) {
      for (Script script : elements) {
         Script existing = this.scriptMap.get(script.getName());
         List<String> enabledModuleIds = new ArrayList<>();
         if (existing != null) {
            for (LuaModule module : existing.getModules()) {
               if (module.isEnabled()) {
                  enabledModuleIds.add(module.getId());
               }
            }

            existing.unload();
         }

         script.load();

         for (String id : enabledModuleIds) {
            for (LuaModule modulex : script.getModules()) {
               if (modulex.getId().equals(id)) {
                  modulex.setEnabled(true);
               }
            }
         }

         this.scriptMap.put(script.getName(), script);
      }
   }

   public void remove(Script... elements) {
      for (Script script : elements) {
         script.unload();
         this.scriptMap.remove(script.getName());
      }
   }

   @Override
   public int size() {
      return this.scriptMap.size();
   }

   @Override
   public Collection<Script> values() {
      return this.scriptMap.values();
   }
}
