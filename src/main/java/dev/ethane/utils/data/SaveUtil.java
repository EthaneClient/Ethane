package dev.ethane.utils.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.internal.LinkedTreeMap;
import com.ibm.icu.impl.Pair;
import java.awt.Color;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import dev.ethane.Ethane;
import dev.ethane.feature.binding.BindingService;
import dev.ethane.feature.binding.IBindable;
import dev.ethane.feature.binding.type.InputType;
import dev.ethane.feature.drag.DraggableComponent;
import dev.ethane.feature.module.Module;
import dev.ethane.feature.module.UnknownModuleException;
import dev.ethane.feature.module.property.Property;
import net.minecraft.class_310;

public final class SaveUtil {
   private static final ExecutorService SAVE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
      Thread thread = new Thread(r, "Ethane-Save-Thread");
      thread.setDaemon(true);
      return thread;
   });
   public static final File DIRECTORY = new File(class_310.method_1551().field_1697, File.separator + "ethane" + File.separator);
   private static final Gson GSON = new GsonBuilder().registerTypeAdapter(Color.class, new JsonSerializer<Color>() {
      public JsonElement serialize(Color src, Type typeOfSrc, JsonSerializationContext context) {
         return new JsonPrimitive(src.getRGB());
      }
   }).registerTypeAdapter(Color.class, new JsonDeserializer<Color>() {
      public Color deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
         return new Color(json.getAsInt(), true);
      }
   }).excludeFieldsWithoutExposeAnnotation().create();
   private static volatile boolean dirty = false;
   private static final BindingService BINDING_SERVICE = Ethane.getInstance().getBindRepository().getBindingService();

   public static void markDirty() {
      dirty = true;
   }

   public static boolean isDirty() {
      return dirty;
   }

   public static void saveAll() {
      if (isDirty()) {
         saveConfig();
         saveBindings();
         saveDraggables();
         dirty = false;
      }
   }

   public static void saveAllAsync() {
      if (isDirty()) {
         SAVE_EXECUTOR.execute(SaveUtil::saveAll);
      }
   }

   public static void saveBindings() {
      try {
         if (!DIRECTORY.exists()) {
            DIRECTORY.mkdir();
         }

         File file = new File(DIRECTORY, "bindings.json");
         JsonArray bindingsArray = new JsonArray();

         for (Pair<Integer, InputType> binding : BINDING_SERVICE.getBindingMap().keySet()) {
            JsonObject bindingJson = new JsonObject();
            bindingJson.addProperty("keyCode", (Number)binding.first);
            JsonArray bindablesArray = new JsonArray();

            for (IBindable bindable : BINDING_SERVICE.getBindingMap().get(binding)) {
               if (bindable instanceof Module module) {
                  JsonObject moduleJson = new JsonObject();
                  moduleJson.addProperty("module", module.getId());
                  bindablesArray.add(moduleJson);
               }
            }

            bindingJson.add("bindables", bindablesArray);
            bindingsArray.add(bindingJson);
         }

         Files.writeString(file.toPath(), GSON.toJson(bindingsArray));
      } catch (Exception var10) {
         var10.printStackTrace();
      }
   }

   public static void loadBindings() {
      try (FileReader reader = new FileReader(new File(DIRECTORY, "bindings.json"))) {
         for (JsonElement bindingElement : JsonParser.parseReader(reader).getAsJsonArray()) {
            JsonObject bindingJson = bindingElement.getAsJsonObject();
            int keyCode = bindingJson.get("keyCode").getAsInt();
            InputType inputType = keyCode < 10 ? InputType.MOUSE : InputType.KEYBOARD;

            for (JsonElement bindableElement : bindingJson.getAsJsonArray("bindables")) {
               JsonObject bindableJson = bindableElement.getAsJsonObject();
               if (bindableJson.has("module")) {
                  String moduleID = bindableJson.get("module").getAsString();
                  Module module = Ethane.getInstance().getModuleRepository().getModule(moduleID);
                  BINDING_SERVICE.register(keyCode, module, inputType);
               }
            }
         }
      } catch (UnknownModuleException | IOException var15) {
         var15.printStackTrace();
      }
   }

   public static void saveConfig() {
      try {
         if (!DIRECTORY.exists()) {
            DIRECTORY.mkdir();
         }

         File file = new File(DIRECTORY, "config.json");
         Files.writeString(file.toPath(), GSON.toJson(Ethane.getInstance().getModuleRepository().getModules()));
      } catch (Exception var1) {
         var1.printStackTrace();
      }
   }

   public static void loadConfig() {
      loadConfig("config.json");
   }

   public static void loadConfig(String jsonString) {
      try {
         if (!jsonString.trim().startsWith("{") && !jsonString.trim().startsWith("[")) {
            File file = new File(DIRECTORY, jsonString);
            if (file.exists()) {
               jsonString = Files.readString(file.toPath());
            }
         }

         for (Object jsonModuleObj : (List)GSON.fromJson(jsonString, List.class)) {
            LinkedTreeMap<?, ?> jsonModule = (LinkedTreeMap<?, ?>)jsonModuleObj;
            String jsonModuleID = (String)jsonModule.get("name");
            Boolean jsonEnabled = (Boolean)jsonModule.get("enabled");
            Boolean jsonVisible = (Boolean)jsonModule.get("visible");
            List<?> jsonProperties = (List<?>)jsonModule.get("properties");

            for (Module clientModule : Ethane.getInstance().getModuleRepository().getModules()) {
               if (jsonModuleID.equals(clientModule.getId())) {
                  if (jsonEnabled != null && jsonEnabled != clientModule.isEnabled()) {
                     clientModule.setEnabled(jsonEnabled);
                  }

                  if (jsonVisible != null && jsonVisible != clientModule.isVisible()) {
                     clientModule.setVisible(jsonVisible);
                  }

                  for (Object jsonPropertyObj : jsonProperties) {
                     LinkedTreeMap<?, ?> jsonProperty = (LinkedTreeMap<?, ?>)jsonPropertyObj;
                     String propertyName = (String)jsonProperty.get("name");
                     Object propertyValue = jsonProperty.get("value");

                     for (Property<?> clientProperty : clientModule.getPropertyList()) {
                        if (propertyName.equals(clientProperty.getId())) {
                           clientProperty.applyValue(propertyValue);
                        }
                     }
                  }
               }
            }
         }
      } catch (Exception var18) {
         var18.printStackTrace();
      }
   }

   public static void saveDraggables() {
      try {
         if (!DIRECTORY.exists()) {
            DIRECTORY.mkdir();
         }

         File file = new File(DIRECTORY, "draggables.json");
         JsonArray array = new JsonArray();

         for (DraggableComponent draggable : Ethane.getInstance().getDraggableRepository().getDraggables()) {
            JsonObject json = new JsonObject();
            json.addProperty("name", draggable.getName());
            json.addProperty("x", draggable.getX());
            json.addProperty("y", draggable.getY());
            array.add(json);
         }

         Files.writeString(file.toPath(), GSON.toJson(array));
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public static void loadDraggables() {
      try {
         File file = new File(DIRECTORY, "draggables.json");
         if (!file.exists()) {
            return;
         }

         for (JsonElement element : JsonParser.parseString(Files.readString(file.toPath())).getAsJsonArray()) {
            JsonObject json = element.getAsJsonObject();
            String name = json.get("name").getAsString();
            DraggableComponent draggable = Ethane.getInstance().getDraggableRepository().get(name);
            if (draggable != null) {
               if (json.has("x")) {
                  draggable.setX(json.get("x").getAsFloat());
               }

               if (json.has("y")) {
                  draggable.setY(json.get("y").getAsFloat());
               }
            }
         }
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }
}
