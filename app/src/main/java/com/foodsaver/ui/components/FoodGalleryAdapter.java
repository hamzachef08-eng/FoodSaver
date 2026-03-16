package com.foodsaver.ui.components;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodsaver.R;

import java.util.ArrayList;
import java.util.List;

public class FoodGalleryAdapter extends RecyclerView.Adapter<FoodGalleryAdapter.VH> {
    private final List<String> images = new ArrayList<>();

    public void submit(List<String> list) {
        images.clear();
        images.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food_gallery, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String url = images.get(position);
        Glide.with(h.itemView.getContext())
            .load(url)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(h.image);

        h.itemView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(120).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView image;

        VH(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.ivFood);
        }
    }
}
