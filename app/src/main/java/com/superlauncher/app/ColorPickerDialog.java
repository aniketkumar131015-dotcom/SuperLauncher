package com.superlauncher.app;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Lightweight, dependency-free RGB + HEX color picker dialog with quick swatches
 * compatible with Android API 21+.
 */
public final class ColorPickerDialog {

    public interface OnColorSelectedListener {
        void onColorSelected(int color);
    }

    private static final String[] QUICK_SWATCHES = new String[]{
            "#007AFF", "#5856D6", "#AF52DE", "#FF2D55",
            "#FF3B30", "#FF9500", "#34C759", "#00C7BE",
            "#0F172A", "#FFFFFF"
    };

    private ColorPickerDialog() {
    }

    public static void show(Context context, String title, int initialColor, ThemeModel uiTheme, OnColorSelectedListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_color_picker, null);
        ThemeManager tm = ThemeManager.getInstance(context);

        TextView tvTitle = view.findViewById(R.id.tv_picker_title);
        View preview = view.findViewById(R.id.view_picker_preview);
        EditText etHex = view.findViewById(R.id.et_picker_hex);
        TextView tvR = view.findViewById(R.id.tv_slider_r);
        TextView tvG = view.findViewById(R.id.tv_slider_g);
        TextView tvB = view.findViewById(R.id.tv_slider_b);
        SeekBar sbRed = view.findViewById(R.id.sb_red);
        SeekBar sbGreen = view.findViewById(R.id.sb_green);
        SeekBar sbBlue = view.findViewById(R.id.sb_blue);
        LinearLayout swatchRow = view.findViewById(R.id.picker_quick_swatches);

        tvTitle.setText(title);
        tvTitle.setTextColor(uiTheme.getTextPrimaryColor());
        tvR.setTextColor(uiTheme.getTextSecondaryColor());
        tvG.setTextColor(uiTheme.getTextSecondaryColor());
        tvB.setTextColor(uiTheme.getTextSecondaryColor());

        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 60);
        etHex.setBackground(tm.createRoundedDrawable(uiTheme.getBackgroundColor(), stroke, ThemeManager.dpToPx(context, 12), 2));
        etHex.setTextColor(uiTheme.getTextPrimaryColor());

        final int[] currentColor = {initialColor};
        final boolean[] updatingFromCode = {false};

        Runnable syncViews = () -> {
            int c = currentColor[0];
            int r = Color.red(c);
            int g = Color.green(c);
            int b = Color.blue(c);

            updatingFromCode[0] = true;
            preview.setBackground(tm.createRoundedDrawable(c, stroke, ThemeManager.dpToPx(context, 14), 2));
            sbRed.setProgress(r);
            sbGreen.setProgress(g);
            sbBlue.setProgress(b);
            tvR.setText("Red: " + r);
            tvG.setText("Green: " + g);
            tvB.setText("Blue: " + b);
            String hex = ThemeModel.toHex(c);
            if (!hex.equalsIgnoreCase(etHex.getText().toString().trim())) {
                etHex.setText(hex);
                etHex.setSelection(hex.length());
            }
            updatingFromCode[0] = false;
        };

        SeekBar.OnSeekBarChangeListener sliderListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && !updatingFromCode[0]) {
                    currentColor[0] = Color.rgb(sbRed.getProgress(), sbGreen.getProgress(), sbBlue.getProgress());
                    syncViews.run();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };

        sbRed.setOnSeekBarChangeListener(sliderListener);
        sbGreen.setOnSeekBarChangeListener(sliderListener);
        sbBlue.setOnSeekBarChangeListener(sliderListener);

        etHex.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (updatingFromCode[0]) {
                    return;
                }
                String raw = s.toString().trim();
                if (!raw.startsWith("#")) {
                    raw = "#" + raw;
                }
                if (raw.length() == 7) {
                    try {
                        currentColor[0] = Color.parseColor(raw);
                        syncViews.run();
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        });

        int swatchSize = ThemeManager.dpToPx(context, 24);
        int swatchMargin = ThemeManager.dpToPx(context, 6);
        for (String hex : QUICK_SWATCHES) {
            int swatchColor = Color.parseColor(hex);
            View dot = new View(context);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(swatchSize, swatchSize);
            lp.setMarginEnd(swatchMargin);
            dot.setLayoutParams(lp);
            dot.setBackground(tm.createRoundedDrawable(swatchColor, stroke, swatchSize / 2f, 2));
            dot.setOnClickListener(v -> {
                currentColor[0] = swatchColor;
                syncViews.run();
            });
            swatchRow.addView(dot);
        }

        syncViews.run();

        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Select", (d, which) -> {
                    if (listener != null) {
                        listener.onColorSelected(currentColor[0]);
                    }
                })
                .create();

        dialog.show();
    }
}
