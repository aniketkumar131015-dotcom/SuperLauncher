package com.superlauncher.app;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Lightweight RecyclerView adapter rendering theme cards with swatch previews,
 * favorite toggle, active state indicator, and one-tap apply.
 */
public class ThemeAdapter extends RecyclerView.Adapter<ThemeAdapter.ThemeViewHolder> {

    public interface OnThemeActionListener {
        void onThemePreviewRequested(ThemeModel theme);
        void onThemeApplyRequested(ThemeModel theme);
        void onThemeFavoriteToggled(ThemeModel theme);
    }

    private final Context context;
    private final ThemeManager themeManager;
    private final OnThemeActionListener listener;
    private final List<ThemeModel> themes = new ArrayList<>();
    private ThemeModel uiTheme;
    private String activeThemeId;
    private Set<String> favoriteIds;

    public ThemeAdapter(Context context, OnThemeActionListener listener) {
        this.context = context;
        this.themeManager = ThemeManager.getInstance(context);
        this.listener = listener;
        this.uiTheme = themeManager.getDisplayTheme(context);
        this.activeThemeId = themeManager.getActiveThemeId();
        this.favoriteIds = themeManager.getFavoriteIds();
    }

    public void updateData(List<ThemeModel> newThemes, ThemeModel currentUiTheme) {
        this.themes.clear();
        if (newThemes != null) {
            this.themes.addAll(newThemes);
        }
        this.uiTheme = currentUiTheme != null ? currentUiTheme : themeManager.getDisplayTheme(context);
        this.activeThemeId = themeManager.getActiveThemeId();
        this.favoriteIds = themeManager.getFavoriteIds();
        notifyDataSetChanged();
    }

    public void refreshState(ThemeModel currentUiTheme) {
        this.uiTheme = currentUiTheme != null ? currentUiTheme : themeManager.getDisplayTheme(context);
        this.activeThemeId = themeManager.getActiveThemeId();
        this.favoriteIds = themeManager.getFavoriteIds();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ThemeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_theme_card, parent, false);
        return new ThemeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ThemeViewHolder holder, int position) {
        ThemeModel item = themes.get(position);
        boolean isActive = item.getId().equals(activeThemeId);
        boolean isFav = favoriteIds.contains(item.getId());

        int cardRadius = ThemeManager.dpToPx(context, 18);
        int innerRadius = ThemeManager.dpToPx(context, 13);
        int strokeColor = isActive
                ? uiTheme.getPrimaryColor()
                : ThemeManager.withAlpha(uiTheme.getTextSecondaryColor(), 45);

        holder.cardRoot.setBackground(themeManager.createRoundedDrawable(
                uiTheme.getSurfaceColor(),
                strokeColor,
                cardRadius,
                isActive ? ThemeManager.dpToPx(context, 2) : 2
        ));

        // Preview Banner Background (solid or gradient)
        Drawable bannerBg;
        if (item.isGradient()) {
            GradientDrawable gd = new GradientDrawable(
                    themeManager.angleToOrientation(item.getGradientAngle()),
                    item.getGradientColors()
            );
            gd.setCornerRadius(innerRadius);
            bannerBg = gd;
        } else {
            bannerBg = themeManager.createRoundedDrawable(
                    item.getBackgroundColor(),
                    ThemeManager.withAlpha(item.getTextSecondaryColor(), 40),
                    innerRadius,
                    1
            );
        }
        holder.previewBanner.setBackground(bannerBg);

        // Mini Surface inside Banner
        holder.miniSurface.setBackground(themeManager.createRoundedDrawable(
                item.getSurfaceColor(),
                ThemeManager.withAlpha(item.getTextSecondaryColor(), 30),
                ThemeManager.dpToPx(context, 10),
                1
        ));

        int dotRadius = ThemeManager.dpToPx(context, 8);
        holder.swatchPrimary.setBackground(themeManager.createRoundedDrawable(item.getPrimaryColor(), 0, dotRadius, 0));
        holder.swatchSecondary.setBackground(themeManager.createRoundedDrawable(item.getSecondaryColor(), 0, dotRadius, 0));
        holder.swatchAccent.setBackground(themeManager.createRoundedDrawable(item.getAccentColor(), 0, dotRadius, 0));
        holder.tvMiniSample.setTextColor(item.getTextPrimaryColor());

        // Active Check Badge
        holder.ivActive.setVisibility(isActive ? View.VISIBLE : View.GONE);
        if (isActive) {
            holder.ivActive.setBackground(themeManager.createRoundedDrawable(
                    item.getPrimaryColor(),
                    0,
                    ThemeManager.dpToPx(context, 11),
                    0
            ));
            holder.ivActive.setColorFilter(ThemeManager.getReadableTextColor(item.getPrimaryColor()));
        }

        // Favorite Heart
        holder.btnFavorite.setImageResource(isFav ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        int heartColor = isFav ? item.getAccentColor() : ThemeManager.getReadableTextColor(item.getBackgroundColor());
        holder.btnFavorite.setColorFilter(heartColor);

        // Labels & Apply Pill
        holder.tvName.setText(item.getName());
        holder.tvName.setTextColor(uiTheme.getTextPrimaryColor());

        String meta = item.getCategory() + (item.isGradient() ? " · Grad" : "");
        holder.tvCategory.setText(meta);
        holder.tvCategory.setTextColor(uiTheme.getTextSecondaryColor());

        if (isActive) {
            holder.btnQuickApply.setText("Active");
            holder.btnQuickApply.setBackground(themeManager.createRoundedDrawable(
                    ThemeManager.withAlpha(uiTheme.getPrimaryColor(), 36),
                    0,
                    ThemeManager.dpToPx(context, 10),
                    0
            ));
            holder.btnQuickApply.setTextColor(uiTheme.getPrimaryColor());
        } else {
            holder.btnQuickApply.setText("Apply");
            holder.btnQuickApply.setBackground(themeManager.createRoundedDrawable(
                    uiTheme.getPrimaryColor(),
                    0,
                    ThemeManager.dpToPx(context, 10),
                    0
            ));
            holder.btnQuickApply.setTextColor(ThemeManager.getReadableTextColor(uiTheme.getPrimaryColor()));
        }

        holder.cardRoot.setOnClickListener(v -> {
            if (listener != null) {
                listener.onThemePreviewRequested(item);
            }
        });
        holder.btnQuickApply.setOnClickListener(v -> {
            if (listener != null) {
                listener.onThemeApplyRequested(item);
            }
        });
        holder.btnFavorite.setOnClickListener(v -> {
            if (listener != null) {
                listener.onThemeFavoriteToggled(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return themes.size();
    }

    static class ThemeViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout cardRoot;
        final View previewBanner;
        final LinearLayout miniSurface;
        final View swatchPrimary;
        final View swatchSecondary;
        final View swatchAccent;
        final TextView tvMiniSample;
        final ImageView ivActive;
        final ImageButton btnFavorite;
        final TextView tvName;
        final TextView tvCategory;
        final TextView btnQuickApply;

        ThemeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardRoot = itemView.findViewById(R.id.item_theme_card);
            previewBanner = itemView.findViewById(R.id.theme_preview_banner);
            miniSurface = itemView.findViewById(R.id.theme_mini_surface);
            swatchPrimary = itemView.findViewById(R.id.swatch_primary);
            swatchSecondary = itemView.findViewById(R.id.swatch_secondary);
            swatchAccent = itemView.findViewById(R.id.swatch_accent);
            tvMiniSample = itemView.findViewById(R.id.tv_mini_sample);
            ivActive = itemView.findViewById(R.id.iv_theme_active);
            btnFavorite = itemView.findViewById(R.id.btn_theme_favorite);
            tvName = itemView.findViewById(R.id.tv_theme_name);
            tvCategory = itemView.findViewById(R.id.tv_theme_category);
            btnQuickApply = itemView.findViewById(R.id.btn_theme_quick_apply);
        }
    }
}
