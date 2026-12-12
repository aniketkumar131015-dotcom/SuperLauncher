package com.superlauncher.app;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Snapshot of a complete Super Launcher appearance setup (theme + night mode + customization settings)
 * saved locally under a user-defined name.
 */
public class UiPresetModel {

    private String id;
    private String name;
    private long createdAt;
    private String themeId;
    private String themeName;
    private int nightMode;
    private ThemeModel themeSnapshot;
    private LauncherSettingsModel settings;

    public UiPresetModel() {
        this.id = "preset_" + System.currentTimeMillis();
        this.name = "My Setup";
        this.createdAt = System.currentTimeMillis();
        this.nightMode = ThemeManager.NIGHT_MODE_SYSTEM;
        this.settings = new LauncherSettingsModel();
    }

    public UiPresetModel(
            String id,
            String name,
            long createdAt,
            String themeId,
            String themeName,
            int nightMode,
            ThemeModel themeSnapshot,
            LauncherSettingsModel settings
    ) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.themeId = themeId;
        this.themeName = themeName;
        this.nightMode = nightMode;
        this.themeSnapshot = themeSnapshot;
        this.settings = settings != null ? settings : new LauncherSettingsModel();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getThemeId() {
        return themeId;
    }

    public void setThemeId(String themeId) {
        this.themeId = themeId;
    }

    public String getThemeName() {
        return themeName;
    }

    public void setThemeName(String themeName) {
        this.themeName = themeName;
    }

    public int getNightMode() {
        return nightMode;
    }

    public void setNightMode(int nightMode) {
        this.nightMode = nightMode;
    }

    public ThemeModel getThemeSnapshot() {
        return themeSnapshot;
    }

    public void setThemeSnapshot(ThemeModel themeSnapshot) {
        this.themeSnapshot = themeSnapshot;
    }

    public LauncherSettingsModel getSettings() {
        return settings;
    }

    public void setSettings(LauncherSettingsModel settings) {
        this.settings = settings;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("name", name);
        obj.put("createdAt", createdAt);
        obj.put("themeId", themeId);
        obj.put("themeName", themeName);
        obj.put("nightMode", nightMode);
        if (themeSnapshot != null) {
            obj.put("themeSnapshot", themeSnapshot.toJson());
        }
        if (settings != null) {
            obj.put("settings", settings.toJson());
        }
        return obj;
    }

    public static UiPresetModel fromJson(JSONObject obj) {
        if (obj == null) {
            return new UiPresetModel();
        }
        String id = obj.optString("id", "preset_" + System.currentTimeMillis());
        String name = obj.optString("name", "Saved Setup");
        long createdAt = obj.optLong("createdAt", System.currentTimeMillis());
        String themeId = obj.optString("themeId", "ios_cupertino_mist");
        String themeName = obj.optString("themeName", "Cupertino Mist");
        int nightMode = obj.optInt("nightMode", ThemeManager.NIGHT_MODE_SYSTEM);
        JSONObject themeObj = obj.optJSONObject("themeSnapshot");
        ThemeModel snapshot = themeObj != null ? ThemeModel.fromJson(themeObj) : null;
        LauncherSettingsModel settings = LauncherSettingsModel.fromJson(obj.optJSONObject("settings"));
        return new UiPresetModel(id, name, createdAt, themeId, themeName, nightMode, snapshot, settings);
    }
}
