package com.superlauncher.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Super Launcher Phase 1 Home Screen Preview & Launcher Entry Point.
 * Dynamically renders the iPhone-inspired home layout, clock, search bar, widget,
 * icon grid, interactive folder preview, frosted dock, and Phase 1 gesture actions
 * from ThemeManager and SettingsManager.
 */
public class MainActivity extends AppCompatActivity {

    private static class HomeShortcutItem {
        final String label;
        final int iconRes;
        final boolean isFolder;
        final Runnable action;

        HomeShortcutItem(String label, int iconRes, boolean isFolder, Runnable action) {
            this.label = label;
            this.iconRes = iconRes;
            this.isFolder = isFolder;
            this.action = action;
        }
    }

    private ThemeManager themeManager;
    private SettingsManager settingsManager;
    private ThemeModel uiTheme;
    private LauncherSettingsModel settings;

    private FrameLayout homeRoot;
    private LinearLayout mainColumn;
    private TextView tvPhaseBadge;
    private TextView tvActiveTheme;
    private ImageButton btnQuickCustomize;

    private FrameLayout searchTopSlot;
    private FrameLayout searchBottomSlot;
    private LinearLayout searchBarView;
    private ImageView ivSearchIcon;
    private TextView tvSearchPlaceholder;

    private LinearLayout clockContainer;
    private TextView tvClock;
    private TextView tvDate;

    private FrameLayout widgetTopSlot;
    private FrameLayout widgetMiddleSlot;
    private LinearLayout widgetCard;
    private TextView tvWidgetTitle;
    private TextView tvWidgetSubtitle;
    private View widgetDot1, widgetDot2, widgetDot3, widgetDot4, widgetDot5;
    private TextView btnWidgetAction;

    private LinearLayout homeIconGrid;
    private LinearLayout pageIndicator;
    private View pageDot1;
    private View pageDot2;
    private LinearLayout dockContainer;

    private GestureDetector gestureDetector;
    private ScaleGestureDetector scaleGestureDetector;
    private boolean timeReceiverRegistered = false;

    private final BroadcastReceiver timeTickReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateClockText();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        themeManager = ThemeManager.getInstance(this);
        settingsManager = SettingsManager.getInstance(this);
        themeManager.applyNightMode();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupGestures();
        setupStaticListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!timeReceiverRegistered) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_TIME_TICK);
            filter.addAction(Intent.ACTION_TIME_CHANGED);
            filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
            ContextCompat.registerReceiver(
                    this,
                    timeTickReceiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
            );
            timeReceiverRegistered = true;
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (timeReceiverRegistered) {
            unregisterReceiver(timeTickReceiver);
            timeReceiverRegistered = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderLauncherHome();
        runEntranceAnimation();
    }

    private void bindViews() {
        homeRoot = findViewById(R.id.home_root);
        mainColumn = findViewById(R.id.home_main_column);
        tvPhaseBadge = findViewById(R.id.tv_home_phase_badge);
        tvActiveTheme = findViewById(R.id.tv_home_active_theme);
        btnQuickCustomize = findViewById(R.id.btn_home_quick_customize);

        searchTopSlot = findViewById(R.id.search_bar_top_slot);
        searchBottomSlot = findViewById(R.id.search_bar_bottom_slot);
        searchBarView = findViewById(R.id.home_search_bar);
        ivSearchIcon = findViewById(R.id.iv_search_icon);
        tvSearchPlaceholder = findViewById(R.id.tv_search_placeholder);

        clockContainer = findViewById(R.id.clock_container);
        tvClock = findViewById(R.id.tv_home_clock);
        tvDate = findViewById(R.id.tv_home_date);

        widgetTopSlot = findViewById(R.id.widget_top_slot);
        widgetMiddleSlot = findViewById(R.id.widget_middle_slot);
        widgetCard = findViewById(R.id.card_home_widget);
        tvWidgetTitle = findViewById(R.id.tv_widget_title);
        tvWidgetSubtitle = findViewById(R.id.tv_widget_subtitle);
        widgetDot1 = findViewById(R.id.widget_dot_1);
        widgetDot2 = findViewById(R.id.widget_dot_2);
        widgetDot3 = findViewById(R.id.widget_dot_3);
        widgetDot4 = findViewById(R.id.widget_dot_4);
        widgetDot5 = findViewById(R.id.widget_dot_5);
        btnWidgetAction = findViewById(R.id.btn_widget_action);

        homeIconGrid = findViewById(R.id.home_icon_grid);
        pageIndicator = findViewById(R.id.home_page_indicator);
        pageDot1 = findViewById(R.id.page_dot_1);
        pageDot2 = findViewById(R.id.page_dot_2);
        dockContainer = findViewById(R.id.home_dock_container);
    }

    private void setupStaticListeners() {
        btnQuickCustomize.setOnClickListener(v -> openCustomization(null));
        tvActiveTheme.setOnClickListener(v -> startActivity(new Intent(this, ThemeGalleryActivity.class)));
        btnWidgetAction.setOnClickListener(v -> startActivity(new Intent(this, ThemeGalleryActivity.class)));
        widgetCard.setOnClickListener(v -> openCustomization(CustomizationActivity.SEC_WIDGETS));
        clockContainer.setOnClickListener(v -> openCustomization(CustomizationActivity.SEC_CLOCK));
        searchBarView.setOnClickListener(v -> showQuickSearchDialog());
    }

    private void setupGestures() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 95;
            private static final int SWIPE_VELOCITY = 120;

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                executeGestureAction(settings != null ? settings.gestureDoubleTap : "Toggle Dark/Light");
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) {
                    return false;
                }
                float diffY = e2.getY() - e1.getY();
                float diffX = e2.getX() - e1.getX();
                if (Math.abs(diffY) > Math.abs(diffX) && Math.abs(diffY) > SWIPE_THRESHOLD && Math.abs(velocityY) > SWIPE_VELOCITY) {
                    if (diffY < 0) {
                        executeGestureAction(settings != null ? settings.gestureSwipeUp : "Customization");
                    } else {
                        executeGestureAction(settings != null ? settings.gestureSwipeDown : "Themes");
                    }
                    return true;
                }
                return false;
            }
        });

        scaleGestureDetector = new ScaleGestureDetector(this, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            private boolean triggered = false;

            @Override
            public boolean onScaleBegin(ScaleGestureDetector detector) {
                triggered = false;
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                if (!triggered && Math.abs(detector.getScaleFactor() - 1f) > 0.12f) {
                    triggered = true;
                    executeGestureAction(settings != null ? settings.gesturePinch : "Presets");
                }
                return true;
            }
        });

        homeRoot.setOnTouchListener((v, event) -> {
            scaleGestureDetector.onTouchEvent(event);
            gestureDetector.onTouchEvent(event);
            return false;
        });
    }

    private void executeGestureAction(String action) {
        if (action == null || "None".equals(action)) {
            return;
        }
        switch (action) {
            case "Customization":
                openCustomization(null);
                break;
            case "Themes":
                startActivity(new Intent(this, ThemeGalleryActivity.class));
                break;
            case "Presets":
                startActivity(new Intent(this, PresetsActivity.class));
                break;
            case "Color Creator":
                startActivity(new Intent(this, CustomThemeActivity.class));
                break;
            case "Toggle Dark/Light":
                boolean currentlyDark = themeManager.isEffectiveDarkMode(this);
                themeManager.setNightMode(currentlyDark ? ThemeManager.NIGHT_MODE_LIGHT : ThemeManager.NIGHT_MODE_DARK);
                renderLauncherHome();
                Toast.makeText(this, currentlyDark ? "Switched to Light Mode" : "Switched to Dark Mode", Toast.LENGTH_SHORT).show();
                break;
            case "Search Focus":
                showQuickSearchDialog();
                break;
            default:
                break;
        }
    }

    private void openCustomization(String sectionKey) {
        Intent intent = new Intent(this, CustomizationActivity.class);
        if (sectionKey != null) {
            intent.putExtra(CustomizationActivity.EXTRA_EXPAND_SECTION, sectionKey);
        }
        startActivity(intent);
    }

    private void renderLauncherHome() {
        uiTheme = themeManager.getDisplayTheme(this);
        settings = settingsManager.getSettings().copy();
        ThemeManager.applyStatusBarStyling(this, uiTheme);

        applyHomeBackground();
        applyHeaderStrip();
        applySearchBar();
        applyClock();
        applyWidget();
        applyIconGrid();
        applyPageIndicator();
        applyDock();
    }

    private void applyHomeBackground() {
        if ("Custom Color".equals(settings.homeBackgroundMode)) {
            homeRoot.setBackgroundColor(settings.homeCustomBgColor);
        } else if ("Soft Mesh".equals(settings.homeBackgroundMode)) {
            GradientDrawable mesh = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    new int[]{
                            ThemeManager.blendColors(uiTheme.getBackgroundColor(), uiTheme.getPrimaryColor(), 0.24f),
                            uiTheme.getBackgroundColor(),
                            ThemeManager.blendColors(uiTheme.getBackgroundColor(), uiTheme.getSecondaryColor(), 0.24f)
                    }
            );
            homeRoot.setBackground(mesh);
        } else if ("Editorial Paper".equals(settings.homeBackgroundMode)) {
            int paper = uiTheme.isDark() ? Color.parseColor("#13151A") : Color.parseColor("#F6F4EE");
            homeRoot.setBackgroundColor(paper);
        } else {
            homeRoot.setBackground(themeManager.createThemeBackgroundDrawable(uiTheme));
        }
    }

    private int getEffectiveBgReferenceColor() {
        if ("Custom Color".equals(settings.homeBackgroundMode)) {
            return settings.homeCustomBgColor;
        }
        if ("Editorial Paper".equals(settings.homeBackgroundMode)) {
            return uiTheme.isDark() ? Color.parseColor("#13151A") : Color.parseColor("#F6F4EE");
        }
        return uiTheme.isGradient() ? uiTheme.getGradientColors()[0] : uiTheme.getBackgroundColor();
    }

    private void applyHeaderStrip() {
        int bgRef = getEffectiveBgReferenceColor();
        int onBg = ThemeManager.getReadableTextColor(bgRef);
        int pillFill = ThemeManager.withAlpha(uiTheme.getSurfaceColor(), 195);
        int pillStroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);
        int radius = ThemeManager.dpToPx(this, 14);

        tvPhaseBadge.setBackground(themeManager.createRoundedDrawable(pillFill, pillStroke, radius, 1));
        tvPhaseBadge.setTextColor(uiTheme.getTextPrimaryColor());

        tvActiveTheme.setText(themeManager.getActiveTheme().getName());
        tvActiveTheme.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getPrimaryColor(), 34), 0, radius, 0));
        tvActiveTheme.setTextColor(ThemeManager.calculateRelativeLuminance(bgRef) > 0.45
                ? uiTheme.getPrimaryColor() : onBg);

        btnQuickCustomize.setBackground(themeManager.createRoundedDrawable(pillFill, pillStroke, ThemeManager.dpToPx(this, 17), 1));
        btnQuickCustomize.setColorFilter(uiTheme.getTextPrimaryColor());
    }

    private void applySearchBar() {
        if ("Hidden".equals(settings.searchBarStyle)) {
            searchBarView.setVisibility(View.GONE);
            searchTopSlot.setVisibility(View.GONE);
            searchBottomSlot.setVisibility(View.GONE);
            return;
        }
        searchBarView.setVisibility(View.VISIBLE);

        // Move searchBarView cleanly to the chosen slot
        ViewGroup currentParent = (ViewGroup) searchBarView.getParent();
        FrameLayout targetSlot = "Top".equals(settings.searchBarPosition) ? searchTopSlot : searchBottomSlot;
        if (currentParent != targetSlot) {
            if (currentParent != null) {
                currentParent.removeView(searchBarView);
            }
            targetSlot.addView(searchBarView);
        }
        searchTopSlot.setVisibility("Top".equals(settings.searchBarPosition) ? View.VISIBLE : View.GONE);
        searchBottomSlot.setVisibility("Top".equals(settings.searchBarPosition) ? View.GONE : View.VISIBLE);

        float radiusDp = 22f;
        if ("Rounded".equals(settings.searchBarShape)) {
            radiusDp = 14f;
        } else if ("Soft Square".equals(settings.searchBarShape)) {
            radiusDp = 8f;
        }
        int radiusPx = ThemeManager.dpToPx(this, radiusDp);

        int baseColor = uiTheme.getSurfaceColor();
        if ("Primary Tint".equals(settings.searchBarColorMode)) {
            baseColor = ThemeManager.blendColors(uiTheme.getSurfaceColor(), uiTheme.getPrimaryColor(), 0.25f);
        } else if ("Custom".equals(settings.searchBarColorMode)) {
            baseColor = settings.searchBarCustomColor;
        }

        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 50);
        if ("Minimal Line".equals(settings.searchBarStyle)) {
            searchBarView.setBackground(themeManager.createRoundedDrawable(Color.TRANSPARENT, stroke, radiusPx, 3));
            int textOnBg = ThemeManager.getReadableTextColor(getEffectiveBgReferenceColor());
            ivSearchIcon.setColorFilter(textOnBg);
            tvSearchPlaceholder.setTextColor(ThemeManager.withAlpha(textOnBg, 195));
        } else {
            int alpha = "Frosted Pill".equals(settings.searchBarStyle) ? 84 : 100;
            searchBarView.setBackground(themeManager.createGlassSurface(baseColor, alpha, stroke, radiusPx, 2));
            int textCol = ThemeManager.getReadableTextColor(baseColor);
            ivSearchIcon.setColorFilter(uiTheme.getPrimaryColor());
            tvSearchPlaceholder.setTextColor(ThemeManager.withAlpha(textCol, 175));
        }
    }

    private void applyClock() {
        updateClockText();
        int bgRef = getEffectiveBgReferenceColor();
        int clockColor = ThemeManager.getReadableTextColor(bgRef);
        if ("Primary".equals(settings.clockColorMode)) {
            clockColor = uiTheme.getPrimaryColor();
        } else if ("Accent".equals(settings.clockColorMode)) {
            clockColor = uiTheme.getAccentColor();
        } else if ("Custom".equals(settings.clockColorMode)) {
            clockColor = settings.clockCustomColor;
        }

        tvClock.setTextSize(settings.clockFontSizeSp);
        tvClock.setTextColor(clockColor);
        tvDate.setVisibility(settings.clockShowDate ? View.VISIBLE : View.GONE);
        tvDate.setTextColor(ThemeManager.withAlpha(clockColor, 200));

        clockContainer.setBackground(null);
        clockContainer.setPadding(0, ThemeManager.dpToPx(this, 4), 0, ThemeManager.dpToPx(this, 8));

        if ("Classic Clean".equals(settings.clockStyle)) {
            clockContainer.setGravity(Gravity.START);
            tvClock.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL);
        } else if ("Compact Pill".equals(settings.clockStyle)) {
            clockContainer.setGravity(Gravity.CENTER_HORIZONTAL);
            tvClock.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            int padH = ThemeManager.dpToPx(this, 22);
            int padV = ThemeManager.dpToPx(this, 10);
            clockContainer.setPadding(padH, padV, padH, padV);
            clockContainer.setBackground(themeManager.createGlassSurface(
                    uiTheme.getSurfaceColor(),
                    78,
                    ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45),
                    ThemeManager.dpToPx(this, 22),
                    2
            ));
            if ("Auto Contrast".equals(settings.clockColorMode)) {
                tvClock.setTextColor(uiTheme.getTextPrimaryColor());
                tvDate.setTextColor(uiTheme.getTextSecondaryColor());
            }
        } else if ("Dual Stack".equals(settings.clockStyle)) {
            clockContainer.setGravity(Gravity.CENTER_HORIZONTAL);
            tvClock.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
        } else {
            // Editorial Bold
            clockContainer.setGravity(Gravity.CENTER_HORIZONTAL);
            tvClock.setTypeface(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD);
        }
    }

    private void updateClockText() {
        if (settings == null || tvClock == null) {
            return;
        }
        Date now = new Date();
        String timePattern = settings.clock24Hour ? "HH:mm" : "hh:mm";
        tvClock.setText(new SimpleDateFormat(timePattern, Locale.getDefault()).format(now));
        tvDate.setText(new SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now));
    }

    private void applyWidget() {
        if (!settings.widgetVisible) {
            widgetTopSlot.setVisibility(View.GONE);
            widgetMiddleSlot.setVisibility(View.GONE);
            return;
        }

        ViewGroup parent = (ViewGroup) widgetCard.getParent();
        FrameLayout target = "Middle Canvas".equals(settings.widgetPosition) ? widgetMiddleSlot : widgetTopSlot;
        if (parent != target) {
            if (parent != null) {
                parent.removeView(widgetCard);
            }
            target.addView(widgetCard);
        }
        widgetTopSlot.setVisibility("Middle Canvas".equals(settings.widgetPosition) ? View.GONE : View.VISIBLE);
        widgetMiddleSlot.setVisibility("Middle Canvas".equals(settings.widgetPosition) ? View.VISIBLE : View.GONE);

        int pad = ThemeManager.dpToPx(this, "Compact".equals(settings.widgetSize) ? 10 : ("Large".equals(settings.widgetSize) ? 18 : 14));
        widgetCard.setPadding(pad, pad, pad, pad);

        int radiusPx = ThemeManager.dpToPx(this, settings.widgetCornerRadiusDp);
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 55);
        if ("Outlined Minimal".equals(settings.widgetStyle)) {
            widgetCard.setBackground(themeManager.createRoundedDrawable(
                    ThemeManager.withAlpha(uiTheme.getSurfaceColor(), 70), stroke, radiusPx, 3));
        } else if ("Solid Surface".equals(settings.widgetStyle)) {
            widgetCard.setBackground(themeManager.createRoundedDrawable(uiTheme.getSurfaceColor(), stroke, radiusPx, 2));
        } else {
            widgetCard.setBackground(themeManager.createGlassSurface(uiTheme.getSurfaceColor(), 86, stroke, radiusPx, 2));
        }

        ThemeModel raw = themeManager.getActiveTheme();
        tvWidgetTitle.setText(raw.getName() + " · " + raw.getCategory());
        tvWidgetTitle.setTextColor(uiTheme.getTextPrimaryColor());

        tvWidgetSubtitle.setText(themeManager.getNightModeLabel()
                + " · " + settingsManager.getSavedPresets().size() + " Presets"
                + ("Large".equals(settings.widgetSize) ? " · Offline Ready" : ""));
        tvWidgetSubtitle.setTextColor(uiTheme.getTextSecondaryColor());

        int dotRad = ThemeManager.dpToPx(this, 7);
        widgetDot1.setBackground(themeManager.createRoundedDrawable(raw.getPrimaryColor(), 0, dotRad, 0));
        widgetDot2.setBackground(themeManager.createRoundedDrawable(raw.getSecondaryColor(), 0, dotRad, 0));
        widgetDot3.setBackground(themeManager.createRoundedDrawable(raw.getAccentColor(), 0, dotRad, 0));
        widgetDot4.setBackground(themeManager.createRoundedDrawable(raw.getSurfaceColor(), stroke, dotRad, 1));
        widgetDot5.setBackground(themeManager.createRoundedDrawable(raw.getBackgroundColor(), stroke, dotRad, 1));

        btnWidgetAction.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getPrimaryColor(), 0, ThemeManager.dpToPx(this, 12), 0));
        btnWidgetAction.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));
    }

    private List<HomeShortcutItem> buildPhase1HomeItems() {
        List<HomeShortcutItem> items = new ArrayList<>();
        items.add(new HomeShortcutItem("Themes", R.drawable.ic_palette, false,
                () -> startActivity(new Intent(this, ThemeGalleryActivity.class))));
        items.add(new HomeShortcutItem("Colors", R.drawable.ic_brush, false,
                () -> startActivity(new Intent(this, CustomThemeActivity.class))));
        items.add(new HomeShortcutItem("Customize", R.drawable.ic_customize, false,
                () -> openCustomization(null)));
        items.add(new HomeShortcutItem("Presets", R.drawable.ic_bookmark, false,
                () -> startActivity(new Intent(this, PresetsActivity.class))));
        items.add(new HomeShortcutItem("Tools", R.drawable.ic_folder, true,
                this::showFolderPreviewDialog));
        items.add(new HomeShortcutItem("Light/Dark", R.drawable.ic_sun_moon, false,
                () -> openCustomization(CustomizationActivity.SEC_NIGHT_MODE)));
        items.add(new HomeShortcutItem("Home Grid", R.drawable.ic_home, false,
                () -> openCustomization(CustomizationActivity.SEC_HOME)));
        items.add(new HomeShortcutItem("Icons", R.drawable.ic_apps, false,
                () -> openCustomization(CustomizationActivity.SEC_ICONS)));
        items.add(new HomeShortcutItem("Dock", R.drawable.ic_dock, false,
                () -> openCustomization(CustomizationActivity.SEC_DOCK)));
        items.add(new HomeShortcutItem("Folders", R.drawable.ic_folder, false,
                () -> openCustomization(CustomizationActivity.SEC_FOLDERS)));
        items.add(new HomeShortcutItem("Widgets", R.drawable.ic_widgets, false,
                () -> openCustomization(CustomizationActivity.SEC_WIDGETS)));
        items.add(new HomeShortcutItem("Clock", R.drawable.ic_clock, false,
                () -> openCustomization(CustomizationActivity.SEC_CLOCK)));
        items.add(new HomeShortcutItem("Search", R.drawable.ic_search, false,
                () -> openCustomization(CustomizationActivity.SEC_SEARCH)));
        items.add(new HomeShortcutItem("Motion", R.drawable.ic_animation, false,
                () -> openCustomization(CustomizationActivity.SEC_ANIMATIONS)));
        items.add(new HomeShortcutItem("Gestures", R.drawable.ic_gesture, false,
                () -> openCustomization(CustomizationActivity.SEC_GESTURES)));
        items.add(new HomeShortcutItem("Favorites", R.drawable.ic_heart_filled, false,
                () -> startActivity(new Intent(this, ThemeGalleryActivity.class))));
        return items;
    }

    private void applyIconGrid() {
        homeIconGrid.removeAllViews();
        List<HomeShortcutItem> items = buildPhase1HomeItems();

        int cols = settings.homeGridColumns;
        int maxItems = Math.min(items.size(), cols * settings.homeGridRows);
        int rowCount = (int) Math.ceil(maxItems / (double) cols);

        int hGap = ThemeManager.dpToPx(this, settings.homeGridHorizontalSpacingDp);
        int vGap = ThemeManager.dpToPx(this, settings.homeGridVerticalSpacingDp);
        int onBg = ThemeManager.getReadableTextColor(getEffectiveBgReferenceColor());

        int index = 0;
        for (int r = 0; r < rowCount; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rlp.bottomMargin = (r == rowCount - 1) ? 0 : vGap;
            row.setLayoutParams(rlp);

            for (int c = 0; c < cols; c++) {
                if (index < maxItems) {
                    View tile = createAppTileView(items.get(index), index, onBg);
                    LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    if (c < cols - 1) {
                        tlp.marginEnd = hGap / 2;
                    }
                    if (c > 0) {
                        tlp.marginStart = hGap / 2;
                    }
                    tile.setLayoutParams(tlp);
                    row.addView(tile);
                    index++;
                } else {
                    View spacer = new View(this);
                    spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                    row.addView(spacer);
                }
            }
            homeIconGrid.addView(row);
        }
    }

    private View createAppTileView(HomeShortcutItem item, int position, int labelColor) {
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);

        int iconSizePx = ThemeManager.dpToPx(this, settings.iconSizeDp);
        int innerPadPx = ThemeManager.dpToPx(this, Math.max(8, settings.iconSpacingDp));

        FrameLayout iconBox = new FrameLayout(this);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(iconSizePx, iconSizePx);
        iconBox.setLayoutParams(boxLp);

        int tileFill = getTileFillColor(position, item.isFolder);
        if (item.isFolder) {
            iconBox.setBackground(createFolderShapeDrawable(tileFill, iconSizePx));
        } else {
            iconBox.setBackground(createIconShapeDrawable(tileFill, iconSizePx));
        }

        ImageView iv = new ImageView(this);
        int ivSize = Math.max(ThemeManager.dpToPx(this, 20), iconSizePx - innerPadPx * 2);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(ivSize, ivSize, Gravity.CENTER);
        iv.setLayoutParams(ivLp);
        iv.setImageResource(item.iconRes);
        iv.setColorFilter(getTileGlyphColor(tileFill));
        iconBox.addView(iv);

        cell.addView(iconBox);

        if (settings.iconShowLabels) {
            TextView tv = new TextView(this);
            tv.setText(item.label);
            tv.setTextSize(settings.iconLabelSizeSp);
            tv.setTextColor(labelColor);
            tv.setGravity(Gravity.CENTER);
            tv.setMaxLines(1);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            tvLp.topMargin = ThemeManager.dpToPx(this, 5);
            tv.setLayoutParams(tvLp);
            cell.addView(tv);
        }

        cell.setOnClickListener(v -> item.action.run());
        return cell;
    }

    private int getTileFillColor(int index, boolean isFolder) {
        if (isFolder) {
            if ("Primary Tint".equals(settings.folderColorMode)) {
                return ThemeManager.blendColors(uiTheme.getSurfaceColor(), uiTheme.getPrimaryColor(), 0.28f);
            }
            if ("Custom".equals(settings.folderColorMode)) {
                return settings.folderCustomColor;
            }
            return ThemeManager.withAlpha(uiTheme.getSurfaceColor(), "Frosted Glass".equals(settings.folderStyle) ? 205 : 255);
        }

        if ("Glass Tint".equals(settings.iconPackStyle)) {
            return ThemeManager.withAlpha(uiTheme.getSurfaceColor(), 195);
        }
        if ("Monochrome".equals(settings.iconPackStyle)) {
            return uiTheme.getSurfaceColor();
        }
        if ("Vibrant Fill".equals(settings.iconPackStyle)) {
            int[] vibrant = new int[]{
                    uiTheme.getPrimaryColor(),
                    uiTheme.getSecondaryColor(),
                    uiTheme.getAccentColor(),
                    ThemeManager.blendColors(uiTheme.getPrimaryColor(), uiTheme.getAccentColor(), 0.5f)
            };
            return vibrant[index % vibrant.length];
        }
        // Adaptive Theme
        int[] palette = new int[]{
                uiTheme.getPrimaryColor(),
                uiTheme.getSecondaryColor(),
                uiTheme.getAccentColor(),
                ThemeManager.blendColors(uiTheme.getPrimaryColor(), uiTheme.getSurfaceColor(), 0.25f)
        };
        return palette[index % palette.length];
    }

    private int getTileGlyphColor(int tileFill) {
        if ("Glass Tint".equals(settings.iconPackStyle) || "Monochrome".equals(settings.iconPackStyle)) {
            return uiTheme.getPrimaryColor();
        }
        return ThemeManager.getReadableTextColor(tileFill);
    }

    private GradientDrawable createIconShapeDrawable(int fillColor, int sizePx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 40);
        gd.setStroke(1, stroke);
        if ("Circle".equals(settings.iconShape)) {
            gd.setCornerRadius(sizePx / 2f);
        } else if ("Rounded".equals(settings.iconShape)) {
            gd.setCornerRadius(sizePx * 0.22f);
        } else if ("Soft Leaf".equals(settings.iconShape)) {
            float big = sizePx * 0.44f;
            float small = sizePx * 0.14f;
            gd.setCornerRadii(new float[]{big, big, small, small, big, big, small, small});
        } else {
            // Squircle-inspired
            gd.setCornerRadius(sizePx * 0.30f);
        }
        return gd;
    }

    private GradientDrawable createFolderShapeDrawable(int fillColor, int sizePx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setStroke(ThemeManager.dpToPx(this, 1), ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 70));
        if ("Circle".equals(settings.folderShape)) {
            gd.setCornerRadius(sizePx / 2f);
        } else if ("Rounded Square".equals(settings.folderShape)) {
            gd.setCornerRadius(sizePx * 0.18f);
        } else {
            gd.setCornerRadius(sizePx * 0.30f);
        }
        return gd;
    }

    private void applyPageIndicator() {
        pageIndicator.setVisibility(settings.homeShowPageIndicator ? View.VISIBLE : View.GONE);
        if (!settings.homeShowPageIndicator) {
            return;
        }
        pageIndicator.setBackground(themeManager.createGlassSurface(
                uiTheme.getSurfaceColor(), 70, 0, ThemeManager.dpToPx(this, 12), 0));
        pageDot1.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getPrimaryColor(), 0, ThemeManager.dpToPx(this, 4), 0));
        pageDot2.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 110), 0, ThemeManager.dpToPx(this, 3), 0));
    }

    private void applyDock() {
        dockContainer.removeAllViews();
        if ("Hidden".equals(settings.dockStyle)) {
            dockContainer.setVisibility(View.GONE);
            return;
        }
        dockContainer.setVisibility(View.VISIBLE);

        int dockBaseColor = uiTheme.getSurfaceColor();
        if ("Primary Tint".equals(settings.dockColorMode)) {
            dockBaseColor = ThemeManager.blendColors(uiTheme.getSurfaceColor(), uiTheme.getPrimaryColor(), 0.28f);
        } else if ("Custom".equals(settings.dockColorMode)) {
            dockBaseColor = settings.dockCustomColor;
        }

        int borderAlpha = settings.dockBlurAppearance ? 85 : 35;
        int borderColor = ThemeManager.withAlpha(Color.WHITE, borderAlpha);
        if (ThemeManager.calculateRelativeLuminance(dockBaseColor) > 0.7 && !settings.dockBlurAppearance) {
            borderColor = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);
        }

        float radiusDp = 26f;
        if ("Full Bar".equals(settings.dockStyle)) {
            radiusDp = 16f;
        } else if ("Minimal Pill".equals(settings.dockStyle)) {
            radiusDp = 32f;
        }

        int padV = ThemeManager.dpToPx(this, "Compact".equals(settings.dockSize) ? 7 : ("Large".equals(settings.dockSize) ? 14 : 10));
        dockContainer.setPadding(ThemeManager.dpToPx(this, 12), padV, ThemeManager.dpToPx(this, 12), padV);

        LinearLayout.LayoutParams dlp = (LinearLayout.LayoutParams) dockContainer.getLayoutParams();
        if ("Anchored Bottom".equals(settings.dockPosition)) {
            dlp.bottomMargin = 0;
        } else {
            dlp.bottomMargin = ThemeManager.dpToPx(this, 6);
        }
        dockContainer.setLayoutParams(dlp);

        dockContainer.setBackground(themeManager.createGlassSurface(
                dockBaseColor,
                settings.dockTransparencyPercent,
                borderColor,
                ThemeManager.dpToPx(this, radiusDp),
                2
        ));

        int dockIconDp = "Compact".equals(settings.dockSize) ? 44 : ("Large".equals(settings.dockSize) ? 56 : 50);
        int dockIconPx = ThemeManager.dpToPx(this, dockIconDp);

        List<HomeShortcutItem> dockItems = new ArrayList<>();
        dockItems.add(new HomeShortcutItem("Customize", R.drawable.ic_customize, false, () -> openCustomization(null)));
        dockItems.add(new HomeShortcutItem("Themes", R.drawable.ic_palette, false, () -> startActivity(new Intent(this, ThemeGalleryActivity.class))));
        dockItems.add(new HomeShortcutItem("Colors", R.drawable.ic_brush, false, () -> startActivity(new Intent(this, CustomThemeActivity.class))));
        dockItems.add(new HomeShortcutItem("Presets", R.drawable.ic_bookmark, false, () -> startActivity(new Intent(this, PresetsActivity.class))));

        for (int i = 0; i < dockItems.size(); i++) {
            HomeShortcutItem item = dockItems.get(i);
            FrameLayout slot = new FrameLayout(this);
            slot.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout btn = new FrameLayout(this);
            btn.setLayoutParams(new FrameLayout.LayoutParams(dockIconPx, dockIconPx, Gravity.CENTER));
            int fill = getTileFillColor(i, false);
            btn.setBackground(createIconShapeDrawable(fill, dockIconPx));

            ImageView iv = new ImageView(this);
            int glyphSz = Math.round(dockIconPx * 0.48f);
            iv.setLayoutParams(new FrameLayout.LayoutParams(glyphSz, glyphSz, Gravity.CENTER));
            iv.setImageResource(item.iconRes);
            iv.setColorFilter(getTileGlyphColor(fill));
            btn.addView(iv);

            slot.addView(btn);
            slot.setOnClickListener(v -> item.action.run());
            dockContainer.addView(slot);
        }
    }

    private void showFolderPreviewDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_folder_preview, null);
        LinearLayout card = view.findViewById(R.id.folder_dialog_card);
        TextView title = view.findViewById(R.id.tv_folder_dialog_title);
        TextView subtitle = view.findViewById(R.id.tv_folder_dialog_subtitle);
        LinearLayout grid = view.findViewById(R.id.folder_dialog_grid);

        int baseColor = uiTheme.getSurfaceColor();
        if ("Primary Tint".equals(settings.folderColorMode)) {
            baseColor = ThemeManager.blendColors(uiTheme.getSurfaceColor(), uiTheme.getPrimaryColor(), 0.22f);
        } else if ("Custom".equals(settings.folderColorMode)) {
            baseColor = settings.folderCustomColor;
        }
        int alpha = "Frosted Glass".equals(settings.folderStyle) ? 88 : 100;
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 55);

        float cornerDp = "Circle".equals(settings.folderShape) ? 32f : ("Rounded Square".equals(settings.folderShape) ? 16f : 26f);
        card.setBackground(themeManager.createGlassSurface(baseColor, alpha, stroke, ThemeManager.dpToPx(this, cornerDp), 2));

        int fg = ThemeManager.getReadableTextColor(baseColor);
        title.setTextColor(fg);
        subtitle.setText(settings.folderStyle + " · " + settings.folderShape + " · " + settings.folderLayout);
        subtitle.setTextColor(ThemeManager.withAlpha(fg, 180));

        int cols = "3x3 Grid".equals(settings.folderLayout) ? 3 : 2;
        List<HomeShortcutItem> folderItems = buildPhase1HomeItems();
        int count = Math.min(cols * cols, folderItems.size());

        int gap = ThemeManager.dpToPx(this, 12);
        int idx = 0;
        for (int r = 0; r < cols; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rlp.bottomMargin = (r == cols - 1) ? 0 : gap;
            row.setLayoutParams(rlp);

            for (int c = 0; c < cols; c++) {
                if (idx < count) {
                    HomeShortcutItem item = folderItems.get(idx);
                    View tile = createAppTileView(item, idx, fg);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    tile.setLayoutParams(lp);
                    row.addView(tile);
                    idx++;
                }
            }
            grid.addView(row);
        }

        new MaterialAlertDialogBuilder(this)
                .setView(view)
                .setPositiveButton("Close", null)
                .show();
    }

    private void showQuickSearchDialog() {
        String[] quickActions = new String[]{
                "Browse 108+ Color Themes",
                "Open Custom HEX & Gradient Creator",
                "Open Advanced Customization Dashboard",
                "Manage Saved UI Presets",
                "Toggle Light / Dark Mode"
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle("Quick Jump")
                .setItems(quickActions, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            startActivity(new Intent(this, ThemeGalleryActivity.class));
                            break;
                        case 1:
                            startActivity(new Intent(this, CustomThemeActivity.class));
                            break;
                        case 2:
                            openCustomization(null);
                            break;
                        case 3:
                            startActivity(new Intent(this, PresetsActivity.class));
                            break;
                        case 4:
                            executeGestureAction("Toggle Dark/Light");
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void runEntranceAnimation() {
        if (settings == null || !settings.smoothTransitions || settings.reduceAnimations) {
            mainColumn.setAlpha(1f);
            mainColumn.setScaleX(1f);
            mainColumn.setScaleY(1f);
            mainColumn.setTranslationY(0f);
            return;
        }
        long duration = settings.getEffectiveAnimationDurationMs();
        if (duration <= 0L) {
            return;
        }
        if ("Crisp Fade".equals(settings.animationStyle)) {
            mainColumn.setAlpha(0.7f);
            mainColumn.animate().alpha(1f).setDuration(duration).start();
        } else if ("Gentle Scale".equals(settings.animationStyle)) {
            mainColumn.setScaleX(0.97f);
            mainColumn.setScaleY(0.97f);
            mainColumn.setAlpha(0.85f);
            mainColumn.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(duration).start();
        } else {
            // iOS Spring-inspired gentle settle
            mainColumn.setTranslationY(ThemeManager.dpToPx(this, 8));
            mainColumn.setAlpha(0.88f);
            mainColumn.animate().translationY(0f).alpha(1f).setDuration(duration).start();
        }
    }
}
