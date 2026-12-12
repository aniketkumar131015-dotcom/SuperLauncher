package com.superlauncher.app;

import android.graphics.Color;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Provides 108 distinct, carefully curated preset color-combination themes
 * organized across 7 visual categories so adding more presets later is effortless.
 */
public final class ThemeRepository {

    public static final String CAT_ALL = "All";
    public static final String CAT_FAVORITES = "Favorites";
    public static final String CAT_CUSTOM = "Custom";
    public static final String CAT_IOS_LIGHT = "iOS Light";
    public static final String CAT_MIDNIGHT_DARK = "Midnight Dark";
    public static final String CAT_GRADIENT = "Gradient";
    public static final String CAT_VIBRANT = "Vibrant";
    public static final String CAT_PASTEL = "Pastel";
    public static final String CAT_LUXURY = "Luxury";
    public static final String CAT_NATURE = "Nature";

    private static List<ThemeModel> cachedPresets;

    private ThemeRepository() {
    }

    public static List<String> getFilterCategories() {
        return Arrays.asList(
                CAT_ALL,
                CAT_FAVORITES,
                CAT_CUSTOM,
                CAT_IOS_LIGHT,
                CAT_MIDNIGHT_DARK,
                CAT_GRADIENT,
                CAT_VIBRANT,
                CAT_PASTEL,
                CAT_LUXURY,
                CAT_NATURE
        );
    }

    public static synchronized List<ThemeModel> getPresetThemes() {
        if (cachedPresets != null) {
            return cachedPresets;
        }

        List<ThemeModel> list = new ArrayList<>(108);

        // =====================================================================
        // 1. iOS & MINIMAL LIGHT (15 Themes)
        // =====================================================================
        list.add(solid("ios_cupertino_mist", "Cupertino Mist", CAT_IOS_LIGHT, false,
                "#007AFF", "#5856D6", "#F2F4F8", "#FFFFFF", "#FF3B30", "#111827", "#6B7280"));
        list.add(solid("ios_porcelain_silk", "Porcelain Silk", CAT_IOS_LIGHT, false,
                "#2563EB", "#0EA5E9", "#F8FAFC", "#FFFFFF", "#F97316", "#0F172A", "#64748B"));
        list.add(solid("ios_alabaster_cloud", "Alabaster Cloud", CAT_IOS_LIGHT, false,
                "#4F46E5", "#7C3AED", "#F5F3FF", "#FFFFFF", "#EC4899", "#1E1B4B", "#6D6A8A"));
        list.add(solid("ios_warm_linen", "Warm Linen", CAT_IOS_LIGHT, false,
                "#B45309", "#D97706", "#FAF7F2", "#FFFFFF", "#0D9488", "#292524", "#78716C"));
        list.add(solid("ios_nordic_frost", "Nordic Frost", CAT_IOS_LIGHT, false,
                "#0284C7", "#38BDF8", "#EFF6FA", "#FFFFFF", "#E11D48", "#0C2333", "#5B7384"));
        list.add(solid("ios_ivory_paper", "Ivory Paper", CAT_IOS_LIGHT, false,
                "#334155", "#64748B", "#F6F5F0", "#FFFDF9", "#2563EB", "#1E293B", "#64748B"));
        list.add(solid("ios_sandstone_calm", "Sandstone Calm", CAT_IOS_LIGHT, false,
                "#9A3412", "#C2410C", "#FBF5EF", "#FFFFFF", "#0F766E", "#2C1E18", "#7C675E"));
        list.add(solid("ios_glacier_crisp", "Glacier Crisp", CAT_IOS_LIGHT, false,
                "#0891B2", "#06B6D4", "#ECFEFF", "#FFFFFF", "#6366F1", "#083344", "#4E7480"));
        list.add(solid("ios_pearl_studio", "Pearl Studio", CAT_IOS_LIGHT, false,
                "#6D28D9", "#8B5CF6", "#F7F6FA", "#FFFFFF", "#10B981", "#1F1A2E", "#6F6885"));
        list.add(solid("ios_milk_glass", "Milk Glass", CAT_IOS_LIGHT, false,
                "#1D4ED8", "#3B82F6", "#EDF2F7", "#F9FBFD", "#F43F5E", "#1A202C", "#4A5568"));
        list.add(solid("ios_chalk_minimal", "Chalk Minimal", CAT_IOS_LIGHT, false,
                "#18181B", "#52525B", "#F4F4F5", "#FFFFFF", "#007AFF", "#09090B", "#71717A"));
        list.add(solid("ios_silver_titanium", "Silver Titanium", CAT_IOS_LIGHT, false,
                "#475569", "#94A3B8", "#E9EDF2", "#F8FAFC", "#0284C7", "#0F172A", "#475569"));
        list.add(solid("ios_morning_fog", "Morning Fog", CAT_IOS_LIGHT, false,
                "#0F766E", "#14B8A6", "#F0F5F4", "#FFFFFF", "#F59E0B", "#132A27", "#52706B"));
        list.add(solid("ios_champagne_cream", "Champagne Cream", CAT_IOS_LIGHT, false,
                "#A16207", "#CA8A04", "#FDFBF3", "#FFFFFF", "#BE123C", "#2B2110", "#766953"));
        list.add(solid("ios_studio_white", "Studio White", CAT_IOS_LIGHT, false,
                "#0066CC", "#34C759", "#FFFFFF", "#F2F2F7", "#FF9500", "#000000", "#6C6C70"));

        // =====================================================================
        // 2. MIDNIGHT & OLED DARK (15 Themes)
        // =====================================================================
        list.add(solid("dark_obsidian_pro", "Obsidian Pro", CAT_MIDNIGHT_DARK, true,
                "#0A84FF", "#5E5CE6", "#0B0D12", "#171A23", "#FF375F", "#F8FAFC", "#94A3B8"));
        list.add(solid("dark_midnight_indigo", "Midnight Indigo", CAT_MIDNIGHT_DARK, true,
                "#818CF8", "#6366F1", "#090B1A", "#141833", "#38BDF8", "#EEF2FF", "#9AA5CE"));
        list.add(solid("dark_graphite_carbon", "Graphite Carbon", CAT_MIDNIGHT_DARK, true,
                "#38BDF8", "#64748B", "#121316", "#1E2025", "#F59E0B", "#F4F4F5", "#A1A1AA"));
        list.add(solid("dark_space_black", "Space Black", CAT_MIDNIGHT_DARK, true,
                "#2997FF", "#30D158", "#000000", "#1C1C1E", "#FF9F0A", "#FFFFFF", "#98989D"));
        list.add(solid("dark_deep_slate", "Deep Slate", CAT_MIDNIGHT_DARK, true,
                "#2DD4BF", "#0EA5E9", "#0F172A", "#1E293B", "#FB7185", "#F8FAFC", "#94A3B8"));
        list.add(solid("dark_nocturne_plum", "Nocturne Plum", CAT_MIDNIGHT_DARK, true,
                "#C084FC", "#A855F7", "#13091B", "#221230", "#F472B6", "#FAF5FF", "#B794D8"));
        list.add(solid("dark_velvet_espresso", "Velvet Espresso", CAT_MIDNIGHT_DARK, true,
                "#F59E0B", "#D97706", "#16100D", "#261B16", "#10B981", "#FAF3EC", "#B8A396"));
        list.add(solid("dark_abyssal_teal", "Abyssal Teal", CAT_MIDNIGHT_DARK, true,
                "#22D3EE", "#06B6D4", "#06161A", "#0E272E", "#FACC15", "#ECFEFF", "#7FB4BF"));
        list.add(solid("dark_onyx_gold", "Onyx Gold", CAT_MIDNIGHT_DARK, true,
                "#FBBF24", "#D4AF37", "#0D0D0F", "#1A191D", "#F87171", "#FFFBEB", "#A89F8D"));
        list.add(solid("dark_starlight_navy", "Starlight Navy", CAT_MIDNIGHT_DARK, true,
                "#60A5FA", "#3B82F6", "#081226", "#112240", "#34D399", "#F0F6FC", "#8B9EB7"));
        list.add(solid("dark_charcoal_sage", "Charcoal Sage", CAT_MIDNIGHT_DARK, true,
                "#6EE7B7", "#34D399", "#101614", "#1B2622", "#FBBF24", "#ECFDF5", "#8FAEA2"));
        list.add(solid("dark_cyber_slate", "Cyber Slate", CAT_MIDNIGHT_DARK, true,
                "#38BDF8", "#818CF8", "#0B111E", "#162033", "#22C55E", "#E2E8F0", "#8CA0BA"));
        list.add(solid("dark_shadow_berry", "Shadow Berry", CAT_MIDNIGHT_DARK, true,
                "#FB7185", "#E11D48", "#170A10", "#29121C", "#38BDF8", "#FFF1F2", "#C495A0"));
        list.add(solid("dark_eclipse_blue", "Eclipse Blue", CAT_MIDNIGHT_DARK, true,
                "#3B82F6", "#1D4ED8", "#060D1A", "#0F1C33", "#F43F5E", "#EFF6FF", "#88A0C4"));
        list.add(solid("dark_cosmic_charcoal", "Cosmic Charcoal", CAT_MIDNIGHT_DARK, true,
                "#A78BFA", "#EC4899", "#141418", "#212128", "#2DD4BF", "#F9FAFB", "#9CA3AF"));

        // =====================================================================
        // 3. GRADIENT INSPIRED (18 Themes)
        // =====================================================================
        list.add(grad("grad_sunset_boulevard", "Sunset Boulevard", CAT_GRADIENT, true,
                "#FF7E5F", "#FEB47B", "#2B102E", "#3B1A3D", "#FFD166", "#FFFFFF", "#F3D3DF",
                new int[]{"#2B102E", "#7B244B", "#D95F59"}, 135));
        list.add(grad("grad_aurora_borealis", "Aurora Borealis", CAT_GRADIENT, true,
                "#34D399", "#38BDF8", "#071824", "#11293B", "#A78BFA", "#F0FDF4", "#9FD5CE",
                new int[]{"#071824", "#0F4C5C", "#1F8A70"}, 135));
        list.add(grad("grad_miami_dusk", "Miami Dusk", CAT_GRADIENT, true,
                "#F472B6", "#22D3EE", "#1A103D", "#281B57", "#FDE047", "#FFFFFF", "#C8C2EB",
                new int[]{"#1A103D", "#4C1D95", "#0E7490"}, 135));
        list.add(grad("grad_pacific_horizon", "Pacific Horizon", CAT_GRADIENT, false,
                "#0284C7", "#2563EB", "#E0F2FE", "#F4FAFF", "#F97316", "#0C243C", "#42688A",
                new int[]{"#E0F2FE", "#BAE6FD", "#DBEAFE"}, 180));
        list.add(grad("grad_lavender_haze", "Lavender Haze", CAT_GRADIENT, false,
                "#7C3AED", "#EC4899", "#F3E8FF", "#FCF9FF", "#06B6D4", "#2E1065", "#6B4E9B",
                new int[]{"#F5F3FF", "#EDE9FE", "#FCE7F3"}, 135));
        list.add(grad("grad_peach_melba", "Peach Melba", CAT_GRADIENT, false,
                "#EA580C", "#F43F5E", "#FFF1E6", "#FFFBF7", "#8B5CF6", "#431407", "#8C523B",
                new int[]{"#FFF1E6", "#FFE4D6", "#FFE4E6"}, 135));
        list.add(grad("grad_northern_lights", "Northern Lights", CAT_GRADIENT, true,
                "#2DD4BF", "#818CF8", "#09111F", "#122038", "#F472B6", "#F8FAFC", "#9DB4D4",
                new int[]{"#09111F", "#16334D", "#2D1E5F"}, 45));
        list.add(grad("grad_emerald_lagoon", "Emerald Lagoon", CAT_GRADIENT, true,
                "#10B981", "#06B6D4", "#05201E", "#0C3330", "#FACC15", "#ECFDF5", "#93D1C6",
                new int[]{"#05201E", "#064E3B", "#0E7490"}, 135));
        list.add(grad("grad_cherry_blossom", "Cherry Blossom Sky", CAT_GRADIENT, false,
                "#DB2777", "#8B5CF6", "#FDF2F8", "#FFFFFF", "#0EA5E9", "#3F0E29", "#8F4E72",
                new int[]{"#FDF2F8", "#FCE7F3", "#F3E8FF"}, 180));
        list.add(grad("grad_solar_flare", "Solar Flare", CAT_GRADIENT, true,
                "#FB923C", "#FACC15", "#240B06", "#38150D", "#38BDF8", "#FFF7ED", "#DFB195",
                new int[]{"#240B06", "#7C2D12", "#B45309"}, 135));
        list.add(grad("grad_violet_storm", "Violet Storm", CAT_GRADIENT, true,
                "#A855F7", "#6366F1", "#120B26", "#1F1542", "#22D3EE", "#F5F3FF", "#B5A5DC",
                new int[]{"#120B26", "#311B6B", "#4338CA"}, 135));
        list.add(grad("grad_golden_hour", "Golden Hour", CAT_GRADIENT, false,
                "#D97706", "#E11D48", "#FEF3C7", "#FFFDF5", "#0284C7", "#451A03", "#8B5E34",
                new int[]{"#FEF3C7", "#FDE68A", "#FFEDD5"}, 135));
        list.add(grad("grad_blueberry_frost", "Blueberry Frost", CAT_GRADIENT, false,
                "#4338CA", "#0284C7", "#E0E7FF", "#F8FAFF", "#F43F5E", "#1E1B4B", "#52588F",
                new int[]{"#E0E7FF", "#DBEAFE", "#E0F2FE"}, 135));
        list.add(grad("grad_mango_tango", "Mango Tango", CAT_GRADIENT, false,
                "#EA580C", "#E11D48", "#FFF7ED", "#FFFFFF", "#0D9488", "#3B1306", "#87503D",
                new int[]{"#FFEDD5", "#FED7AA", "#FECDD3"}, 45));
        list.add(grad("grad_twilight_rose", "Twilight Rose", CAT_GRADIENT, true,
                "#F43F5E", "#A855F7", "#1D0C1D", "#2E152E", "#38BDF8", "#FFF1F2", "#CCA2C0",
                new int[]{"#1D0C1D", "#581C4F", "#4C1D95"}, 135));
        list.add(grad("grad_oceanic_depth", "Oceanic Depth", CAT_GRADIENT, true,
                "#38BDF8", "#3B82F6", "#041424", "#0A233D", "#2DD4BF", "#F0F9FF", "#90B8DC",
                new int[]{"#041424", "#0C3B66", "#1D4ED8"}, 180));
        list.add(grad("grad_crimson_dusk", "Crimson Dusk", CAT_GRADIENT, true,
                "#FB7185", "#F97316", "#1C080D", "#301018", "#FDE047", "#FFF1F2", "#CFA0AA",
                new int[]{"#1C080D", "#6E1423", "#9A3412"}, 135));
        list.add(grad("grad_mint_glacier", "Mint Glacier", CAT_GRADIENT, false,
                "#059669", "#0284C7", "#ECFDF5", "#FFFFFF", "#7C3AED", "#064E3B", "#407867",
                new int[]{"#ECFDF5", "#D1FAE5", "#E0F2FE"}, 135));

        // =====================================================================
        // 4. VIBRANT & BOLD (15 Themes)
        // =====================================================================
        list.add(solid("vib_electric_cobalt", "Electric Cobalt", CAT_VIBRANT, true,
                "#3B82F6", "#06B6D4", "#091534", "#122352", "#FACC15", "#FFFFFF", "#9BB8F3"));
        list.add(solid("vib_tangerine_pop", "Tangerine Pop", CAT_VIBRANT, false,
                "#FF5E00", "#FF9500", "#FFF4EC", "#FFFFFF", "#007AFF", "#2D1200", "#8A5433"));
        list.add(solid("vib_emerald_rush", "Emerald Rush", CAT_VIBRANT, true,
                "#10B981", "#34D399", "#052218", "#0B3829", "#FBBF24", "#ECFDF5", "#86D4B8"));
        list.add(solid("vib_magenta_pulse", "Magenta Pulse", CAT_VIBRANT, true,
                "#EC4899", "#D946EF", "#24081D", "#380E2E", "#22D3EE", "#FDF2F8", "#D99BC7"));
        list.add(solid("vib_saffron_spark", "Saffron Spark", CAT_VIBRANT, false,
                "#D97706", "#F59E0B", "#FFFBEB", "#FFFFFF", "#4F46E5", "#2E1C02", "#8A6D3B"));
        list.add(solid("vib_ultramarine", "Ultramarine", CAT_VIBRANT, false,
                "#1D4ED8", "#4F46E5", "#EEF2FF", "#FFFFFF", "#F43F5E", "#131C4A", "#566399"));
        list.add(solid("vib_coral_reef", "Coral Reef", CAT_VIBRANT, false,
                "#F43F5E", "#FB7185", "#FFF0F3", "#FFFFFF", "#0EA5E9", "#3B0A16", "#8F4F5E"));
        list.add(solid("vib_acid_lime", "Acid Lime Dark", CAT_VIBRANT, true,
                "#A3E635", "#22C55E", "#0C1407", "#182410", "#38BDF8", "#F7FEE7", "#9BB87A"));
        list.add(solid("vib_ruby_punch", "Ruby Punch", CAT_VIBRANT, true,
                "#EF4444", "#F43F5E", "#1F070A", "#330E13", "#FBBF24", "#FEF2F2", "#D49B9F"));
        list.add(solid("vib_turquoise_wave", "Turquoise Wave", CAT_VIBRANT, false,
                "#0891B2", "#0D9488", "#E6FFFA", "#FFFFFF", "#F97316", "#093036", "#42787F"));
        list.add(solid("vib_amethyst_glow", "Amethyst Glow", CAT_VIBRANT, true,
                "#A855F7", "#8B5CF6", "#170B2B", "#261445", "#34D399", "#FAF5FF", "#B89EE0"));
        list.add(solid("vib_citrus_zing", "Citrus Zing", CAT_VIBRANT, false,
                "#65A30D", "#EAB308", "#F7FCE8", "#FFFFFF", "#EC4899", "#1E2E05", "#607838"));
        list.add(solid("vib_neon_orchid", "Neon Orchid", CAT_VIBRANT, true,
                "#E879F9", "#C084FC", "#180821", "#2A1038", "#2DD4BF", "#FDF4FF", "#CC9EDB"));
        list.add(solid("vib_flamingo_fizz", "Flamingo Fizz", CAT_VIBRANT, false,
                "#E11D48", "#F472B6", "#FFF1F5", "#FFFFFF", "#7C3AED", "#3B081B", "#8E4B63"));
        list.add(solid("vib_hyper_teal", "Hyper Teal", CAT_VIBRANT, true,
                "#14B8A6", "#2DD4BF", "#041C1B", "#0A2E2C", "#FB7185", "#F0FDFA", "#85C7C0"));

        // =====================================================================
        // 5. SOFT PASTEL (15 Themes)
        // =====================================================================
        list.add(solid("pas_matcha_oat", "Matcha Oat", CAT_PASTEL, false,
                "#4D7C5D", "#7FA88C", "#F3F6F1", "#FFFFFF", "#D97757", "#1F2E24", "#667A6C"));
        list.add(solid("pas_blush_peony", "Blush Peony", CAT_PASTEL, false,
                "#D16B86", "#E598AC", "#FDF4F6", "#FFFFFF", "#7C6CE0", "#361D24", "#84646D"));
        list.add(solid("pas_periwinkle_sky", "Periwinkle Sky", CAT_PASTEL, false,
                "#5B72D9", "#8FA2F0", "#F2F4FC", "#FFFFFF", "#EC7063", "#1C2342", "#626B8E"));
        list.add(solid("pas_pistachio_cream", "Pistachio Cream", CAT_PASTEL, false,
                "#658C4A", "#93B878", "#F5F8F0", "#FFFFFF", "#E07A5F", "#222E1A", "#68785E"));
        list.add(solid("pas_lilac_mist", "Lilac Mist", CAT_PASTEL, false,
                "#8A63C9", "#B497E5", "#F7F3FC", "#FFFFFF", "#3CAEA3", "#291D3D", "#6F6285"));
        list.add(solid("pas_buttercup_soft", "Buttercup Soft", CAT_PASTEL, false,
                "#C48A1D", "#E5B85C", "#FDF9EB", "#FFFFFF", "#5B72D9", "#33260B", "#7E6F4E"));
        list.add(solid("pas_seafoam_breeze", "Seafoam Breeze", CAT_PASTEL, false,
                "#2C8C82", "#6BC2B8", "#EFF9F8", "#FFFFFF", "#E67E66", "#14302D", "#577A76"));
        list.add(solid("pas_apricot_sorbet", "Apricot Sorbet", CAT_PASTEL, false,
                "#D96B43", "#F09B7A", "#FEF5F0", "#FFFFFF", "#3B82A6", "#381B11", "#856255"));
        list.add(solid("pas_baby_bluebell", "Baby Bluebell", CAT_PASTEL, false,
                "#3B82C4", "#7BB3E8", "#EFF6FC", "#FFFFFF", "#D96B8A", "#152B40", "#59738A"));
        list.add(solid("pas_dusty_rose", "Dusty Rose", CAT_PASTEL, false,
                "#A65C6E", "#C98B9A", "#F9F2F4", "#FFFFFF", "#5C8A82", "#301B20", "#7D5F66"));
        list.add(solid("pas_mint_macaron", "Mint Macaron", CAT_PASTEL, false,
                "#3D9970", "#76C7A3", "#F0FAF5", "#FFFFFF", "#E67E5A", "#143325", "#567A6A"));
        list.add(solid("pas_wisteria_dream", "Wisteria Dream", CAT_PASTEL, false,
                "#7D5BA6", "#A688C9", "#F6F2FA", "#FFFFFF", "#E08E45", "#241933", "#6A5C7D"));
        list.add(solid("pas_vanilla_sky", "Vanilla Sky", CAT_PASTEL, false,
                "#5A7FA6", "#8FB0D1", "#F9F7F2", "#FFFFFF", "#D67B65", "#212A33", "#67727D"));
        list.add(solid("pas_peach_fuzz", "Peach Fuzz", CAT_PASTEL, false,
                "#CC6B49", "#EB9B7E", "#FDF4F0", "#FFFFFF", "#5C7D99", "#361D14", "#82645A"));
        list.add(solid("pas_sage_whisper", "Sage Whisper", CAT_PASTEL, false,
                "#5D7A64", "#8AA691", "#F2F5F2", "#FFFFFF", "#B86B52", "#1E2920", "#627365"));

        // =====================================================================
        // 6. LUXURY & EDITORIAL (15 Themes)
        // =====================================================================
        list.add(solid("lux_royal_emerald", "Royal Emerald", CAT_LUXURY, true,
                "#D4AF37", "#10B981", "#071F17", "#0F3025", "#F3D37A", "#F9FBF9", "#98BEB1"));
        list.add(solid("lux_burgundy_reserve", "Burgundy Reserve", CAT_LUXURY, true,
                "#E2B86B", "#BE123C", "#1F0910", "#33111C", "#FDE68A", "#FDF2F4", "#C79AA5"));
        list.add(solid("lux_saddle_leather", "Saddle Leather", CAT_LUXURY, true,
                "#E09F5A", "#B45309", "#1C120C", "#2E1E15", "#60A5FA", "#FAF3EC", "#BFA895"));
        list.add(solid("lux_brushed_bronze", "Brushed Bronze", CAT_LUXURY, true,
                "#D6A461", "#926B3D", "#171412", "#26211D", "#38BDF8", "#FAF6F0", "#B5AAA0"));
        list.add(solid("lux_sapphire_velvet", "Sapphire Velvet", CAT_LUXURY, true,
                "#E5C158", "#3B82F6", "#081229", "#112145", "#FCD34D", "#F8FAFC", "#9EB1D4"));
        list.add(solid("lux_forest_pine", "Forest Pine", CAT_LUXURY, true,
                "#C8A96A", "#34D399", "#0B1914", "#152B23", "#F59E0B", "#F2F7F4", "#95AEA3"));
        list.add(solid("lux_terracotta_clay", "Terracotta Clay", CAT_LUXURY, false,
                "#9C4221", "#C05621", "#FAF2EC", "#FFFFFF", "#2C7A7B", "#2D160E", "#7C5B4E"));
        list.add(solid("lux_imperial_jade", "Imperial Jade", CAT_LUXURY, false,
                "#0F6254", "#1D8A77", "#F0F6F4", "#FFFFFF", "#B78A28", "#102924", "#55736D"));
        list.add(solid("lux_champagne_noir", "Champagne Noir", CAT_LUXURY, true,
                "#EAD2A8", "#C8A97E", "#121110", "#1F1D1B", "#F43F5E", "#FAF8F5", "#ADA79E"));
        list.add(solid("lux_copper_rust", "Copper Rust", CAT_LUXURY, true,
                "#E27D5F", "#B85035", "#1A0F0C", "#2B1914", "#4ECDC4", "#FBF4F2", "#BF9F97"));
        list.add(solid("lux_mediterranean_olive", "Mediterranean Olive", CAT_LUXURY, false,
                "#556B2F", "#7A9347", "#F6F7F0", "#FFFFFF", "#C05621", "#202813", "#667054"));
        list.add(solid("lux_bordeaux_night", "Bordeaux Night", CAT_LUXURY, true,
                "#D9829B", "#881337", "#19080E", "#2B1019", "#EAB308", "#FCF2F5", "#BD95A2"));
        list.add(solid("lux_warm_walnut", "Warm Walnut", CAT_LUXURY, false,
                "#6F4E37", "#8B6347", "#F7F3EE", "#FFFFFF", "#2B6CB0", "#261A12", "#756254"));
        list.add(solid("lux_aegean_marble", "Aegean Marble", CAT_LUXURY, false,
                "#1E4E79", "#3B76A8", "#F4F6F9", "#FFFFFF", "#C59B27", "#142436", "#5D6E80"));
        list.add(solid("lux_cashmere_taupe", "Cashmere Taupe", CAT_LUXURY, false,
                "#6B5B53", "#8C7B72", "#F5F1EE", "#FFFFFF", "#B85D43", "#26201D", "#736862"));

        // =====================================================================
        // 7. NATURE & EARTH (15 Themes)
        // =====================================================================
        list.add(solid("nat_redwood_canyon", "Redwood Canyon", CAT_NATURE, true,
                "#E06D53", "#B84A32", "#1C100D", "#2E1B16", "#FBBF24", "#FDF3F0", "#C2A199"));
        list.add(solid("nat_alpine_meadow", "Alpine Meadow", CAT_NATURE, false,
                "#2E7D32", "#4CAF50", "#F1F8F1", "#FFFFFF", "#0288D1", "#162E18", "#58735B"));
        list.add(solid("nat_sahara_dune", "Sahara Dune", CAT_NATURE, false,
                "#B7791F", "#D69E2E", "#FBF6EB", "#FFFFFF", "#C05621", "#2E210A", "#7A6A4B"));
        list.add(solid("nat_volcanic_ash", "Volcanic Ash", CAT_NATURE, true,
                "#F97316", "#9CA3AF", "#141517", "#222428", "#EF4444", "#F3F4F6", "#9CA3AF"));
        list.add(solid("nat_deep_fjord", "Deep Fjord", CAT_NATURE, true,
                "#38BDF8", "#0284C7", "#081721", "#112838", "#34D399", "#F0F9FF", "#8FB2C9"));
        list.add(solid("nat_mossy_hollow", "Mossy Hollow", CAT_NATURE, true,
                "#84CC16", "#4D7C0F", "#10170A", "#1C2812", "#FACC15", "#F4F9EE", "#9BB087"));
        list.add(solid("nat_autumn_maple", "Autumn Maple", CAT_NATURE, false,
                "#C2410C", "#EA580C", "#FDF4EE", "#FFFFFF", "#B45309", "#331406", "#805846"));
        list.add(solid("nat_coral_atoll", "Coral Atoll", CAT_NATURE, false,
                "#00897B", "#26A69A", "#EBF8F6", "#FFFFFF", "#FF6E40", "#0C2E2A", "#4F7570"));
        list.add(solid("nat_misty_pine", "Misty Pine", CAT_NATURE, false,
                "#2F5D50", "#4F8A79", "#EEF4F2", "#FFFFFF", "#D97706", "#162924", "#59736B"));
        list.add(solid("nat_canyon_sunset", "Canyon Sunset", CAT_NATURE, true,
                "#FB923C", "#E11D48", "#210E0B", "#361813", "#FDE047", "#FFF5F2", "#C99F97"));
        list.add(solid("nat_river_pebble", "River Pebble", CAT_NATURE, false,
                "#4A6070", "#738B9C", "#F0F3F5", "#FFFFFF", "#2A9D8F", "#1D2830", "#61727E"));
        list.add(solid("nat_bamboo_grove", "Bamboo Grove", CAT_NATURE, false,
                "#558B2F", "#7CB342", "#F4F8EE", "#FFFFFF", "#00838F", "#1F2E12", "#617353"));
        list.add(solid("nat_glacier_blue", "Glacier Blue", CAT_NATURE, false,
                "#0369A1", "#0EA5E9", "#ECF7FD", "#FFFFFF", "#4F46E5", "#0B293D", "#4F738C"));
        list.add(solid("nat_savanna_gold", "Savanna Gold", CAT_NATURE, true,
                "#F59E0B", "#D97706", "#1A1508", "#2B230F", "#10B981", "#FEF9EC", "#C2B088"));
        list.add(solid("nat_tidepool_slate", "Tidepool Slate", CAT_NATURE, true,
                "#2DD4BF", "#64748B", "#0D1518", "#17252A", "#F472B6", "#EFF7F9", "#8DAAB2"));

        cachedPresets = Collections.unmodifiableList(list);
        return cachedPresets;
    }

    public static ThemeModel findPresetById(String id) {
        if (id == null) {
            return null;
        }
        for (ThemeModel model : getPresetThemes()) {
            if (id.equals(model.getId())) {
                return model;
            }
        }
        return null;
    }

    private static ThemeModel solid(
            String id, String name, String category, boolean dark,
            String primary, String secondary, String bg, String surface,
            String accent, String textPrimary, String textSecondary
    ) {
        int bgColor = Color.parseColor(bg);
        int primaryColor = Color.parseColor(primary);
        return new ThemeModel(
                id, name, category, dark, false, false,
                primaryColor,
                Color.parseColor(secondary),
                bgColor,
                Color.parseColor(surface),
                Color.parseColor(accent),
                Color.parseColor(textPrimary),
                Color.parseColor(textSecondary),
                new int[]{bgColor, primaryColor},
                135
        );
    }

    private static ThemeModel grad(
            String id, String name, String category, boolean dark,
            String primary, String secondary, String bg, String surface,
            String accent, String textPrimary, String textSecondary,
            String[] gradientHexes, int angle
    ) {
        int[] gradColors = new int[gradientHexes.length];
        for (int i = 0; i < gradientHexes.length; i++) {
            gradColors[i] = Color.parseColor(gradientHexes[i]);
        }
        return new ThemeModel(
                id, name, category, dark, true, false,
                Color.parseColor(primary),
                Color.parseColor(secondary),
                Color.parseColor(bg),
                Color.parseColor(surface),
                Color.parseColor(accent),
                Color.parseColor(textPrimary),
                Color.parseColor(textSecondary),
                gradColors,
                angle
        );
    }
}
