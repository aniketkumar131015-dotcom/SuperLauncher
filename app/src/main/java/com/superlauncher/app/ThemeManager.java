package com.superlauncher.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatDelegate;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Central singleton theme engine managing preset themes, custom themes,
 * favorites, Light/Dark/System/Auto mode, and consistent UI styling helpers.
 */
public class ThemeManager {

    public static final int NIGHT_MODE_LIGHT = 0;
    public static final int NIGHT_MODE_DARK = 1;
    public static final int NIGHT_MODE_SYSTEM = 2;
    public static final int NIGHT_MODE_AUTO_SCHEDULE = 3;

    private static final String PREFS_NAME = "super_launcher_theme_prefs";
    private static final String KEY_ACTIVE_THEME_ID = "active_theme_id";
    private static final String KEY_FAVORITES = "favorite_theme_ids";
    private static final String KEY_CUSTOM_THEMES = "custom_themes_json";
    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final String KEY_AUTO_START_HOUR = "auto_dark_start_hour";
    private static final String KEY_AUTO_END_HOUR = "auto_dark_end_hour";

    private static volatile ThemeManager instance;

    private final Context appContext;
    private final SharedPreferences prefs;

    private ThemeManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static ThemeManager getInstance(Context context) {
        if (instance == null) {
            synchronized (ThemeManager.class) {
                if (instance == null) {
                    instance = new ThemeManager(context);
                }
            }
        }
        return instance;
    }

    public List<ThemeModel> getPresetThemes() {
        return ThemeRepository.getPresetThemes();
    }

    public List<ThemeModel> getCustomThemes() {
        List<ThemeModel> result = new ArrayList<>();
        String json = prefs.getString(KEY_CUSTOM_THEMES, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj != null) {
                    ThemeModel model = ThemeModel.fromJson(obj);
                    model.setCustom(true);
                    model.setCategory(ThemeRepository.CAT_CUSTOM);
                    result.add(model);
                }
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public List<ThemeModel> getAllThemes() {
        List<ThemeModel> all = new ArrayList<>();
        all.addAll(getCustomThemes());
        all.addAll(getPresetThemes());
        return all;
    }

    public Set<String> getFavoriteIds() {
        Set<String> stored = prefs.getStringSet(KEY_FAVORITES, null);
        if (stored == null) {
            return new HashSet<>();
        }
        return new HashSet<>(stored);
    }

    public boolean isFavorite(String themeId) {
        return themeId != null && getFavoriteIds().contains(themeId);
    }

    public boolean toggleFavorite(String themeId) {
        if (themeId == null) {
            return false;
        }
        Set<String> favs = getFavoriteIds();
        boolean nowFavorite;
        if (favs.contains(themeId)) {
            favs.remove(themeId);
            nowFavorite = false;
        } else {
            favs.add(themeId);
            nowFavorite = true;
        }
        prefs.edit().putStringSet(KEY_FAVORITES, favs).apply();
        return nowFavorite;
    }

    public List<ThemeModel> getFavoriteThemes() {
        Set<String> favIds = getFavoriteIds();
        List<ThemeModel> result = new ArrayList<>();
        for (ThemeModel theme : getAllThemes()) {
            if (favIds.contains(theme.getId())) {
                result.add(theme);
            }
        }
        return result;
    }

    public ThemeModel findThemeById(String id) {
        if (id == null) {
            return null;
        }
        for (ThemeModel custom : getCustomThemes()) {
            if (id.equals(custom.getId())) {
                return custom;
            }
        }
        return ThemeRepository.findPresetById(id);
    }

    public String getActiveThemeId() {
        return prefs.getString(KEY_ACTIVE_THEME_ID, "ios_cupertino_mist");
    }

    public ThemeModel getActiveTheme() {
        ThemeModel found = findThemeById(getActiveThemeId());
        if (found != null) {
            return found;
        }
        List<ThemeModel> presets = getPresetThemes();
        return presets.isEmpty() ? new ThemeModel() : presets.get(0);
    }

    public void applyTheme(String themeId) {
        if (themeId == null) {
            return;
        }
        prefs.edit().putString(KEY_ACTIVE_THEME_ID, themeId).apply();
    }

    public void saveCustomTheme(ThemeModel theme) {
        if (theme == null) {
            return;
        }
        theme.setCustom(true);
        theme.setCategory(ThemeRepository.CAT_CUSTOM);
        if (theme.getId() == null || theme.getId().trim().isEmpty()) {
            theme.setId("custom_" + System.currentTimeMillis());
        }

        List<ThemeModel> existing = getCustomThemes();
        boolean updated = false;
        for (int i = 0; i < existing.size(); i++) {
            if (existing.get(i).getId().equals(theme.getId())) {
                existing.set(i, theme);
                updated = true;
                break;
            }
        }
        if (!updated) {
            existing.add(0, theme);
        }
        persistCustomThemes(existing);
    }

    public void deleteCustomTheme(String themeId) {
        if (themeId == null) {
            return;
        }
        List<ThemeModel> existing = getCustomThemes();
        List<ThemeModel> filtered = new ArrayList<>();
        for (ThemeModel item : existing) {
            if (!themeId.equals(item.getId())) {
                filtered.add(item);
            }
        }
        persistCustomThemes(filtered);

        if (themeId.equals(getActiveThemeId())) {
            applyTheme("ios_cupertino_mist");
        }
        Set<String> favs = getFavoriteIds();
        if (favs.remove(themeId)) {
            prefs.edit().putStringSet(KEY_FAVORITES, favs).apply();
        }
    }

    private void persistCustomThemes(List<ThemeModel> list) {
        JSONArray array = new JSONArray();
        for (ThemeModel model : list) {
            try {
                array.put(model.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_CUSTOM_THEMES, array.toString()).apply();
    }

    // =========================================================================
    // LIGHT MODE, DARK MODE & AUTOMATIC SWITCHING FOUNDATION
    // =========================================================================

    public int getNightMode() {
        return prefs.getInt(KEY_NIGHT_MODE, NIGHT_MODE_SYSTEM);
    }

    public void setNightMode(int mode) {
        prefs.edit().putInt(KEY_NIGHT_MODE, mode).apply();
        applyNightMode();
    }

    public int getAutoDarkStartHour() {
        return prefs.getInt(KEY_AUTO_START_HOUR, 19);
    }

    public int getAutoDarkEndHour() {
        return prefs.getInt(KEY_AUTO_END_HOUR, 7);
    }

    public void setAutoDarkSchedule(int startHour, int endHour) {
        prefs.edit()
                .putInt(KEY_AUTO_START_HOUR, Math.max(0, Math.min(23, startHour)))
                .putInt(KEY_AUTO_END_HOUR, Math.max(0, Math.min(23, endHour)))
                .apply();
        if (getNightMode() == NIGHT_MODE_AUTO_SCHEDULE) {
            applyNightMode();
        }
    }

    public void applyNightMode() {
        int mode = getNightMode();
        switch (mode) {
            case NIGHT_MODE_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case NIGHT_MODE_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case NIGHT_MODE_AUTO_SCHEDULE:
                if (isCurrentlyScheduledDark()) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
                break;
            case NIGHT_MODE_SYSTEM:
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }

    public boolean isCurrentlyScheduledDark() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int start = getAutoDarkStartHour();
        int end = getAutoDarkEndHour();
        if (start > end) {
            return hour >= start || hour < end;
        } else if (start < end) {
            return hour >= start && hour < end;
        }
        return false;
    }

    public boolean isSystemInDarkMode(Context context) {
        int nightFlags = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightFlags == Configuration.UI_MODE_NIGHT_YES;
    }

    public boolean isEffectiveDarkMode(Context context) {
        int mode = getNightMode();
        if (mode == NIGHT_MODE_DARK) {
            return true;
        }
        if (mode == NIGHT_MODE_LIGHT) {
            return false;
        }
        if (mode == NIGHT_MODE_AUTO_SCHEDULE) {
            return isCurrentlyScheduledDark();
        }
        return isSystemInDarkMode(context);
    }

    /**
     * Returns a display-adapted copy of the active theme that respects Light/Dark mode
     * overrides while keeping the user's primary/accent personality intact.
     */
    public ThemeModel getDisplayTheme(Context context) {
        ThemeModel base = getActiveTheme().copy();
        int nightMode = getNightMode();
        if (nightMode == NIGHT_MODE_LIGHT && base.isDark()) {
            base.setDark(false);
            base.setBackgroundColor(Color.parseColor("#F3F5F9"));
            base.setSurfaceColor(Color.parseColor("#FFFFFF"));
            base.setTextPrimaryColor(Color.parseColor("#111827"));
            base.setTextSecondaryColor(Color.parseColor("#6B7280"));
            if (base.isGradient()) {
                base.setGradientColors(new int[]{
                        blendColors(base.getPrimaryColor(), Color.WHITE, 0.86f),
                        blendColors(base.getSecondaryColor(), Color.WHITE, 0.82f)
                });
            }
        } else if (nightMode == NIGHT_MODE_DARK && !base.isDark()) {
            base.setDark(true);
            base.setBackgroundColor(Color.parseColor("#0D1017"));
            base.setSurfaceColor(Color.parseColor("#181C26"));
            base.setTextPrimaryColor(Color.parseColor("#F8FAFC"));
            base.setTextSecondaryColor(Color.parseColor("#94A3B8"));
            if (base.isGradient()) {
                base.setGradientColors(new int[]{
                        blendColors(base.getPrimaryColor(), Color.BLACK, 0.78f),
                        blendColors(base.getSecondaryColor(), Color.BLACK, 0.82f)
                });
            }
        } else if ((nightMode == NIGHT_MODE_SYSTEM || nightMode == NIGHT_MODE_AUTO_SCHEDULE)
                && isEffectiveDarkMode(context) && !base.isDark()) {
            base.setDark(true);
            base.setBackgroundColor(Color.parseColor("#0D1017"));
            base.setSurfaceColor(Color.parseColor("#181C26"));
            base.setTextPrimaryColor(Color.parseColor("#F8FAFC"));
            base.setTextSecondaryColor(Color.parseColor("#94A3B8"));
        }
        return base;
    }

    public String getNightModeLabel() {
        switch (getNightMode()) {
            case NIGHT_MODE_LIGHT:
                return "Light Mode";
            case NIGHT_MODE_DARK:
                return "Dark Mode";
            case NIGHT_MODE_AUTO_SCHEDULE:
                return "Auto (" + getAutoDarkStartHour() + ":00 - " + getAutoDarkEndHour() + ":00)";
            case NIGHT_MODE_SYSTEM:
            default:
                return "System Default";
        }
    }

    // =========================================================================
    // REUSABLE DRAWABLE & CONTRAST HELPERS (API 21+)
    // =========================================================================

    public Drawable createThemeBackgroundDrawable(ThemeModel theme) {
        if (theme.isGradient()) {
            GradientDrawable.Orientation orientation = angleToOrientation(theme.getGradientAngle());
            GradientDrawable gd = new GradientDrawable(orientation, theme.getGradientColors());
            gd.setCornerRadius(0f);
            return gd;
        }
        GradientDrawable solid = new GradientDrawable();
        solid.setColor(theme.getBackgroundColor());
        return solid;
    }

    public GradientDrawable createRoundedDrawable(int fillColor, int strokeColor, float radiusPx, int strokeWidthPx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            gd.setStroke(strokeWidthPx, strokeColor);
        }
        return gd;
    }

    public GradientDrawable createGlassSurface(int surfaceColor, int alphaPercent, int strokeColor, float radiusPx, int strokePx) {
        int clamped = Math.max(0, Math.min(100, alphaPercent));
        int alpha = Math.round((clamped / 100f) * 255f);
        int translucent = Color.argb(alpha, Color.red(surfaceColor), Color.green(surfaceColor), Color.blue(surfaceColor));
        return createRoundedDrawable(translucent, strokeColor, radiusPx, strokePx);
    }

    public GradientDrawable.Orientation angleToOrientation(int angle) {
        int norm = ((angle % 360) + 360) % 360;
        if (norm < 23 || norm >= 338) return GradientDrawable.Orientation.LEFT_RIGHT;
        if (norm < 68) return GradientDrawable.Orientation.BL_TR;
        if (norm < 113) return GradientDrawable.Orientation.BOTTOM_TOP;
        if (norm < 158) return GradientDrawable.Orientation.BR_TL;
        if (norm < 203) return GradientDrawable.Orientation.RIGHT_LEFT;
        if (norm < 248) return GradientDrawable.Orientation.TR_BL;
        if (norm < 293) return GradientDrawable.Orientation.TOP_BOTTOM;
        return GradientDrawable.Orientation.TL_BR;
    }

    public static int blendColors(int colorA, int colorB, float ratioB) {
        float inverse = 1f - ratioB;
        int a = Math.round(Color.alpha(colorA) * inverse + Color.alpha(colorB) * ratioB);
        int r = Math.round(Color.red(colorA) * inverse + Color.red(colorB) * ratioB);
        int g = Math.round(Color.green(colorA) * inverse + Color.green(colorB) * ratioB);
        int b = Math.round(Color.blue(colorA) * inverse + Color.blue(colorB) * ratioB);
        return Color.argb(a, r, g, b);
    }

    public static int withAlpha(int color, int alpha0to255) {
        return Color.argb(
                Math.max(0, Math.min(255, alpha0to255)),
                Color.red(color),
                Color.green(color),
                Color.blue(color)
        );
    }

    public static double calculateRelativeLuminance(int color) {
        double r = linearizeChannel(Color.red(color) / 255.0);
        double g = linearizeChannel(Color.green(color) / 255.0);
        double b = linearizeChannel(Color.blue(color) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearizeChannel(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static double getContrastRatio(int color1, int color2) {
        double l1 = calculateRelativeLuminance(color1);
        double l2 = calculateRelativeLuminance(color2);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    public static int getReadableTextColor(int backgroundColor) {
        return calculateRelativeLuminance(backgroundColor) > 0.42
                ? Color.parseColor("#111827")
                : Color.parseColor("#FFFFFF");
    }

    public static void applyStatusBarStyling(Activity activity, ThemeModel theme) {
        if (activity == null || theme == null) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        int barColor = theme.isGradient() ? theme.getGradientColors()[0] : theme.getBackgroundColor();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(barColor);
            window.setNavigationBarColor(theme.getBackgroundColor());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = window.getDecorView();
            int flags = decor.getSystemUiVisibility();
            boolean lightBg = calculateRelativeLuminance(barColor) > 0.48;
            if (lightBg) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            } else {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    public static int dpToPx(Context context, float dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }
}
