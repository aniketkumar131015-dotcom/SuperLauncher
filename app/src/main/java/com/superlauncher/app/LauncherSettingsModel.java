package com.superlauncher.app;

import android.graphics.Color;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Holds all Phase 1 launcher appearance and behavior customization settings.
 */
public class LauncherSettingsModel {

    // A. Home Screen
    public String homeBackgroundMode = "Theme"; // Theme, Custom Color, Soft Mesh, Editorial Paper
    public int homeCustomBgColor = Color.parseColor("#E8EEF7");
    public int homeGridColumns = 4; // 3..5
    public int homeGridRows = 5; // 4..6
    public int homeGridHorizontalSpacingDp = 14;
    public int homeGridVerticalSpacingDp = 16;
    public boolean homeShowPageIndicator = true;

    // B. App Icons
    public int iconSizeDp = 56; // 44..68
    public String iconShape = "Squircle"; // Squircle, Circle, Rounded, Soft Leaf
    public boolean iconShowLabels = true;
    public int iconLabelSizeSp = 12; // 10..15
    public int iconSpacingDp = 10; // 6..20
    public String iconPackStyle = "Adaptive Theme"; // Adaptive Theme, Glass Tint, Monochrome, Vibrant Fill

    // C. Dock
    public String dockStyle = "Floating Glass"; // Floating Glass, Full Bar, Minimal Pill, Hidden
    public String dockColorMode = "Surface"; // Surface, Primary Tint, Custom
    public int dockCustomColor = Color.parseColor("#FFFFFF");
    public int dockTransparencyPercent = 82; // 20..100
    public boolean dockBlurAppearance = true;
    public String dockSize = "Medium"; // Compact, Medium, Large
    public String dockPosition = "Floating Bottom"; // Floating Bottom, Anchored Bottom

    // D. Folders
    public String folderStyle = "Frosted Glass"; // Frosted Glass, Solid Card, Tinted Surface
    public String folderShape = "Squircle"; // Squircle, Circle, Rounded Square
    public String folderColorMode = "Surface"; // Surface, Primary Tint, Custom
    public int folderCustomColor = Color.parseColor("#F3F4F6");
    public String folderLayout = "2x2 Grid"; // 2x2 Grid, 3x3 Grid

    // E. Widgets
    public boolean widgetVisible = true;
    public String widgetStyle = "Frosted Card"; // Frosted Card, Solid Surface, Outlined Minimal
    public String widgetSize = "Medium"; // Compact, Medium, Large
    public String widgetPosition = "Below Clock"; // Below Clock, Middle Canvas
    public int widgetCornerRadiusDp = 22; // 12..32

    // F. Clock
    public String clockStyle = "Editorial Bold"; // Editorial Bold, Classic Clean, Compact Pill, Dual Stack
    public int clockFontSizeSp = 44; // 28..64
    public String clockColorMode = "Auto Contrast"; // Auto Contrast, Primary, Accent, Custom
    public int clockCustomColor = Color.parseColor("#111827");
    public boolean clockShowDate = true;
    public boolean clock24Hour = false;

    // G. Search Bar
    public String searchBarStyle = "Frosted Pill"; // Frosted Pill, Solid Card, Minimal Line, Hidden
    public String searchBarColorMode = "Surface"; // Surface, Primary Tint, Custom
    public int searchBarCustomColor = Color.parseColor("#FFFFFF");
    public String searchBarShape = "Full Pill"; // Full Pill, Rounded, Soft Square
    public String searchBarPosition = "Above Dock"; // Top, Above Dock

    // H. Animations
    public String animationSpeed = "Normal"; // Instant, Fast, Normal, Smooth Slow
    public String animationStyle = "iOS Spring"; // iOS Spring, Crisp Fade, Gentle Scale
    public boolean smoothTransitions = true;
    public boolean reduceAnimations = false;

    // I. Gestures (Phase 1 Home Preview Foundation)
    public String gestureSwipeUp = "Customization"; // Customization, Themes, Presets, Color Creator, None
    public String gestureSwipeDown = "Themes"; // Themes, Search Focus, Toggle Dark/Light, Customization, None
    public String gestureDoubleTap = "Toggle Dark/Light"; // Toggle Dark/Light, Customization, Themes, Presets, None
    public String gesturePinch = "Presets"; // Presets, Customization, Themes, None

    public LauncherSettingsModel copy() {
        return fromJson(toJson());
    }

    public long getEffectiveAnimationDurationMs() {
        if (reduceAnimations || "Instant".equals(animationSpeed)) {
            return 0L;
        }
        if ("Fast".equals(animationSpeed)) {
            return 160L;
        }
        if ("Smooth Slow".equals(animationSpeed)) {
            return 420L;
        }
        return 260L;
    }

    public JSONObject toJson() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("homeBackgroundMode", homeBackgroundMode);
            obj.put("homeCustomBgColor", ThemeModel.toHex(homeCustomBgColor));
            obj.put("homeGridColumns", homeGridColumns);
            obj.put("homeGridRows", homeGridRows);
            obj.put("homeGridHorizontalSpacingDp", homeGridHorizontalSpacingDp);
            obj.put("homeGridVerticalSpacingDp", homeGridVerticalSpacingDp);
            obj.put("homeShowPageIndicator", homeShowPageIndicator);

            obj.put("iconSizeDp", iconSizeDp);
            obj.put("iconShape", iconShape);
            obj.put("iconShowLabels", iconShowLabels);
            obj.put("iconLabelSizeSp", iconLabelSizeSp);
            obj.put("iconSpacingDp", iconSpacingDp);
            obj.put("iconPackStyle", iconPackStyle);

            obj.put("dockStyle", dockStyle);
            obj.put("dockColorMode", dockColorMode);
            obj.put("dockCustomColor", ThemeModel.toHex(dockCustomColor));
            obj.put("dockTransparencyPercent", dockTransparencyPercent);
            obj.put("dockBlurAppearance", dockBlurAppearance);
            obj.put("dockSize", dockSize);
            obj.put("dockPosition", dockPosition);

            obj.put("folderStyle", folderStyle);
            obj.put("folderShape", folderShape);
            obj.put("folderColorMode", folderColorMode);
            obj.put("folderCustomColor", ThemeModel.toHex(folderCustomColor));
            obj.put("folderLayout", folderLayout);

            obj.put("widgetVisible", widgetVisible);
            obj.put("widgetStyle", widgetStyle);
            obj.put("widgetSize", widgetSize);
            obj.put("widgetPosition", widgetPosition);
            obj.put("widgetCornerRadiusDp", widgetCornerRadiusDp);

            obj.put("clockStyle", clockStyle);
            obj.put("clockFontSizeSp", clockFontSizeSp);
            obj.put("clockColorMode", clockColorMode);
            obj.put("clockCustomColor", ThemeModel.toHex(clockCustomColor));
            obj.put("clockShowDate", clockShowDate);
            obj.put("clock24Hour", clock24Hour);

            obj.put("searchBarStyle", searchBarStyle);
            obj.put("searchBarColorMode", searchBarColorMode);
            obj.put("searchBarCustomColor", ThemeModel.toHex(searchBarCustomColor));
            obj.put("searchBarShape", searchBarShape);
            obj.put("searchBarPosition", searchBarPosition);

            obj.put("animationSpeed", animationSpeed);
            obj.put("animationStyle", animationStyle);
            obj.put("smoothTransitions", smoothTransitions);
            obj.put("reduceAnimations", reduceAnimations);

            obj.put("gestureSwipeUp", gestureSwipeUp);
            obj.put("gestureSwipeDown", gestureSwipeDown);
            obj.put("gestureDoubleTap", gestureDoubleTap);
            obj.put("gesturePinch", gesturePinch);
        } catch (JSONException ignored) {
        }
        return obj;
    }

    public static LauncherSettingsModel fromJson(JSONObject obj) {
        LauncherSettingsModel m = new LauncherSettingsModel();
        if (obj == null) {
            return m;
        }
        m.homeBackgroundMode = obj.optString("homeBackgroundMode", m.homeBackgroundMode);
        m.homeCustomBgColor = ThemeModel.parseColorSafe(obj.optString("homeCustomBgColor"), m.homeCustomBgColor);
        m.homeGridColumns = clamp(obj.optInt("homeGridColumns", m.homeGridColumns), 3, 5);
        m.homeGridRows = clamp(obj.optInt("homeGridRows", m.homeGridRows), 4, 6);
        m.homeGridHorizontalSpacingDp = clamp(obj.optInt("homeGridHorizontalSpacingDp", m.homeGridHorizontalSpacingDp), 6, 28);
        m.homeGridVerticalSpacingDp = clamp(obj.optInt("homeGridVerticalSpacingDp", m.homeGridVerticalSpacingDp), 6, 32);
        m.homeShowPageIndicator = obj.optBoolean("homeShowPageIndicator", m.homeShowPageIndicator);

        m.iconSizeDp = clamp(obj.optInt("iconSizeDp", m.iconSizeDp), 40, 72);
        m.iconShape = obj.optString("iconShape", m.iconShape);
        m.iconShowLabels = obj.optBoolean("iconShowLabels", m.iconShowLabels);
        m.iconLabelSizeSp = clamp(obj.optInt("iconLabelSizeSp", m.iconLabelSizeSp), 9, 16);
        m.iconSpacingDp = clamp(obj.optInt("iconSpacingDp", m.iconSpacingDp), 4, 24);
        m.iconPackStyle = obj.optString("iconPackStyle", m.iconPackStyle);

        m.dockStyle = obj.optString("dockStyle", m.dockStyle);
        m.dockColorMode = obj.optString("dockColorMode", m.dockColorMode);
        m.dockCustomColor = ThemeModel.parseColorSafe(obj.optString("dockCustomColor"), m.dockCustomColor);
        m.dockTransparencyPercent = clamp(obj.optInt("dockTransparencyPercent", m.dockTransparencyPercent), 15, 100);
        m.dockBlurAppearance = obj.optBoolean("dockBlurAppearance", m.dockBlurAppearance);
        m.dockSize = obj.optString("dockSize", m.dockSize);
        m.dockPosition = obj.optString("dockPosition", m.dockPosition);

        m.folderStyle = obj.optString("folderStyle", m.folderStyle);
        m.folderShape = obj.optString("folderShape", m.folderShape);
        m.folderColorMode = obj.optString("folderColorMode", m.folderColorMode);
        m.folderCustomColor = ThemeModel.parseColorSafe(obj.optString("folderCustomColor"), m.folderCustomColor);
        m.folderLayout = obj.optString("folderLayout", m.folderLayout);

        m.widgetVisible = obj.optBoolean("widgetVisible", m.widgetVisible);
        m.widgetStyle = obj.optString("widgetStyle", m.widgetStyle);
        m.widgetSize = obj.optString("widgetSize", m.widgetSize);
        m.widgetPosition = obj.optString("widgetPosition", m.widgetPosition);
        m.widgetCornerRadiusDp = clamp(obj.optInt("widgetCornerRadiusDp", m.widgetCornerRadiusDp), 8, 36);

        m.clockStyle = obj.optString("clockStyle", m.clockStyle);
        m.clockFontSizeSp = clamp(obj.optInt("clockFontSizeSp", m.clockFontSizeSp), 24, 68);
        m.clockColorMode = obj.optString("clockColorMode", m.clockColorMode);
        m.clockCustomColor = ThemeModel.parseColorSafe(obj.optString("clockCustomColor"), m.clockCustomColor);
        m.clockShowDate = obj.optBoolean("clockShowDate", m.clockShowDate);
        m.clock24Hour = obj.optBoolean("clock24Hour", m.clock24Hour);

        m.searchBarStyle = obj.optString("searchBarStyle", m.searchBarStyle);
        m.searchBarColorMode = obj.optString("searchBarColorMode", m.searchBarColorMode);
        m.searchBarCustomColor = ThemeModel.parseColorSafe(obj.optString("searchBarCustomColor"), m.searchBarCustomColor);
        m.searchBarShape = obj.optString("searchBarShape", m.searchBarShape);
        m.searchBarPosition = obj.optString("searchBarPosition", m.searchBarPosition);

        m.animationSpeed = obj.optString("animationSpeed", m.animationSpeed);
        m.animationStyle = obj.optString("animationStyle", m.animationStyle);
        m.smoothTransitions = obj.optBoolean("smoothTransitions", m.smoothTransitions);
        m.reduceAnimations = obj.optBoolean("reduceAnimations", m.reduceAnimations);

        m.gestureSwipeUp = obj.optString("gestureSwipeUp", m.gestureSwipeUp);
        m.gestureSwipeDown = obj.optString("gestureSwipeDown", m.gestureSwipeDown);
        m.gestureDoubleTap = obj.optString("gestureDoubleTap", m.gestureDoubleTap);
        m.gesturePinch = obj.optString("gesturePinch", m.gesturePinch);
        return m;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
