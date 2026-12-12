package com.superlauncher.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Persists and manages all launcher customization settings and saved UI presets
 * locally using SharedPreferences and lightweight JSON serialization.
 */
public class SettingsManager {

    private static final String PREFS_NAME = "super_launcher_settings_prefs";
    private static final String KEY_LAUNCHER_SETTINGS = "launcher_settings_json";
    private static final String KEY_UI_PRESETS = "saved_ui_presets_json";

    private static volatile SettingsManager instance;

    private final Context appContext;
    private final SharedPreferences prefs;
    private LauncherSettingsModel cachedSettings;

    private SettingsManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static SettingsManager getInstance(Context context) {
        if (instance == null) {
            synchronized (SettingsManager.class) {
                if (instance == null) {
                    instance = new SettingsManager(context);
                }
            }
        }
        return instance;
    }

    public synchronized LauncherSettingsModel getSettings() {
        if (cachedSettings == null) {
            String json = prefs.getString(KEY_LAUNCHER_SETTINGS, null);
            if (json != null && !json.isEmpty()) {
                try {
                    cachedSettings = LauncherSettingsModel.fromJson(new JSONObject(json));
                } catch (JSONException e) {
                    cachedSettings = new LauncherSettingsModel();
                }
            } else {
                cachedSettings = new LauncherSettingsModel();
            }
        }
        return cachedSettings;
    }

    public synchronized void saveSettings(LauncherSettingsModel settings) {
        if (settings == null) {
            return;
        }
        this.cachedSettings = settings.copy();
        prefs.edit().putString(KEY_LAUNCHER_SETTINGS, this.cachedSettings.toJson().toString()).apply();
    }

    public synchronized void resetToDefaults() {
        LauncherSettingsModel defaults = new LauncherSettingsModel();
        saveSettings(defaults);
    }

    // =========================================================================
    // SAVED UI PRESETS
    // =========================================================================

    public List<UiPresetModel> getSavedPresets() {
        List<UiPresetModel> list = new ArrayList<>();
        String json = prefs.getString(KEY_UI_PRESETS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj != null) {
                    list.add(UiPresetModel.fromJson(obj));
                }
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public UiPresetModel saveCurrentAsPreset(String presetName) {
        ThemeManager themeManager = ThemeManager.getInstance(appContext);
        ThemeModel activeTheme = themeManager.getActiveTheme();
        LauncherSettingsModel currentSettings = getSettings().copy();

        String cleanName = presetName != null ? presetName.trim() : "";
        if (cleanName.isEmpty()) {
            cleanName = "Setup " + (getSavedPresets().size() + 1);
        }

        UiPresetModel preset = new UiPresetModel(
                "preset_" + System.currentTimeMillis(),
                cleanName,
                System.currentTimeMillis(),
                activeTheme.getId(),
                activeTheme.getName(),
                themeManager.getNightMode(),
                activeTheme.copy(),
                currentSettings
        );

        List<UiPresetModel> existing = getSavedPresets();
        existing.add(0, preset);
        persistPresets(existing);
        return preset;
    }

    public void applyPreset(UiPresetModel preset) {
        if (preset == null) {
            return;
        }
        ThemeManager themeManager = ThemeManager.getInstance(appContext);

        // Restore theme (if custom theme was deleted, re-save snapshot so preset still works!)
        ThemeModel existingTheme = themeManager.findThemeById(preset.getThemeId());
        if (existingTheme != null) {
            themeManager.applyTheme(existingTheme.getId());
        } else if (preset.getThemeSnapshot() != null) {
            ThemeModel restored = preset.getThemeSnapshot().copy();
            if (restored.isCustom()) {
                themeManager.saveCustomTheme(restored);
            }
            themeManager.applyTheme(restored.getId());
        }

        themeManager.setNightMode(preset.getNightMode());
        saveSettings(preset.getSettings());
    }

    public void deletePreset(String presetId) {
        if (presetId == null) {
            return;
        }
        List<UiPresetModel> existing = getSavedPresets();
        List<UiPresetModel> filtered = new ArrayList<>();
        for (UiPresetModel item : existing) {
            if (!presetId.equals(item.getId())) {
                filtered.add(item);
            }
        }
        persistPresets(filtered);
    }

    private void persistPresets(List<UiPresetModel> list) {
        JSONArray array = new JSONArray();
        for (UiPresetModel model : list) {
            try {
                array.put(model.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_UI_PRESETS, array.toString()).apply();
    }
}
