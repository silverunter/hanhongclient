package com.hanhong.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.hanhong.client.HanHongClient;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.ColorSetting;
import com.hanhong.client.setting.ModeSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("hanhongclient").resolve("config.json");
    }

    public static void save() {
        if (HanHongClient.modules() == null) {
            return;
        }
        JsonObject root = new JsonObject();
        JsonObject modulesJson = new JsonObject();

        for (Module module : HanHongClient.modules().all()) {
            JsonObject moduleJson = new JsonObject();
            moduleJson.addProperty("enabled", module.isEnabled());
            moduleJson.addProperty("key", module.getKey());

            JsonObject settingsJson = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settingsJson.add(setting.getName(), toJson(setting));
            }
            moduleJson.add("settings", settingsJson);
            modulesJson.add(module.getName(), moduleJson);
        }

        root.add("modules", modulesJson);
        root.addProperty("version", HanHongClient.VERSION);

        try {
            Path path = configPath();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root));
        } catch (Exception e) {
            HanHongClient.LOGGER.error("[HanHong] failed to save config", e);
        }
    }

    public static void load() {
        if (HanHongClient.modules() == null) {
            return;
        }
        Path path = configPath();
        if (!Files.exists(path)) {
            return;
        }
        try {
            JsonObject root = GSON.fromJson(Files.readString(path), JsonObject.class);
            if (root == null || !root.has("modules")) {
                return;
            }
            JsonObject modulesJson = root.getAsJsonObject("modules");
            for (Module module : HanHongClient.modules().all()) {
                if (!modulesJson.has(module.getName())) {
                    continue;
                }
                JsonObject moduleJson = modulesJson.getAsJsonObject(module.getName());
                if (moduleJson.has("key")) {
                    module.setKey(moduleJson.get("key").getAsInt());
                }
                if (moduleJson.has("settings")) {
                    JsonObject settingsJson = moduleJson.getAsJsonObject("settings");
                    for (Setting<?> setting : module.getSettings()) {
                        if (settingsJson.has(setting.getName())) {
                            apply(setting, settingsJson.get(setting.getName()));
                        }
                    }
                }
                if (moduleJson.has("enabled") && moduleJson.get("enabled").getAsBoolean()) {
                    module.setEnabled(true);
                }
            }
        } catch (Exception e) {
            HanHongClient.LOGGER.error("[HanHong] failed to load config", e);
        }
    }

    private static JsonElement toJson(Setting<?> setting) {
        Object value = setting.getValue();
        if (value instanceof Boolean bool) {
            return new JsonPrimitive(bool);
        }
        if (value instanceof Number number) {
            return new JsonPrimitive(number);
        }
        if (value instanceof String string) {
            return new JsonPrimitive(string);
        }
        return JsonNull.INSTANCE;
    }

    private static void apply(Setting<?> setting, JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        try {
            if (setting instanceof BooleanSetting bool) {
                bool.setValue(element.getAsBoolean());
            } else if (setting instanceof NumberSetting number) {
                number.setValue(element.getAsDouble());
            } else if (setting instanceof ModeSetting mode) {
                String value = element.getAsString();
                if (mode.getModes().contains(value)) {
                    mode.setValue(value);
                }
            } else if (setting instanceof ColorSetting color) {
                color.setValue(element.getAsInt());
            }
        } catch (Exception ignored) {
            // A malformed entry should never prevent the rest of the config from loading.
        }
    }
}
