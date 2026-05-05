package dev.ethane.feature.scripting;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.script.Bindings;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.script.SimpleBindings;
import dev.ethane.Ethane;
import dev.ethane.feature.scripting.wrapper.impl.LuaClientWrapper;
import dev.ethane.feature.scripting.wrapper.impl.LuaMathWrapper;
import dev.ethane.feature.scripting.wrapper.impl.LuaModuleWrapper;
import dev.ethane.feature.scripting.wrapper.impl.LuaModulesWrapper;
import dev.ethane.feature.scripting.wrapper.impl.LuaPlayerWrapper;
import dev.ethane.feature.scripting.wrapper.impl.LuaRenderWrapper;
import dev.ethane.feature.scripting.wrapper.impl.LuaWorldWrapper;
import dev.ethane.feature.scripting.wrapper.module.LuaModule;
import dev.ethane.utils.data.FileUtil;
import dev.ethane.utils.misc.ChatUtil;
import lombok.Generated;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.lib.LibFunction;
import org.luaj.vm2.script.LuaScriptEngine;

public class Script {
   @Generated
   private static final Logger log = LogManager.getLogger(Script.class);
   private static final String NAME_HEADER = "--name:";
   private final LuaScriptEngine scriptEngine;
   private final File file;
   private final String content;
   private final String name;
   private final List<LuaModule> modules = new ArrayList<>();

   public Script(File file) {
      if (!(new ScriptEngineManager().getEngineByName("luaj") instanceof LuaScriptEngine luaScriptEngine)) {
         throw new RuntimeException("Lua script engine could not be initialized");
      } else {
         this.scriptEngine = luaScriptEngine;
         this.populateEngine();
         this.file = file;
         this.content = FileUtil.readFile(file);
         if (this.content != null && !this.content.isEmpty()) {
            String discoveredName = null;

            for (String line : this.content.split("\n")) {
               if (line.startsWith("--name:")) {
                  discoveredName = line.substring("--name:".length()).trim();
                  break;
               }
            }

            if (discoveredName == null) {
               throw new RuntimeException("Script needs to have a name header!");
            } else {
               this.name = discoveredName.replace(" ", "");
            }
         } else {
            throw new RuntimeException("Script can't be an empty file!");
         }
      }
   }

   public void load() {
      try {
         this.scriptEngine.eval(this.content);
      } catch (ScriptException var2) {
         ChatUtil.sendErrorMessage("Failed to evaluate script " + this.name + ": " + var2.getMessage());
         log.error("Failed to evaluate script {}", this.name);
         var2.printStackTrace();
      }
   }

   public void unload() {
      for (LuaModule module : this.modules) {
         Ethane.getInstance().getModuleRepository().unregister(module);
      }

      this.modules.clear();
   }

   private void populateEngine() {
      Bindings bindings = new SimpleBindings();
      bindings.put("api_version", "1.0.0");
      bindings.put("client", new LuaClientWrapper());
      bindings.put("modules", new LuaModulesWrapper());
      bindings.put("render", new LuaRenderWrapper());
      bindings.put("player", new LuaPlayerWrapper());
      bindings.put("world", new LuaWorldWrapper());
      bindings.put("math", new LuaMathWrapper());
      this.scriptEngine.setBindings(bindings, 100);
      this.scriptEngine.put("registerModule", new LibFunction() {
         public LuaValue call(LuaValue name, LuaValue description, LuaValue category) {
            if (name.isstring() && description.isstring() && category.isstring()) {
               LuaModule module = new LuaModule(name.tojstring(), description.tojstring(), category.tojstring());
               Script.this.modules.add(module);
               Ethane.getInstance().getModuleRepository().register(module);
               return new LuaModuleWrapper(module);
            } else {
               return LuaValue.error("name, description and category need to be strings!");
            }
         }
      });
   }

   @Generated
   public LuaScriptEngine getScriptEngine() {
      return this.scriptEngine;
   }

   @Generated
   public File getFile() {
      return this.file;
   }

   @Generated
   public String getContent() {
      return this.content;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public List<LuaModule> getModules() {
      return this.modules;
   }
}
