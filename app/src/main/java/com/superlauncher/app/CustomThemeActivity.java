package com.superlauncher.app;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Locale;

/**
 * Custom Color & Gradient Theme Creator allowing users to choose or enter HEX values
 * for every palette color, configure multi-stop gradients, preview contrast live,
 * and save, edit, delete, or apply custom themes locally.
 */
public class CustomThemeActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT_THEME_ID = "edit_theme_id";

    private ThemeManager themeManager;
    private ThemeModel uiTheme;
    private ThemeModel draftTheme;
    private boolean isEditingExisting = false;

    private LinearLayout rootLayout;
    private ImageButton btnBack;
    private ImageButton btnDelete;
    private TextView tvTitle;
    private TextView tvSubtitle;

    private LinearLayout previewBg;
    private LinearLayout previewSurface;
    private TextView tvPreviewClock;
    private TextView tvPreviewCardTitle;
    private TextView tvPreviewCardSub;
    private TextView btnPreviewPill;

    private LinearLayout cardIdentity;
    private TextView tvLabelName;
    private EditText etThemeName;
    private TextView tvLabelDark;
    private SwitchMaterial switchDark;
    private TextView tvLabelGradient;
    private SwitchMaterial switchGradient;

    private LinearLayout cardGradient;
    private TextView tvGradientTitle;
    private LinearLayout gradientSlotsContainer;
    private TextView tvGradientAngle;
    private TextView btnRotateGradient;

    private LinearLayout cardColors;
    private TextView tvPaletteTitle;
    private LinearLayout colorSlotsContainer;
    private TextView btnAutoContrast;

    private LinearLayout bottomBar;
    private TextView btnSaveOnly;
    private TextView btnSaveAndApply;

    private int gradColor1;
    private int gradColor2;
    private int gradColor3;
    private boolean useThirdStop = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        themeManager = ThemeManager.getInstance(this);
        themeManager.applyNightMode();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_theme);

        uiTheme = themeManager.getDisplayTheme(this);
        initDraftTheme();
        bindViews();
        setupListeners();
        renderAll();
    }

    private void initDraftTheme() {
        String editId = getIntent().getStringExtra(EXTRA_EDIT_THEME_ID);
        if (editId != null) {
            ThemeModel existing = themeManager.findThemeById(editId);
            if (existing != null && existing.isCustom()) {
                draftTheme = existing.copy();
                isEditingExisting = true;
            }
        }
        if (draftTheme == null) {
            draftTheme = themeManager.getActiveTheme().copy();
            draftTheme.setId("custom_" + System.currentTimeMillis());
            draftTheme.setName("My Custom Theme");
            draftTheme.setCategory(ThemeRepository.CAT_CUSTOM);
            draftTheme.setCustom(true);
        }

        int[] grads = draftTheme.getGradientColors();
        gradColor1 = grads.length > 0 ? grads[0] : draftTheme.getBackgroundColor();
        gradColor2 = grads.length > 1 ? grads[1] : draftTheme.getPrimaryColor();
        if (grads.length >= 3) {
            gradColor3 = grads[2];
            useThirdStop = true;
        } else {
            gradColor3 = draftTheme.getSecondaryColor();
            useThirdStop = false;
        }
    }

    private void bindViews() {
        rootLayout = findViewById(R.id.custom_theme_root);
        btnBack = findViewById(R.id.btn_creator_back);
        btnDelete = findViewById(R.id.btn_creator_delete);
        tvTitle = findViewById(R.id.tv_creator_title);
        tvSubtitle = findViewById(R.id.tv_creator_subtitle);

        previewBg = findViewById(R.id.creator_live_preview_bg);
        previewSurface = findViewById(R.id.creator_live_preview_surface);
        tvPreviewClock = findViewById(R.id.tv_preview_clock_sample);
        tvPreviewCardTitle = findViewById(R.id.tv_preview_card_title);
        tvPreviewCardSub = findViewById(R.id.tv_preview_card_sub);
        btnPreviewPill = findViewById(R.id.btn_preview_pill_sample);

        cardIdentity = findViewById(R.id.card_creator_identity);
        tvLabelName = findViewById(R.id.tv_label_theme_name);
        etThemeName = findViewById(R.id.et_custom_theme_name);
        tvLabelDark = findViewById(R.id.tv_label_dark_base);
        switchDark = findViewById(R.id.switch_custom_dark);
        tvLabelGradient = findViewById(R.id.tv_label_gradient_bg);
        switchGradient = findViewById(R.id.switch_custom_gradient);

        cardGradient = findViewById(R.id.card_creator_gradient);
        tvGradientTitle = findViewById(R.id.tv_gradient_section_title);
        gradientSlotsContainer = findViewById(R.id.gradient_slots_container);
        tvGradientAngle = findViewById(R.id.tv_gradient_angle_label);
        btnRotateGradient = findViewById(R.id.btn_rotate_gradient);

        cardColors = findViewById(R.id.card_creator_colors);
        tvPaletteTitle = findViewById(R.id.tv_palette_section_title);
        colorSlotsContainer = findViewById(R.id.color_slots_container);
        btnAutoContrast = findViewById(R.id.btn_auto_fix_contrast);

        bottomBar = findViewById(R.id.creator_bottom_bar);
        btnSaveOnly = findViewById(R.id.btn_save_only);
        btnSaveAndApply = findViewById(R.id.btn_save_and_apply);

        etThemeName.setText(draftTheme.getName());
        switchDark.setChecked(draftTheme.isDark());
        switchGradient.setChecked(draftTheme.isGradient());
        btnDelete.setVisibility(isEditingExisting ? View.VISIBLE : View.GONE);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnDelete.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Custom Theme")
                .setMessage("Remove \"" + draftTheme.getName() + "\" from your saved themes?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> {
                    themeManager.deleteCustomTheme(draftTheme.getId());
                    Toast.makeText(this, "Custom theme deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show());

        switchDark.setOnCheckedChangeListener((buttonView, isChecked) -> {
            draftTheme.setDark(isChecked);
            renderPreviewOnly();
        });

        switchGradient.setOnCheckedChangeListener((buttonView, isChecked) -> {
            draftTheme.setGradient(isChecked);
            syncGradientColorsToDraft();
            renderAll();
        });

        btnRotateGradient.setOnClickListener(v -> {
            draftTheme.setGradientAngle((draftTheme.getGradientAngle() + 45) % 360);
            renderAll();
        });

        btnAutoContrast.setOnClickListener(v -> {
            int bgLumColor = draftTheme.getSurfaceColor();
            boolean lightSurface = ThemeManager.calculateRelativeLuminance(bgLumColor) > 0.42;
            if (lightSurface) {
                draftTheme.setTextPrimaryColor(Color.parseColor("#111827"));
                draftTheme.setTextSecondaryColor(Color.parseColor("#6B7280"));
            } else {
                draftTheme.setTextPrimaryColor(Color.parseColor("#F8FAFC"));
                draftTheme.setTextSecondaryColor(Color.parseColor("#94A3B8"));
            }
            renderAll();
            Toast.makeText(this, "Text contrast optimized", Toast.LENGTH_SHORT).show();
        });

        btnSaveOnly.setOnClickListener(v -> saveDraft(false));
        btnSaveAndApply.setOnClickListener(v -> saveDraft(true));
    }

    private void syncGradientColorsToDraft() {
        if (useThirdStop) {
            draftTheme.setGradientColors(new int[]{gradColor1, gradColor2, gradColor3});
        } else {
            draftTheme.setGradientColors(new int[]{gradColor1, gradColor2});
        }
    }

    private void saveDraft(boolean applyNow) {
        String name = etThemeName.getText().toString().trim();
        if (name.isEmpty()) {
            name = "Custom Theme";
        }
        draftTheme.setName(name);
        draftTheme.setCategory(ThemeRepository.CAT_CUSTOM);
        draftTheme.setCustom(true);
        syncGradientColorsToDraft();

        themeManager.saveCustomTheme(draftTheme);
        if (applyNow) {
            themeManager.applyTheme(draftTheme.getId());
            Toast.makeText(this, "Saved & applied \"" + name + "\"", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Saved \"" + name + "\"", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void renderAll() {
        ThemeManager.applyStatusBarStyling(this, uiTheme);
        rootLayout.setBackground(themeManager.createThemeBackgroundDrawable(uiTheme));
        btnBack.setColorFilter(uiTheme.getTextPrimaryColor());
        btnDelete.setColorFilter(uiTheme.getAccentColor());
        tvTitle.setText(isEditingExisting ? "Edit Custom Theme" : getString(R.string.title_custom_theme));
        tvTitle.setTextColor(uiTheme.getTextPrimaryColor());
        tvSubtitle.setTextColor(uiTheme.getTextSecondaryColor());

        int cardRadius = ThemeManager.dpToPx(this, 18);
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);

        cardIdentity.setBackground(themeManager.createRoundedDrawable(uiTheme.getSurfaceColor(), stroke, cardRadius, 2));
        cardGradient.setBackground(themeManager.createRoundedDrawable(uiTheme.getSurfaceColor(), stroke, cardRadius, 2));
        cardColors.setBackground(themeManager.createRoundedDrawable(uiTheme.getSurfaceColor(), stroke, cardRadius, 2));

        tvLabelName.setTextColor(uiTheme.getTextSecondaryColor());
        etThemeName.setBackground(themeManager.createRoundedDrawable(uiTheme.getBackgroundColor(), stroke, ThemeManager.dpToPx(this, 12), 2));
        etThemeName.setTextColor(uiTheme.getTextPrimaryColor());
        etThemeName.setHintTextColor(uiTheme.getTextSecondaryColor());
        tvLabelDark.setTextColor(uiTheme.getTextPrimaryColor());
        tvLabelGradient.setTextColor(uiTheme.getTextPrimaryColor());

        cardGradient.setVisibility(draftTheme.isGradient() ? View.VISIBLE : View.GONE);
        tvGradientTitle.setTextColor(uiTheme.getTextPrimaryColor());
        tvGradientAngle.setText("Direction Angle: " + draftTheme.getGradientAngle() + "°");
        tvGradientAngle.setTextColor(uiTheme.getTextSecondaryColor());
        btnRotateGradient.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getPrimaryColor(), 30), 0, ThemeManager.dpToPx(this, 10), 0));
        btnRotateGradient.setTextColor(uiTheme.getPrimaryColor());

        tvPaletteTitle.setTextColor(uiTheme.getTextPrimaryColor());
        btnAutoContrast.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getPrimaryColor(), 28), 0, ThemeManager.dpToPx(this, 10), 0));
        btnAutoContrast.setTextColor(uiTheme.getPrimaryColor());

        bottomBar.setBackgroundColor(uiTheme.getSurfaceColor());
        int btnRadius = ThemeManager.dpToPx(this, 14);
        btnSaveOnly.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 28), 0, btnRadius, 0));
        btnSaveOnly.setTextColor(uiTheme.getTextPrimaryColor());

        btnSaveAndApply.setBackground(themeManager.createRoundedDrawable(uiTheme.getPrimaryColor(), 0, btnRadius, 0));
        btnSaveAndApply.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));

        buildGradientRows();
        buildColorSlotRows();
        renderPreviewOnly();
    }

    private void renderPreviewOnly() {
        syncGradientColorsToDraft();
        int radius = ThemeManager.dpToPx(this, 20);
        if (draftTheme.isGradient()) {
            GradientDrawable gd = new GradientDrawable(
                    themeManager.angleToOrientation(draftTheme.getGradientAngle()),
                    draftTheme.getGradientColors()
            );
            gd.setCornerRadius(radius);
            previewBg.setBackground(gd);
            tvPreviewClock.setTextColor(ThemeManager.getReadableTextColor(gradColor1));
        } else {
            previewBg.setBackground(themeManager.createRoundedDrawable(
                    draftTheme.getBackgroundColor(),
                    ThemeManager.withAlpha(draftTheme.getTextSecondaryColor(), 45),
                    radius,
                    2
            ));
            tvPreviewClock.setTextColor(ThemeManager.getReadableTextColor(draftTheme.getBackgroundColor()));
        }

        previewSurface.setBackground(themeManager.createRoundedDrawable(
                draftTheme.getSurfaceColor(),
                ThemeManager.withAlpha(draftTheme.getTextSecondaryColor(), 35),
                ThemeManager.dpToPx(this, 14),
                2
        ));
        tvPreviewCardTitle.setTextColor(draftTheme.getTextPrimaryColor());
        double ratio = ThemeManager.getContrastRatio(draftTheme.getTextPrimaryColor(), draftTheme.getSurfaceColor());
        String grade = ratio >= 7.0 ? "Excellent" : (ratio >= 4.5 ? "Good" : "Low Contrast");
        tvPreviewCardSub.setText(String.format(Locale.US, "Contrast %.1f:1 (%s)", ratio, grade));
        tvPreviewCardSub.setTextColor(draftTheme.getTextSecondaryColor());

        btnPreviewPill.setBackground(themeManager.createRoundedDrawable(
                draftTheme.getAccentColor(), 0, ThemeManager.dpToPx(this, 10), 0));
        btnPreviewPill.setTextColor(ThemeManager.getReadableTextColor(draftTheme.getAccentColor()));
    }

    private void buildGradientRows() {
        gradientSlotsContainer.removeAllViews();
        if (!draftTheme.isGradient()) {
            return;
        }
        addColorRow(gradientSlotsContainer, "Gradient Start", gradColor1, c -> {
            gradColor1 = c;
            renderAll();
        });
        addColorRow(gradientSlotsContainer, "Gradient End", gradColor2, c -> {
            gradColor2 = c;
            renderAll();
        });

        TextView toggleStop3 = new TextView(this);
        toggleStop3.setText(useThirdStop ? "Remove 3rd Gradient Color" : "+ Add 3rd Gradient Color");
        toggleStop3.setTextSize(12f);
        toggleStop3.setTypeface(null, android.graphics.Typeface.BOLD);
        toggleStop3.setTextColor(uiTheme.getPrimaryColor());
        toggleStop3.setPadding(0, ThemeManager.dpToPx(this, 6), 0, ThemeManager.dpToPx(this, 6));
        toggleStop3.setOnClickListener(v -> {
            useThirdStop = !useThirdStop;
            renderAll();
        });

        if (useThirdStop) {
            addColorRow(gradientSlotsContainer, "Gradient Mid / 3rd", gradColor3, c -> {
                gradColor3 = c;
                renderAll();
            });
        }
        gradientSlotsContainer.addView(toggleStop3);
    }

    private void buildColorSlotRows() {
        colorSlotsContainer.removeAllViews();
        addColorRow(colorSlotsContainer, "Primary Color", draftTheme.getPrimaryColor(), c -> {
            draftTheme.setPrimaryColor(c);
            renderAll();
        });
        addColorRow(colorSlotsContainer, "Secondary Color", draftTheme.getSecondaryColor(), c -> {
            draftTheme.setSecondaryColor(c);
            renderAll();
        });
        addColorRow(colorSlotsContainer, "Background Color", draftTheme.getBackgroundColor(), c -> {
            draftTheme.setBackgroundColor(c);
            renderAll();
        });
        addColorRow(colorSlotsContainer, "Surface / Card Color", draftTheme.getSurfaceColor(), c -> {
            draftTheme.setSurfaceColor(c);
            renderAll();
        });
        addColorRow(colorSlotsContainer, "Accent Color", draftTheme.getAccentColor(), c -> {
            draftTheme.setAccentColor(c);
            renderAll();
        });
        addColorRow(colorSlotsContainer, "Primary Text Color", draftTheme.getTextPrimaryColor(), c -> {
            draftTheme.setTextPrimaryColor(c);
            renderAll();
        });
        addColorRow(colorSlotsContainer, "Secondary Text Color", draftTheme.getTextSecondaryColor(), c -> {
            draftTheme.setTextSecondaryColor(c);
            renderAll();
        });
    }

    private void addColorRow(LinearLayout container, String label, int color, ColorPickerDialog.OnColorSelectedListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        int padV = ThemeManager.dpToPx(this, 9);
        int padH = ThemeManager.dpToPx(this, 10);
        row.setPadding(padH, padV, padH, padV);

        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowLp.bottomMargin = ThemeManager.dpToPx(this, 8);
        row.setLayoutParams(rowLp);

        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 35);
        row.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getBackgroundColor(),
                stroke,
                ThemeManager.dpToPx(this, 12),
                1
        ));

        View swatch = new View(this);
        int sz = ThemeManager.dpToPx(this, 28);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(sz, sz);
        swLp.marginEnd = ThemeManager.dpToPx(this, 12);
        swatch.setLayoutParams(swLp);
        swatch.setBackground(themeManager.createRoundedDrawable(color, stroke, sz / 2f, 2));

        TextView tvLabel = new TextView(this);
        tvLabel.setText(label);
        tvLabel.setTextSize(13f);
        tvLabel.setTextColor(uiTheme.getTextPrimaryColor());
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvLabel.setLayoutParams(lblLp);

        TextView tvHex = new TextView(this);
        tvHex.setText(ThemeModel.toHex(color));
        tvHex.setTextSize(12f);
        tvHex.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
        tvHex.setTextColor(uiTheme.getTextSecondaryColor());

        row.addView(swatch);
        row.addView(tvLabel);
        row.addView(tvHex);

        row.setOnClickListener(v -> ColorPickerDialog.show(this, label, color, uiTheme, listener));
        container.addView(row);
    }
}
