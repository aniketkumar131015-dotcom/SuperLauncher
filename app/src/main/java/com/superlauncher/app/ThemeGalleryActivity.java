package com.superlauncher.app;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interactive gallery displaying 108+ curated preset themes, favorites, and user-created custom themes
 * with category filtering, search, live preview modal, and one-tap apply.
 */
public class ThemeGalleryActivity extends AppCompatActivity implements ThemeAdapter.OnThemeActionListener {

    private ThemeManager themeManager;
    private ThemeModel uiTheme;

    private LinearLayout rootLayout;
    private ImageButton btnBack;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private TextView btnNewCustom;
    private LinearLayout searchContainer;
    private ImageView ivSearch;
    private EditText etSearch;
    private LinearLayout categoryStrip;
    private TextView tvEmpty;
    private RecyclerView rvThemes;

    private ThemeAdapter adapter;
    private String selectedCategory = ThemeRepository.CAT_ALL;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        themeManager = ThemeManager.getInstance(this);
        themeManager.applyNightMode();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme_gallery);

        bindViews();
        setupRecycler();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    private void bindViews() {
        rootLayout = findViewById(R.id.gallery_root);
        btnBack = findViewById(R.id.btn_gallery_back);
        tvTitle = findViewById(R.id.tv_gallery_title);
        tvSubtitle = findViewById(R.id.tv_gallery_subtitle);
        btnNewCustom = findViewById(R.id.btn_gallery_new_custom);
        searchContainer = findViewById(R.id.gallery_search_container);
        ivSearch = findViewById(R.id.iv_gallery_search);
        etSearch = findViewById(R.id.et_gallery_search);
        categoryStrip = findViewById(R.id.gallery_category_strip);
        tvEmpty = findViewById(R.id.tv_gallery_empty);
        rvThemes = findViewById(R.id.rv_themes);
    }

    private void setupRecycler() {
        adapter = new ThemeAdapter(this, this);
        rvThemes.setLayoutManager(new GridLayoutManager(this, 2));
        rvThemes.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnNewCustom.setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomThemeActivity.class);
            startActivity(intent);
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s.toString().trim().toLowerCase(Locale.US);
                filterAndBindThemes();
            }
        });
    }

    private void refreshUi() {
        uiTheme = themeManager.getDisplayTheme(this);
        ThemeManager.applyStatusBarStyling(this, uiTheme);

        rootLayout.setBackground(themeManager.createThemeBackgroundDrawable(uiTheme));
        btnBack.setColorFilter(uiTheme.getTextPrimaryColor());
        tvTitle.setTextColor(uiTheme.getTextPrimaryColor());
        tvSubtitle.setTextColor(uiTheme.getTextSecondaryColor());

        int totalCount = themeManager.getAllThemes().size();
        tvSubtitle.setText(totalCount + " themes · " + themeManager.getFavoriteIds().size() + " favorites");

        btnNewCustom.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getPrimaryColor(),
                0,
                ThemeManager.dpToPx(this, 14),
                0
        ));
        btnNewCustom.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));

        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);
        searchContainer.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getSurfaceColor(),
                stroke,
                ThemeManager.dpToPx(this, 14),
                2
        ));
        ivSearch.setColorFilter(uiTheme.getTextSecondaryColor());
        etSearch.setTextColor(uiTheme.getTextPrimaryColor());
        etSearch.setHintTextColor(uiTheme.getTextSecondaryColor());
        tvEmpty.setTextColor(uiTheme.getTextSecondaryColor());

        buildCategoryChips();
        filterAndBindThemes();
    }

    private void buildCategoryChips() {
        categoryStrip.removeAllViews();
        List<String> categories = ThemeRepository.getFilterCategories();
        int padH = ThemeManager.dpToPx(this, 14);
        int padV = ThemeManager.dpToPx(this, 8);
        int marginEnd = ThemeManager.dpToPx(this, 8);
        int radius = ThemeManager.dpToPx(this, 16);
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);

        for (String cat : categories) {
            TextView chip = new TextView(this);
            chip.setText(cat);
            chip.setTextSize(12f);
            chip.setPadding(padH, padV, padH, padV);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMarginEnd(marginEnd);
            chip.setLayoutParams(lp);

            boolean selected = cat.equals(selectedCategory);
            if (selected) {
                chip.setBackground(themeManager.createRoundedDrawable(uiTheme.getPrimaryColor(), 0, radius, 0));
                chip.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));
                chip.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                chip.setBackground(themeManager.createRoundedDrawable(uiTheme.getSurfaceColor(), stroke, radius, 2));
                chip.setTextColor(uiTheme.getTextPrimaryColor());
            }

            chip.setOnClickListener(v -> {
                selectedCategory = cat;
                buildCategoryChips();
                filterAndBindThemes();
            });
            categoryStrip.addView(chip);
        }
    }

    private void filterAndBindThemes() {
        List<ThemeModel> source;
        if (ThemeRepository.CAT_FAVORITES.equals(selectedCategory)) {
            source = themeManager.getFavoriteThemes();
        } else if (ThemeRepository.CAT_CUSTOM.equals(selectedCategory)) {
            source = themeManager.getCustomThemes();
        } else if (ThemeRepository.CAT_ALL.equals(selectedCategory)) {
            source = themeManager.getAllThemes();
        } else {
            source = new ArrayList<>();
            for (ThemeModel t : themeManager.getAllThemes()) {
                if (selectedCategory.equals(t.getCategory())) {
                    source.add(t);
                }
            }
        }

        List<ThemeModel> filtered = new ArrayList<>();
        for (ThemeModel t : source) {
            if (searchQuery.isEmpty()
                    || t.getName().toLowerCase(Locale.US).contains(searchQuery)
                    || t.getCategory().toLowerCase(Locale.US).contains(searchQuery)) {
                filtered.add(t);
            }
        }

        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.updateData(filtered, uiTheme);
    }

    @Override
    public void onThemePreviewRequested(ThemeModel theme) {
        showThemePreviewDialog(theme);
    }

    @Override
    public void onThemeApplyRequested(ThemeModel theme) {
        themeManager.applyTheme(theme.getId());
        Toast.makeText(this, "Applied \"" + theme.getName() + "\"", Toast.LENGTH_SHORT).show();
        refreshUi();
    }

    @Override
    public void onThemeFavoriteToggled(ThemeModel theme) {
        themeManager.toggleFavorite(theme.getId());
        refreshUi();
    }

    private void showThemePreviewDialog(ThemeModel theme) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_theme_preview, null);

        LinearLayout canvas = view.findViewById(R.id.preview_screen_canvas);
        TextView tvClock = view.findViewById(R.id.tv_dialog_preview_clock);
        LinearLayout widgetBox = view.findViewById(R.id.preview_widget_box);
        TextView tvName = view.findViewById(R.id.tv_dialog_preview_theme_name);
        TextView tvCat = view.findViewById(R.id.tv_dialog_preview_category);
        LinearLayout miniDock = view.findViewById(R.id.preview_mini_dock);
        View dot1 = view.findViewById(R.id.dock_dot_1);
        View dot2 = view.findViewById(R.id.dock_dot_2);
        View dot3 = view.findViewById(R.id.dock_dot_3);
        View dot4 = view.findViewById(R.id.dock_dot_4);
        TextView tvHexSummary = view.findViewById(R.id.tv_dialog_hex_summary);
        TextView btnFav = view.findViewById(R.id.btn_preview_favorite);
        TextView btnEdit = view.findViewById(R.id.btn_preview_edit);
        TextView btnApply = view.findViewById(R.id.btn_preview_apply);

        int canvasRadius = ThemeManager.dpToPx(this, 20);
        if (theme.isGradient()) {
            GradientDrawable gd = new GradientDrawable(
                    themeManager.angleToOrientation(theme.getGradientAngle()),
                    theme.getGradientColors()
            );
            gd.setCornerRadius(canvasRadius);
            canvas.setBackground(gd);
        } else {
            canvas.setBackground(themeManager.createRoundedDrawable(
                    theme.getBackgroundColor(),
                    ThemeManager.withAlpha(theme.getTextSecondaryColor(), 40),
                    canvasRadius,
                    2
            ));
        }

        tvClock.setTextColor(ThemeManager.getReadableTextColor(
                theme.isGradient() ? theme.getGradientColors()[0] : theme.getBackgroundColor()
        ));

        widgetBox.setBackground(themeManager.createRoundedDrawable(
                theme.getSurfaceColor(),
                ThemeManager.withAlpha(theme.getTextSecondaryColor(), 35),
                ThemeManager.dpToPx(this, 16),
                2
        ));
        tvName.setText(theme.getName());
        tvName.setTextColor(theme.getTextPrimaryColor());
        tvCat.setText(theme.getCategory() + (theme.isDark() ? " · Dark" : " · Light")
                + (theme.isGradient() ? " · Gradient" : ""));
        tvCat.setTextColor(theme.getTextSecondaryColor());

        miniDock.setBackground(themeManager.createGlassSurface(
                theme.getSurfaceColor(),
                84,
                ThemeManager.withAlpha(theme.getTextSecondaryColor(), 45),
                ThemeManager.dpToPx(this, 16),
                2
        ));

        int iconRad = ThemeManager.dpToPx(this, 8);
        dot1.setBackground(themeManager.createRoundedDrawable(theme.getPrimaryColor(), 0, iconRad, 0));
        dot2.setBackground(themeManager.createRoundedDrawable(theme.getSecondaryColor(), 0, iconRad, 0));
        dot3.setBackground(themeManager.createRoundedDrawable(theme.getAccentColor(), 0, iconRad, 0));
        dot4.setBackground(themeManager.createRoundedDrawable(theme.getTextPrimaryColor(), 0, iconRad, 0));

        double ratio = ThemeManager.getContrastRatio(theme.getTextPrimaryColor(), theme.getSurfaceColor());
        tvHexSummary.setText(String.format(
                Locale.US,
                "Primary %s · Secondary %s · Accent %s · Contrast %.1f:1",
                ThemeModel.toHex(theme.getPrimaryColor()),
                ThemeModel.toHex(theme.getSecondaryColor()),
                ThemeModel.toHex(theme.getAccentColor()),
                ratio
        ));
        tvHexSummary.setTextColor(uiTheme.getTextSecondaryColor());

        int btnRad = ThemeManager.dpToPx(this, 12);
        Runnable syncFavBtn = () -> {
            boolean fav = themeManager.isFavorite(theme.getId());
            btnFav.setText(fav ? "Favorited" : "Favorite");
            btnFav.setBackground(themeManager.createRoundedDrawable(
                    ThemeManager.withAlpha(theme.getAccentColor(), fav ? 45 : 22),
                    0,
                    btnRad,
                    0
            ));
            btnFav.setTextColor(theme.getAccentColor());
        };
        syncFavBtn.run();

        btnApply.setBackground(themeManager.createRoundedDrawable(theme.getPrimaryColor(), 0, btnRad, 0));
        btnApply.setTextColor(ThemeManager.getReadableTextColor(theme.getPrimaryColor()));

        if (theme.isCustom()) {
            btnEdit.setVisibility(View.VISIBLE);
            btnEdit.setBackground(themeManager.createRoundedDrawable(
                    ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 30),
                    0,
                    btnRad,
                    0
            ));
            btnEdit.setTextColor(uiTheme.getTextPrimaryColor());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(view)
                .create();

        btnFav.setOnClickListener(v -> {
            themeManager.toggleFavorite(theme.getId());
            syncFavBtn.run();
            refreshUi();
        });

        btnEdit.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, CustomThemeActivity.class);
            intent.putExtra(CustomThemeActivity.EXTRA_EDIT_THEME_ID, theme.getId());
            startActivity(intent);
        });

        btnApply.setOnClickListener(v -> {
            dialog.dismiss();
            onThemeApplyRequested(theme);
        });

        dialog.show();
    }
}
