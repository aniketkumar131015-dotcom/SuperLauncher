package com.superlauncher.app;

import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;

/**
 * Immutable-friendly data model representing a complete color combination theme
 * for Super Launcher, supporting both solid and multi-color gradient palettes.
 */
public class ThemeModel {

    private String id;
    private String name;
    private String category;
    private boolean dark;
    private boolean gradient;
    private boolean custom;

    private int primaryColor;
    private int secondaryColor;
    private int backgroundColor;
    private int surfaceColor;
    private int accentColor;
    private int textPrimaryColor;
    private int textSecondaryColor;

    private int[] gradientColors;
    private int gradientAngle;

    public ThemeModel() {
        this.id = "custom_" + System.currentTimeMillis();
        this.name = "Custom Theme";
        this.category = "Custom";
        this.dark = false;
        this.gradient = false;
        this.custom = true;
        this.primaryColor = Color.parseColor("#007AFF");
        this.secondaryColor = Color.parseColor("#5856D6");
        this.backgroundColor = Color.parseColor("#F2F4F8");
        this.surfaceColor = Color.parseColor("#FFFFFF");
        this.accentColor = Color.parseColor("#FF2D55");
        this.textPrimaryColor = Color.parseColor("#111827");
        this.textSecondaryColor = Color.parseColor("#6B7280");
        this.gradientColors = new int[]{this.backgroundColor, this.primaryColor};
        this.gradientAngle = 135;
    }

    public ThemeModel(
            String id,
            String name,
            String category,
            boolean dark,
            boolean gradient,
            boolean custom,
            int primaryColor,
            int secondaryColor,
            int backgroundColor,
            int surfaceColor,
            int accentColor,
            int textPrimaryColor,
            int textSecondaryColor,
            int[] gradientColors,
            int gradientAngle
    ) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.dark = dark;
        this.gradient = gradient;
        this.custom = custom;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.backgroundColor = backgroundColor;
        this.surfaceColor = surfaceColor;
        this.accentColor = accentColor;
        this.textPrimaryColor = textPrimaryColor;
        this.textSecondaryColor = textSecondaryColor;
        if (gradientColors != null && gradientColors.length >= 2) {
            this.gradientColors = Arrays.copyOf(gradientColors, gradientColors.length);
        } else {
            this.gradientColors = new int[]{backgroundColor, primaryColor};
        }
        this.gradientAngle = gradientAngle;
    }

    public ThemeModel copy() {
        return new ThemeModel(
                id,
                name,
                category,
                dark,
                gradient,
                custom,
                primaryColor,
                secondaryColor,
                backgroundColor,
                surfaceColor,
                accentColor,
                textPrimaryColor,
                textSecondaryColor,
                gradientColors,
                gradientAngle
        );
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isDark() {
        return dark;
    }

    public void setDark(boolean dark) {
        this.dark = dark;
    }

    public boolean isGradient() {
        return gradient;
    }

    public void setGradient(boolean gradient) {
        this.gradient = gradient;
    }

    public boolean isCustom() {
        return custom;
    }

    public void setCustom(boolean custom) {
        this.custom = custom;
    }

    public int getPrimaryColor() {
        return primaryColor;
    }

    public void setPrimaryColor(int primaryColor) {
        this.primaryColor = primaryColor;
    }

    public int getSecondaryColor() {
        return secondaryColor;
    }

    public void setSecondaryColor(int secondaryColor) {
        this.secondaryColor = secondaryColor;
    }

    public int getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(int backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public int getSurfaceColor() {
        return surfaceColor;
    }

    public void setSurfaceColor(int surfaceColor) {
        this.surfaceColor = surfaceColor;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(int accentColor) {
        this.accentColor = accentColor;
    }

    public int getTextPrimaryColor() {
        return textPrimaryColor;
    }

    public void setTextPrimaryColor(int textPrimaryColor) {
        this.textPrimaryColor = textPrimaryColor;
    }

    public int getTextSecondaryColor() {
        return textSecondaryColor;
    }

    public void setTextSecondaryColor(int textSecondaryColor) {
        this.textSecondaryColor = textSecondaryColor;
    }

    public int[] getGradientColors() {
        if (gradientColors == null || gradientColors.length < 2) {
            return new int[]{backgroundColor, primaryColor};
        }
        return gradientColors;
    }

    public void setGradientColors(int[] gradientColors) {
        if (gradientColors != null && gradientColors.length >= 2) {
            this.gradientColors = Arrays.copyOf(gradientColors, gradientColors.length);
        }
    }

    public int getGradientAngle() {
        return gradientAngle;
    }

    public void setGradientAngle(int gradientAngle) {
        this.gradientAngle = gradientAngle;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("name", name);
        obj.put("category", category);
        obj.put("dark", dark);
        obj.put("gradient", gradient);
        obj.put("custom", custom);
        obj.put("primaryColor", toHex(primaryColor));
        obj.put("secondaryColor", toHex(secondaryColor));
        obj.put("backgroundColor", toHex(backgroundColor));
        obj.put("surfaceColor", toHex(surfaceColor));
        obj.put("accentColor", toHex(accentColor));
        obj.put("textPrimaryColor", toHex(textPrimaryColor));
        obj.put("textSecondaryColor", toHex(textSecondaryColor));
        obj.put("gradientAngle", gradientAngle);

        JSONArray gradArr = new JSONArray();
        for (int color : getGradientColors()) {
            gradArr.put(toHex(color));
        }
        obj.put("gradientColors", gradArr);
        return obj;
    }

    public static ThemeModel fromJson(JSONObject obj) {
        if (obj == null) {
            return new ThemeModel();
        }
        String id = obj.optString("id", "custom_" + System.currentTimeMillis());
        String name = obj.optString("name", "Custom Theme");
        String category = obj.optString("category", "Custom");
        boolean dark = obj.optBoolean("dark", false);
        boolean gradient = obj.optBoolean("gradient", false);
        boolean custom = obj.optBoolean("custom", true);

        int primary = parseColorSafe(obj.optString("primaryColor"), Color.parseColor("#007AFF"));
        int secondary = parseColorSafe(obj.optString("secondaryColor"), Color.parseColor("#5856D6"));
        int background = parseColorSafe(obj.optString("backgroundColor"), Color.parseColor("#F2F4F8"));
        int surface = parseColorSafe(obj.optString("surfaceColor"), Color.parseColor("#FFFFFF"));
        int accent = parseColorSafe(obj.optString("accentColor"), Color.parseColor("#FF2D55"));
        int textPrimary = parseColorSafe(obj.optString("textPrimaryColor"), Color.parseColor("#111827"));
        int textSecondary = parseColorSafe(obj.optString("textSecondaryColor"), Color.parseColor("#6B7280"));
        int angle = obj.optInt("gradientAngle", 135);

        JSONArray gradArr = obj.optJSONArray("gradientColors");
        int[] gradColors;
        if (gradArr != null && gradArr.length() >= 2) {
            gradColors = new int[gradArr.length()];
            for (int i = 0; i < gradArr.length(); i++) {
                gradColors[i] = parseColorSafe(gradArr.optString(i), i == 0 ? background : primary);
            }
        } else {
            gradColors = new int[]{background, primary};
        }

        return new ThemeModel(
                id, name, category, dark, gradient, custom,
                primary, secondary, background, surface, accent,
                textPrimary, textSecondary, gradColors, angle
        );
    }

    public static String toHex(int color) {
        return String.format("#%06X", (0xFFFFFF & color));
    }

    public static int parseColorSafe(String hex, int fallback) {
        if (hex == null) {
            return fallback;
        }
        String clean = hex.trim();
        if (!clean.startsWith("#")) {
            clean = "#" + clean;
        }
        try {
            return Color.parseColor(clean);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
