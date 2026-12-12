package com.superlauncher.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Arrays;
import java.util.List;

/**
 * Advanced Customization Dashboard organizing all Phase 1 launcher customization
 * sections in clean, beginner-friendly iPhone-inspired expandable cards.
 */
public class CustomizationActivity extends AppCompatActivity {

    public static final String EXTRA_EXPAND_SECTION = "expand_section";

    public static final String SEC_THEMES = "themes";
    public static final String SEC_NIGHT_MODE = "night_mode";
    public static final String SEC_HOME = "home";
    public static final String SEC_ICONS = "icons";
    public static final String SEC_DOCK = "dock";
    public static final String SEC_FOLDERS = "folders";
    public static final String SEC_WIDGETS = "widgets";
    public static final String SEC_CLOCK = "clock";
    public static final String SEC_SEARCH = "search";
    public static final String SEC_ANIMATIONS = "animations";
    public static final String SEC_GESTURES = "gestures";
    public static final String SEC_PRESETS = "presets";

    private ThemeManager themeManager;
    private SettingsManager settingsManager;
    private ThemeModel uiTheme;
    private LauncherSettingsModel settings;

    private LinearLayout rootLayout;
    private ImageButton btnBack;
    private ImageButton btnPresets;
    private ImageButton btnReset;
    private TextView tvDashTitle;
    private TextView tvDashSubtitle;

    private LinearLayout cardHero;
    private TextView tvHeroLabel;
    private TextView tvHeroThemeName;
    private TextView tvHeroModeInfo;
    private View heroDot1;
    private View heroDot2;
    private View heroDot3;
    private TextView btnHeroBrowseThemes;
    private TextView btnHeroColorCreator;
    private LinearLayout sectionsContainer;

    private String expandedSectionKey = SEC_HOME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        themeManager = ThemeManager.getInstance(this);
        settingsManager = SettingsManager.getInstance(this);
        themeManager.applyNightMode();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customization);

        String requestedSection = getIntent().getStringExtra(EXTRA_EXPAND_SECTION);
        if (requestedSection != null && !requestedSection.isEmpty()) {
            expandedSectionKey = requestedSection;
        }

        bindViews();
        setupTopListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void bindViews() {
        rootLayout = findViewById(R.id.customization_root);
        btnBack = findViewById(R.id.btn_custom_dash_back);
        btnPresets = findViewById(R.id.btn_dash_presets);
        btnReset = findViewById(R.id.btn_dash_reset);
        tvDashTitle = findViewById(R.id.tv_dash_title);
        tvDashSubtitle = findViewById(R.id.tv_dash_subtitle);

        cardHero = findViewById(R.id.card_dash_hero);
        tvHeroLabel = findViewById(R.id.tv_hero_label);
        tvHeroThemeName = findViewById(R.id.tv_hero_theme_name);
        tvHeroModeInfo = findViewById(R.id.tv_hero_mode_info);
        heroDot1 = findViewById(R.id.hero_dot_1);
        heroDot2 = findViewById(R.id.hero_dot_2);
        heroDot3 = findViewById(R.id.hero_dot_3);
        btnHeroBrowseThemes = findViewById(R.id.btn_hero_browse_themes);
        btnHeroColorCreator = findViewById(R.id.btn_hero_color_creator);
        sectionsContainer = findViewById(R.id.customization_sections_container);
    }

    private void setupTopListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnPresets.setOnClickListener(v -> startActivity(new Intent(this, PresetsActivity.class)));
        btnHeroBrowseThemes.setOnClickListener(v -> startActivity(new Intent(this, ThemeGalleryActivity.class)));
        btnHeroColorCreator.setOnClickListener(v -> startActivity(new Intent(this, CustomThemeActivity.class)));

        btnReset.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Reset Customization")
                .setMessage("Restore Home Screen, Icons, Dock, Folders, Clock, Search, Animations, and Gestures to Phase 1 defaults? Saved themes and presets will be kept.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (d, w) -> {
                    settingsManager.resetToDefaults();
                    Toast.makeText(this, "Customization settings reset", Toast.LENGTH_SHORT).show();
                    refreshDashboard();
                })
                .show());
    }

    private void saveAndRefresh() {
        settingsManager.saveSettings(settings);
        refreshDashboard();
    }

    private void refreshDashboard() {
        uiTheme = themeManager.getDisplayTheme(this);
        settings = settingsManager.getSettings().copy();
        ThemeManager.applyStatusBarStyling(this, uiTheme);

        rootLayout.setBackground(themeManager.createThemeBackgroundDrawable(uiTheme));
        btnBack.setColorFilter(uiTheme.getTextPrimaryColor());
        btnPresets.setColorFilter(uiTheme.getPrimaryColor());
        btnReset.setColorFilter(uiTheme.getTextSecondaryColor());
        tvDashTitle.setTextColor(uiTheme.getTextPrimaryColor());
        tvDashSubtitle.setTextColor(uiTheme.getTextSecondaryColor());

        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);
        cardHero.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getSurfaceColor(),
                stroke,
                ThemeManager.dpToPx(this, 20),
                2
        ));

        ThemeModel rawActive = themeManager.getActiveTheme();
        tvHeroLabel.setTextColor(uiTheme.getPrimaryColor());
        tvHeroThemeName.setText(rawActive.getName());
        tvHeroThemeName.setTextColor(uiTheme.getTextPrimaryColor());
        tvHeroModeInfo.setText(themeManager.getNightModeLabel()
                + " · " + settings.homeGridColumns + "x" + settings.homeGridRows + " Grid"
                + " · " + settings.dockStyle);
        tvHeroModeInfo.setTextColor(uiTheme.getTextSecondaryColor());

        int dotRad = ThemeManager.dpToPx(this, 9);
        heroDot1.setBackground(themeManager.createRoundedDrawable(rawActive.getPrimaryColor(), 0, dotRad, 0));
        heroDot2.setBackground(themeManager.createRoundedDrawable(rawActive.getSecondaryColor(), 0, dotRad, 0));
        heroDot3.setBackground(themeManager.createRoundedDrawable(rawActive.getAccentColor(), 0, dotRad, 0));

        int btnRad = ThemeManager.dpToPx(this, 13);
        btnHeroBrowseThemes.setBackground(themeManager.createRoundedDrawable(uiTheme.getPrimaryColor(), 0, btnRad, 0));
        btnHeroBrowseThemes.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));

        btnHeroColorCreator.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getSecondaryColor(), 34), 0, btnRad, 0));
        btnHeroColorCreator.setTextColor(uiTheme.getSecondaryColor());

        buildAllSections();
    }

    private void buildAllSections() {
        sectionsContainer.removeAllViews();

        // 1. Themes & Colors
        addSectionCard(SEC_THEMES, R.drawable.ic_palette, "Themes & Colors",
                themeManager.getAllThemes().size() + " themes · " + themeManager.getFavoriteIds().size() + " favorites",
                content -> {
                    addActionButton(content, "Browse 108+ Preset Themes", true,
                            v -> startActivity(new Intent(this, ThemeGalleryActivity.class)));
                    addActionButton(content, "Open Custom HEX & Gradient Creator", false,
                            v -> startActivity(new Intent(this, CustomThemeActivity.class)));
                });

        // 2. Light & Dark Mode
        addSectionCard(SEC_NIGHT_MODE, R.drawable.ic_sun_moon, "Light & Dark Mode",
                themeManager.getNightModeLabel(),
                content -> {
                    String currentMode = nightModeToOption(themeManager.getNightMode());
                    addOptionGroup(content, "Appearance Mode",
                            Arrays.asList("Light", "Dark", "System", "Auto Schedule"),
                            currentMode,
                            selected -> {
                                int mode = optionToNightMode(selected);
                                themeManager.setNightMode(mode);
                                refreshDashboard();
                            });

                    if (themeManager.getNightMode() == ThemeManager.NIGHT_MODE_AUTO_SCHEDULE) {
                        addSliderRow(content, "Auto Dark Start Hour", themeManager.getAutoDarkStartHour(), 16, 23, ":00",
                                val -> {
                                    themeManager.setAutoDarkSchedule(val, themeManager.getAutoDarkEndHour());
                                    refreshDashboard();
                                });
                        addSliderRow(content, "Auto Dark End Hour", themeManager.getAutoDarkEndHour(), 4, 10, ":00",
                                val -> {
                                    themeManager.setAutoDarkSchedule(themeManager.getAutoDarkStartHour(), val);
                                    refreshDashboard();
                                });
                    }
                });

        // 3. Home Screen
        addSectionCard(SEC_HOME, R.drawable.ic_home, "Home Screen",
                settings.homeBackgroundMode + " · " + settings.homeGridColumns + "x" + settings.homeGridRows + " Grid",
                content -> {
                    addOptionGroup(content, "Wallpaper / Background Style",
                            Arrays.asList("Theme", "Custom Color", "Soft Mesh", "Editorial Paper"),
                            settings.homeBackgroundMode,
                            val -> {
                                settings.homeBackgroundMode = val;
                                saveAndRefresh();
                            });
                    if ("Custom Color".equals(settings.homeBackgroundMode)) {
                        addColorRow(content, "Custom Home Background", settings.homeCustomBgColor, c -> {
                            settings.homeCustomBgColor = c;
                            saveAndRefresh();
                        });
                    }
                    addOptionGroup(content, "Grid Columns",
                            Arrays.asList("3", "4", "5"),
                            String.valueOf(settings.homeGridColumns),
                            val -> {
                                settings.homeGridColumns = Integer.parseInt(val);
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Grid Rows",
                            Arrays.asList("4", "5", "6"),
                            String.valueOf(settings.homeGridRows),
                            val -> {
                                settings.homeGridRows = Integer.parseInt(val);
                                saveAndRefresh();
                            });
                    addSliderRow(content, "Horizontal Grid Spacing", settings.homeGridHorizontalSpacingDp, 6, 26, "dp",
                            val -> {
                                settings.homeGridHorizontalSpacingDp = val;
                                saveAndRefresh();
                            });
                    addSliderRow(content, "Vertical Grid Spacing", settings.homeGridVerticalSpacingDp, 8, 28, "dp",
                            val -> {
                                settings.homeGridVerticalSpacingDp = val;
                                saveAndRefresh();
                            });
                    addSwitchRow(content, "Show Page Dots Indicator", settings.homeShowPageIndicator,
                            checked -> {
                                settings.homeShowPageIndicator = checked;
                                saveAndRefresh();
                            });
                });

        // 4. App Icons
        addSectionCard(SEC_ICONS, R.drawable.ic_apps, "App Icons",
                settings.iconShape + " · " + settings.iconSizeDp + "dp · " + settings.iconPackStyle,
                content -> {
                    addSliderRow(content, "Icon Size", settings.iconSizeDp, 42, 68, "dp",
                            val -> {
                                settings.iconSizeDp = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Icon Shape",
                            Arrays.asList("Squircle", "Circle", "Rounded", "Soft Leaf"),
                            settings.iconShape,
                            val -> {
                                settings.iconShape = val;
                                saveAndRefresh();
                            });
                    addSwitchRow(content, "Show Icon Labels", settings.iconShowLabels,
                            checked -> {
                                settings.iconShowLabels = checked;
                                saveAndRefresh();
                            });
                    addSliderRow(content, "Label Size", settings.iconLabelSizeSp, 10, 15, "sp",
                            val -> {
                                settings.iconLabelSizeSp = val;
                                saveAndRefresh();
                            });
                    addSliderRow(content, "Icon Tile Padding", settings.iconSpacingDp, 4, 20, "dp",
                            val -> {
                                settings.iconSpacingDp = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Icon Pack Style (Foundation)",
                            Arrays.asList("Adaptive Theme", "Glass Tint", "Monochrome", "Vibrant Fill"),
                            settings.iconPackStyle,
                            val -> {
                                settings.iconPackStyle = val;
                                saveAndRefresh();
                            });
                });

        // 5. Dock
        addSectionCard(SEC_DOCK, R.drawable.ic_dock, "Dock",
                settings.dockStyle + " · " + settings.dockTransparencyPercent + "% Opacity",
                content -> {
                    addOptionGroup(content, "Dock Style",
                            Arrays.asList("Floating Glass", "Full Bar", "Minimal Pill", "Hidden"),
                            settings.dockStyle,
                            val -> {
                                settings.dockStyle = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Dock Background Source",
                            Arrays.asList("Surface", "Primary Tint", "Custom"),
                            settings.dockColorMode,
                            val -> {
                                settings.dockColorMode = val;
                                saveAndRefresh();
                            });
                    if ("Custom".equals(settings.dockColorMode)) {
                        addColorRow(content, "Dock Custom Color", settings.dockCustomColor, c -> {
                            settings.dockCustomColor = c;
                            saveAndRefresh();
                        });
                    }
                    addSliderRow(content, "Dock Opacity", settings.dockTransparencyPercent, 20, 100, "%",
                            val -> {
                                settings.dockTransparencyPercent = val;
                                saveAndRefresh();
                            });
                    addSwitchRow(content, "Frosted Blur Highlight", settings.dockBlurAppearance,
                            checked -> {
                                settings.dockBlurAppearance = checked;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Dock Size",
                            Arrays.asList("Compact", "Medium", "Large"),
                            settings.dockSize,
                            val -> {
                                settings.dockSize = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Dock Position",
                            Arrays.asList("Floating Bottom", "Anchored Bottom"),
                            settings.dockPosition,
                            val -> {
                                settings.dockPosition = val;
                                saveAndRefresh();
                            });
                });

        // 6. Folders
        addSectionCard(SEC_FOLDERS, R.drawable.ic_folder, "Folders",
                settings.folderStyle + " · " + settings.folderShape + " · " + settings.folderLayout,
                content -> {
                    addOptionGroup(content, "Folder Style",
                            Arrays.asList("Frosted Glass", "Solid Card", "Tinted Surface"),
                            settings.folderStyle,
                            val -> {
                                settings.folderStyle = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Folder Shape",
                            Arrays.asList("Squircle", "Circle", "Rounded Square"),
                            settings.folderShape,
                            val -> {
                                settings.folderShape = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Folder Color Source",
                            Arrays.asList("Surface", "Primary Tint", "Custom"),
                            settings.folderColorMode,
                            val -> {
                                settings.folderColorMode = val;
                                saveAndRefresh();
                            });
                    if ("Custom".equals(settings.folderColorMode)) {
                        addColorRow(content, "Folder Custom Color", settings.folderCustomColor, c -> {
                            settings.folderCustomColor = c;
                            saveAndRefresh();
                        });
                    }
                    addOptionGroup(content, "Folder Popup Layout",
                            Arrays.asList("2x2 Grid", "3x3 Grid"),
                            settings.folderLayout,
                            val -> {
                                settings.folderLayout = val;
                                saveAndRefresh();
                            });
                });

        // 7. Widgets
        addSectionCard(SEC_WIDGETS, R.drawable.ic_widgets, "Widgets",
                (settings.widgetVisible ? settings.widgetStyle + " · " + settings.widgetSize : "Hidden"),
                content -> {
                    addSwitchRow(content, "Show Theme Widget on Home", settings.widgetVisible,
                            checked -> {
                                settings.widgetVisible = checked;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Widget Appearance",
                            Arrays.asList("Frosted Card", "Solid Surface", "Outlined Minimal"),
                            settings.widgetStyle,
                            val -> {
                                settings.widgetStyle = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Widget Size",
                            Arrays.asList("Compact", "Medium", "Large"),
                            settings.widgetSize,
                            val -> {
                                settings.widgetSize = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Widget Position",
                            Arrays.asList("Below Clock", "Middle Canvas"),
                            settings.widgetPosition,
                            val -> {
                                settings.widgetPosition = val;
                                saveAndRefresh();
                            });
                    addSliderRow(content, "Widget Corner Radius", settings.widgetCornerRadiusDp, 10, 32, "dp",
                            val -> {
                                settings.widgetCornerRadiusDp = val;
                                saveAndRefresh();
                            });
                });

        // 8. Clock
        addSectionCard(SEC_CLOCK, R.drawable.ic_clock, "Clock",
                settings.clockStyle + " · " + settings.clockFontSizeSp + "sp",
                content -> {
                    addOptionGroup(content, "Clock Style",
                            Arrays.asList("Editorial Bold", "Classic Clean", "Compact Pill", "Dual Stack"),
                            settings.clockStyle,
                            val -> {
                                settings.clockStyle = val;
                                saveAndRefresh();
                            });
                    addSliderRow(content, "Clock Font Size", settings.clockFontSizeSp, 28, 62, "sp",
                            val -> {
                                settings.clockFontSizeSp = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Clock Color",
                            Arrays.asList("Auto Contrast", "Primary", "Accent", "Custom"),
                            settings.clockColorMode,
                            val -> {
                                settings.clockColorMode = val;
                                saveAndRefresh();
                            });
                    if ("Custom".equals(settings.clockColorMode)) {
                        addColorRow(content, "Clock Custom Color", settings.clockCustomColor, c -> {
                            settings.clockCustomColor = c;
                            saveAndRefresh();
                        });
                    }
                    addSwitchRow(content, "Show Date Below Clock", settings.clockShowDate,
                            checked -> {
                                settings.clockShowDate = checked;
                                saveAndRefresh();
                            });
                    addSwitchRow(content, "Use 24-Hour Clock", settings.clock24Hour,
                            checked -> {
                                settings.clock24Hour = checked;
                                saveAndRefresh();
                            });
                });

        // 9. Search Bar
        addSectionCard(SEC_SEARCH, R.drawable.ic_search, "Search Bar",
                settings.searchBarStyle + " · " + settings.searchBarPosition,
                content -> {
                    addOptionGroup(content, "Search Bar Style",
                            Arrays.asList("Frosted Pill", "Solid Card", "Minimal Line", "Hidden"),
                            settings.searchBarStyle,
                            val -> {
                                settings.searchBarStyle = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Search Bar Color",
                            Arrays.asList("Surface", "Primary Tint", "Custom"),
                            settings.searchBarColorMode,
                            val -> {
                                settings.searchBarColorMode = val;
                                saveAndRefresh();
                            });
                    if ("Custom".equals(settings.searchBarColorMode)) {
                        addColorRow(content, "Search Bar Custom Color", settings.searchBarCustomColor, c -> {
                            settings.searchBarCustomColor = c;
                            saveAndRefresh();
                        });
                    }
                    addOptionGroup(content, "Search Bar Shape",
                            Arrays.asList("Full Pill", "Rounded", "Soft Square"),
                            settings.searchBarShape,
                            val -> {
                                settings.searchBarShape = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Search Bar Position",
                            Arrays.asList("Top", "Above Dock"),
                            settings.searchBarPosition,
                            val -> {
                                settings.searchBarPosition = val;
                                saveAndRefresh();
                            });
                });

        // 10. Animations
        addSectionCard(SEC_ANIMATIONS, R.drawable.ic_animation, "Animations",
                settings.reduceAnimations ? "Reduced (Max Performance)" : (settings.animationSpeed + " · " + settings.animationStyle),
                content -> {
                    addOptionGroup(content, "Animation Speed",
                            Arrays.asList("Instant", "Fast", "Normal", "Smooth Slow"),
                            settings.animationSpeed,
                            val -> {
                                settings.animationSpeed = val;
                                saveAndRefresh();
                            });
                    addOptionGroup(content, "Transition Style",
                            Arrays.asList("iOS Spring", "Crisp Fade", "Gentle Scale"),
                            settings.animationStyle,
                            val -> {
                                settings.animationStyle = val;
                                saveAndRefresh();
                            });
                    addSwitchRow(content, "Smooth Screen Transitions", settings.smoothTransitions,
                            checked -> {
                                settings.smoothTransitions = checked;
                                saveAndRefresh();
                            });
                    addSwitchRow(content, "Reduce Animations (Best for 4GB RAM)", settings.reduceAnimations,
                            checked -> {
                                settings.reduceAnimations = checked;
                                saveAndRefresh();
                            });
                });

        // 11. Gestures
        addSectionCard(SEC_GESTURES, R.drawable.ic_gesture, "Gestures (Home Preview)",
                "Up: " + settings.gestureSwipeUp + " · 2xTap: " + settings.gestureDoubleTap,
                content -> {
                    addInfoBanner(content, "Phase 1 Scope: These gestures work live on the Super Launcher Home screen canvas. System-wide app drawer/notification shade actions are reserved for future phases.");
                    List<String> actions = Arrays.asList("Customization", "Themes", "Presets", "Toggle Dark/Light", "Color Creator", "None");
                    addOptionGroup(content, "Swipe Up Action", actions, settings.gestureSwipeUp, val -> {
                        settings.gestureSwipeUp = val;
                        saveAndRefresh();
                    });
                    addOptionGroup(content, "Swipe Down Action", actions, settings.gestureSwipeDown, val -> {
                        settings.gestureSwipeDown = val;
                        saveAndRefresh();
                    });
                    addOptionGroup(content, "Double Tap Action", actions, settings.gestureDoubleTap, val -> {
                        settings.gestureDoubleTap = val;
                        saveAndRefresh();
                    });
                    addOptionGroup(content, "Pinch Gesture Action", Arrays.asList("Presets", "Customization", "Themes", "None"),
                            settings.gesturePinch, val -> {
                                settings.gesturePinch = val;
                                saveAndRefresh();
                            });
                });

        // 12. Saved UI Presets
        addSectionCard(SEC_PRESETS, R.drawable.ic_bookmark, "Saved UI Presets",
                settingsManager.getSavedPresets().size() + " saved setups",
                content -> {
                    addActionButton(content, "Manage Saved UI Presets", true,
                            v -> startActivity(new Intent(this, PresetsActivity.class)));
                });
    }

    private interface ContentBuilder {
        void build(LinearLayout content);
    }

    private interface OptionSelectedListener {
        void onSelected(String value);
    }

    private interface IntChangeListener {
        void onChanged(int value);
    }

    private interface BoolChangeListener {
        void onChanged(boolean checked);
    }

    private void addSectionCard(String key, int iconRes, String title, String summary, ContentBuilder builder) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_setting_section, sectionsContainer, false);
        LinearLayout cardRoot = card.findViewById(R.id.section_card_root);
        LinearLayout header = card.findViewById(R.id.section_header);
        View iconBadge = card.findViewById(R.id.section_icon_badge);
        ImageView ivIcon = card.findViewById(R.id.iv_section_icon);
        TextView tvTitle = card.findViewById(R.id.tv_section_title);
        TextView tvSummary = card.findViewById(R.id.tv_section_summary);
        ImageView ivChevron = card.findViewById(R.id.iv_section_chevron);
        LinearLayout content = card.findViewById(R.id.section_content);

        boolean isExpanded = key.equals(expandedSectionKey);
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), isExpanded ? 85 : 40);
        cardRoot.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getSurfaceColor(),
                stroke,
                ThemeManager.dpToPx(this, 18),
                isExpanded ? 3 : 2
        ));

        iconBadge.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getPrimaryColor(), 30),
                0,
                ThemeManager.dpToPx(this, 12),
                0
        ));
        ivIcon.setImageResource(iconRes);
        ivIcon.setColorFilter(uiTheme.getPrimaryColor());

        tvTitle.setText(title);
        tvTitle.setTextColor(uiTheme.getTextPrimaryColor());
        tvSummary.setText(summary);
        tvSummary.setTextColor(uiTheme.getTextSecondaryColor());
        ivChevron.setColorFilter(uiTheme.getTextSecondaryColor());
        ivChevron.setRotation(isExpanded ? 90f : 0f);

        if (isExpanded) {
            content.setVisibility(View.VISIBLE);
            builder.build(content);
        } else {
            content.setVisibility(View.GONE);
        }

        header.setOnClickListener(v -> {
            expandedSectionKey = isExpanded ? "" : key;
            buildAllSections();
        });

        sectionsContainer.addView(card);
    }

    private void addOptionGroup(LinearLayout parent, String label, List<String> options, String current, OptionSelectedListener listener) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(12f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setTextColor(uiTheme.getTextSecondaryColor());
        tv.setPadding(0, ThemeManager.dpToPx(this, 6), 0, ThemeManager.dpToPx(this, 6));
        parent.addView(tv);

        // Wrap pills cleanly in rows of up to 3 items so text never truncates on compact phones
        LinearLayout row = null;
        int margin = ThemeManager.dpToPx(this, 6);
        int padH = ThemeManager.dpToPx(this, 10);
        int padV = ThemeManager.dpToPx(this, 8);
        int radius = ThemeManager.dpToPx(this, 12);
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 40);

        for (int i = 0; i < options.size(); i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                rlp.bottomMargin = margin;
                row.setLayoutParams(rlp);
                parent.addView(row);
            }
            String option = options.get(i);
            boolean selected = option.equals(current);
            TextView pill = new TextView(this);
            pill.setText(option);
            pill.setTextSize(12f);
            pill.setGravity(android.view.Gravity.CENTER);
            pill.setPadding(padH, padV, padH, padV);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 3 != 2 && i != options.size() - 1) {
                lp.marginEnd = margin;
            }
            pill.setLayoutParams(lp);

            if (selected) {
                pill.setBackground(themeManager.createRoundedDrawable(uiTheme.getPrimaryColor(), 0, radius, 0));
                pill.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));
                pill.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                pill.setBackground(themeManager.createRoundedDrawable(uiTheme.getBackgroundColor(), stroke, radius, 1));
                pill.setTextColor(uiTheme.getTextPrimaryColor());
            }
            pill.setOnClickListener(v -> listener.onSelected(option));
            row.addView(pill);
        }
    }

    private void addSliderRow(LinearLayout parent, String label, int value, int min, int max, String unit, IntChangeListener listener) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setPadding(0, ThemeManager.dpToPx(this, 6), 0, ThemeManager.dpToPx(this, 2));

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(13f);
        tvLabel.setTextColor(uiTheme.getTextPrimaryColor());
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvVal = new TextView(this);
        tvVal.setText(value + unit);
        tvVal.setTextSize(12f);
        tvVal.setTypeface(null, android.graphics.Typeface.BOLD);
        tvVal.setTextColor(uiTheme.getPrimaryColor());

        header.addView(tvLabel);
        header.addView(tvVal);
        parent.addView(header);

        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(Math.max(0, Math.min(max - min, value - min)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    tvVal.setText((min + progress) + unit);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                listener.onChanged(min + seekBar.getProgress());
            }
        });
        parent.addView(sb);
    }

    private void addSwitchRow(LinearLayout parent, String label, boolean checked, BoolChangeListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(0, ThemeManager.dpToPx(this, 4), 0, ThemeManager.dpToPx(this, 4));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(13f);
        tv.setTextColor(uiTheme.getTextPrimaryColor());
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        SwitchMaterial sw = new SwitchMaterial(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onChanged(isChecked));

        row.addView(tv);
        row.addView(sw);
        parent.addView(row);
    }

    private void addColorRow(LinearLayout parent, String label, int color, ColorPickerDialog.OnColorSelectedListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        int pad = ThemeManager.dpToPx(this, 10);
        row.setPadding(pad, pad, pad, pad);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = ThemeManager.dpToPx(this, 4);
        lp.bottomMargin = ThemeManager.dpToPx(this, 6);
        row.setLayoutParams(lp);

        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 40);
        row.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getBackgroundColor(), stroke, ThemeManager.dpToPx(this, 12), 1));

        View dot = new View(this);
        int sz = ThemeManager.dpToPx(this, 24);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(sz, sz);
        dlp.marginEnd = ThemeManager.dpToPx(this, 10);
        dot.setLayoutParams(dlp);
        dot.setBackground(themeManager.createRoundedDrawable(color, stroke, sz / 2f, 2));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(13f);
        tv.setTextColor(uiTheme.getTextPrimaryColor());
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView hex = new TextView(this);
        hex.setText(ThemeModel.toHex(color));
        hex.setTextSize(12f);
        hex.setTextColor(uiTheme.getTextSecondaryColor());

        row.addView(dot);
        row.addView(tv);
        row.addView(hex);
        row.setOnClickListener(v -> ColorPickerDialog.show(this, label, color, uiTheme, listener));
        parent.addView(row);
    }

    private void addActionButton(LinearLayout parent, String label, boolean primary, View.OnClickListener clickListener) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextSize(13f);
        btn.setTypeface(null, android.graphics.Typeface.BOLD);
        btn.setGravity(android.view.Gravity.CENTER);
        int padV = ThemeManager.dpToPx(this, 12);
        btn.setPadding(0, padV, 0, padV);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = ThemeManager.dpToPx(this, 6);
        btn.setLayoutParams(lp);

        int radius = ThemeManager.dpToPx(this, 13);
        if (primary) {
            btn.setBackground(themeManager.createRoundedDrawable(uiTheme.getPrimaryColor(), 0, radius, 0));
            btn.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));
        } else {
            btn.setBackground(themeManager.createRoundedDrawable(
                    ThemeManager.withAlpha(uiTheme.getPrimaryColor(), 26), 0, radius, 0));
            btn.setTextColor(uiTheme.getPrimaryColor());
        }
        btn.setOnClickListener(clickListener);
        parent.addView(btn);
    }

    private void addInfoBanner(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(12f);
        tv.setTextColor(uiTheme.getTextSecondaryColor());
        int pad = ThemeManager.dpToPx(this, 10);
        tv.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = ThemeManager.dpToPx(this, 6);
        tv.setLayoutParams(lp);
        tv.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getPrimaryColor(), 18),
                0,
                ThemeManager.dpToPx(this, 12),
                0
        ));
        parent.addView(tv);
    }

    private String nightModeToOption(int mode) {
        if (mode == ThemeManager.NIGHT_MODE_LIGHT) return "Light";
        if (mode == ThemeManager.NIGHT_MODE_DARK) return "Dark";
        if (mode == ThemeManager.NIGHT_MODE_AUTO_SCHEDULE) return "Auto Schedule";
        return "System";
    }

    private int optionToNightMode(String opt) {
        if ("Light".equals(opt)) return ThemeManager.NIGHT_MODE_LIGHT;
        if ("Dark".equals(opt)) return ThemeManager.NIGHT_MODE_DARK;
        if ("Auto Schedule".equals(opt)) return ThemeManager.NIGHT_MODE_AUTO_SCHEDULE;
        return ThemeManager.NIGHT_MODE_SYSTEM;
    }
}
