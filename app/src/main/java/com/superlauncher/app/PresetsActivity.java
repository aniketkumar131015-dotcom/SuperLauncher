package com.superlauncher.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * Saved UI Presets manager allowing users to snapshot their complete launcher
 * appearance under a custom name, apply saved setups in one tap, or delete them.
 */
public class PresetsActivity extends AppCompatActivity implements PresetAdapter.OnPresetActionListener {

    private ThemeManager themeManager;
    private SettingsManager settingsManager;
    private ThemeModel uiTheme;

    private LinearLayout rootLayout;
    private ImageButton btnBack;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private LinearLayout cardSaveCurrent;
    private TextView tvCurrentTitle;
    private TextView tvCurrentSummary;
    private TextView btnSaveCurrent;
    private TextView tvEmpty;
    private RecyclerView rvPresets;

    private PresetAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        themeManager = ThemeManager.getInstance(this);
        settingsManager = SettingsManager.getInstance(this);
        themeManager.applyNightMode();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presets);

        bindViews();
        adapter = new PresetAdapter(this, this);
        rvPresets.setLayoutManager(new LinearLayoutManager(this));
        rvPresets.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnSaveCurrent.setOnClickListener(v -> showSavePresetDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    private void bindViews() {
        rootLayout = findViewById(R.id.presets_root);
        btnBack = findViewById(R.id.btn_presets_back);
        tvTitle = findViewById(R.id.tv_presets_title);
        tvSubtitle = findViewById(R.id.tv_presets_subtitle);
        cardSaveCurrent = findViewById(R.id.card_save_current_preset);
        tvCurrentTitle = findViewById(R.id.tv_current_setup_title);
        tvCurrentSummary = findViewById(R.id.tv_current_setup_summary);
        btnSaveCurrent = findViewById(R.id.btn_save_current_preset);
        tvEmpty = findViewById(R.id.tv_presets_empty);
        rvPresets = findViewById(R.id.rv_presets);
    }

    private void refreshUi() {
        uiTheme = themeManager.getDisplayTheme(this);
        ThemeManager.applyStatusBarStyling(this, uiTheme);

        rootLayout.setBackground(themeManager.createThemeBackgroundDrawable(uiTheme));
        btnBack.setColorFilter(uiTheme.getTextPrimaryColor());
        tvTitle.setTextColor(uiTheme.getTextPrimaryColor());
        tvSubtitle.setTextColor(uiTheme.getTextSecondaryColor());

        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);
        cardSaveCurrent.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getSurfaceColor(),
                stroke,
                ThemeManager.dpToPx(this, 18),
                2
        ));
        tvCurrentTitle.setTextColor(uiTheme.getTextPrimaryColor());

        ThemeModel rawActive = themeManager.getActiveTheme();
        LauncherSettingsModel s = settingsManager.getSettings();
        tvCurrentSummary.setText(rawActive.getName()
                + " · " + themeManager.getNightModeLabel()
                + " · " + s.homeGridColumns + "x" + s.homeGridRows
                + " · " + s.dockStyle);
        tvCurrentSummary.setTextColor(uiTheme.getTextSecondaryColor());

        btnSaveCurrent.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getPrimaryColor(),
                0,
                ThemeManager.dpToPx(this, 13),
                0
        ));
        btnSaveCurrent.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));
        tvEmpty.setTextColor(uiTheme.getTextSecondaryColor());

        List<UiPresetModel> list = settingsManager.getSavedPresets();
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.updateData(list, uiTheme);
    }

    private void showSavePresetDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_save_preset, null);
        TextView title = view.findViewById(R.id.tv_save_preset_title);
        TextView hint = view.findViewById(R.id.tv_save_preset_hint);
        EditText etName = view.findViewById(R.id.et_preset_name);

        title.setTextColor(uiTheme.getTextPrimaryColor());
        hint.setTextColor(uiTheme.getTextSecondaryColor());
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 55);
        etName.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getBackgroundColor(),
                stroke,
                ThemeManager.dpToPx(this, 12),
                2
        ));
        etName.setTextColor(uiTheme.getTextPrimaryColor());
        etName.setHintTextColor(uiTheme.getTextSecondaryColor());

        new MaterialAlertDialogBuilder(this)
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    UiPresetModel saved = settingsManager.saveCurrentAsPreset(name);
                    Toast.makeText(this, "Saved setup \"" + saved.getName() + "\"", Toast.LENGTH_SHORT).show();
                    refreshUi();
                })
                .show();
    }

    @Override
    public void onApplyPreset(UiPresetModel preset) {
        settingsManager.applyPreset(preset);
        Toast.makeText(this, "Applied setup \"" + preset.getName() + "\"", Toast.LENGTH_SHORT).show();
        refreshUi();
    }

    @Override
    public void onDeletePreset(UiPresetModel preset) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Saved Preset")
                .setMessage("Delete \"" + preset.getName() + "\"?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> {
                    settingsManager.deletePreset(preset.getId());
                    Toast.makeText(this, "Deleted preset", Toast.LENGTH_SHORT).show();
                    refreshUi();
                })
                .show();
    }
}
