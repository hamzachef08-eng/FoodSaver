package com.foodsaver.ui.components;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodsaver.R;
import com.foodsaver.ui.model.RestaurantUiModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RestaurantCardAdapter extends RecyclerView.Adapter<RestaurantCardAdapter.VH> {
    public interface OnRestaurantClick {
        void onClick(RestaurantUiModel item);
    }

    private final List<RestaurantUiModel> items = new ArrayList<>();
    private final OnRestaurantClick click;

    public RestaurantCardAdapter(OnRestaurantClick click) {
        this.click = click;
    }

    public void submit(List<RestaurantUiModel> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurant_featured, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        RestaurantUiModel item = items.get(position);
        holder.name.setText(item.name);
        holder.rating.setText(String.format(Locale.getDefault(), "\u2605 %.1f", item.rating));
        holder.category.setText(item.category);

        Glide.with(holder.itemView.getContext())
            .load(item.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(holder.image);

        holder.itemView.setOnClickListener(v -> click.onClick(item));
        holder.itemView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(120).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });

        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(16f);
        holder.itemView.animate().alpha(1f).translationY(0f).setDuration(280).start();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name;
        TextView rating;
        TextView category;

        VH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.ivRestaurant);
            name = itemView.findViewById(R.id.tvRestaurantName);
            rating = itemView.findViewById(R.id.tvRestaurantRating);
            category = itemView.findViewById(R.id.tvRestaurantCategory);
        }
    }
}
