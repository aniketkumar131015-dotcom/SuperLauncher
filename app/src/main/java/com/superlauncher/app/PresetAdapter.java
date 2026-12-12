package com.superlauncher.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for Saved UI Presets with one-tap apply and delete actions.
 */
public class PresetAdapter extends RecyclerView.Adapter<PresetAdapter.PresetViewHolder> {

    public interface OnPresetActionListener {
        void onApplyPreset(UiPresetModel preset);
        void onDeletePreset(UiPresetModel preset);
    }

    private final Context context;
    private final ThemeManager themeManager;
    private final OnPresetActionListener listener;
    private final List<UiPresetModel> presets = new ArrayList<>();
    private ThemeModel uiTheme;

    public PresetAdapter(Context context, OnPresetActionListener listener) {
        this.context = context;
        this.themeManager = ThemeManager.getInstance(context);
        this.listener = listener;
        this.uiTheme = themeManager.getDisplayTheme(context);
    }

    public void updateData(List<UiPresetModel> list, ThemeModel currentUiTheme) {
        this.presets.clear();
        if (list != null) {
            this.presets.addAll(list);
        }
        this.uiTheme = currentUiTheme != null ? currentUiTheme : themeManager.getDisplayTheme(context);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PresetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_preset_card, parent, false);
        return new PresetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PresetViewHolder holder, int position) {
        UiPresetModel preset = presets.get(position);
        ThemeModel snap = preset.getThemeSnapshot();
        if (snap == null) {
            snap = themeManager.findThemeById(preset.getThemeId());
        }
        if (snap == null) {
            snap = uiTheme;
        }

        int radius = ThemeManager.dpToPx(context, 18);
        int stroke = ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);
        holder.cardRoot.setBackground(themeManager.createRoundedDrawable(uiTheme.getSurfaceColor(), stroke, radius, 2));

        int dotRadius = ThemeManager.dpToPx(context, 8);
        holder.dot1.setBackground(themeManager.createRoundedDrawable(snap.getPrimaryColor(), 0, dotRadius, 0));
        holder.dot2.setBackground(themeManager.createRoundedDrawable(snap.getSecondaryColor(), 0, dotRadius, 0));
        holder.dot3.setBackground(themeManager.createRoundedDrawable(snap.getAccentColor(), 0, dotRadius, 0));

        holder.tvName.setText(preset.getName());
        holder.tvName.setTextColor(uiTheme.getTextPrimaryColor());

        LauncherSettingsModel s = preset.getSettings();
        String meta = preset.getThemeName() + " · " + s.homeGridColumns + "x" + s.homeGridRows + " · " + s.dockStyle;
        holder.tvMeta.setText(meta);
        holder.tvMeta.setTextColor(uiTheme.getTextSecondaryColor());

        int btnRadius = ThemeManager.dpToPx(context, 12);
        holder.btnDelete.setBackground(themeManager.createRoundedDrawable(
                ThemeManager.withAlpha(uiTheme.getAccentColor(), 28),
                0,
                btnRadius,
                0
        ));
        holder.btnDelete.setTextColor(uiTheme.getAccentColor());

        holder.btnApply.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getPrimaryColor(),
                0,
                btnRadius,
                0
        ));
        holder.btnApply.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));

        holder.btnApply.setOnClickListener(v -> {
            if (listener != null) {
                listener.onApplyPreset(preset);
            }
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeletePreset(preset);
            }
        });
    }

    @Override
    public int getItemCount() {
        return presets.size();
    }

    static class PresetViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout cardRoot;
        final View dot1;
        final View dot2;
        final View dot3;
        final TextView tvName;
        final TextView tvMeta;
        final TextView btnDelete;
        final TextView btnApply;

        PresetViewHolder(@NonNull View itemView) {
            super(itemView);
            cardRoot = itemView.findViewById(R.id.item_preset_card);
            dot1 = itemView.findViewById(R.id.preset_dot_1);
            dot2 = itemView.findViewById(R.id.preset_dot_2);
            dot3 = itemView.findViewById(R.id.preset_dot_3);
            tvName = itemView.findViewById(R.id.tv_preset_name);
            tvMeta = itemView.findViewById(R.id.tv_preset_meta);
            btnDelete = itemView.findViewById(R.id.btn_preset_delete);
            btnApply = itemView.findViewById(R.id.btn_preset_apply);
        }
    }
}
