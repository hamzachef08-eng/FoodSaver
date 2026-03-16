package com.foodsaver.ui.components;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsaver.R;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {
    public interface OnCategorySelected {
        void onSelect(String category);
    }

    private final List<String> categories = new ArrayList<>();
    private int selected = 0;
    private final OnCategorySelected callback;

    public CategoryAdapter(OnCategorySelected callback) {
        this.callback = callback;
    }

    public void submit(List<String> list) {
        categories.clear();
        categories.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_chip, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        String item = categories.get(position);
        h.label.setText(item);
        h.label.setSelected(position == selected);
        h.label.setOnClickListener(v -> {
            int old = selected;
            selected = h.getAdapterPosition();
            notifyItemChanged(old);
            notifyItemChanged(selected);
            callback.onSelect(categories.get(selected));
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView label;

        VH(@NonNull View itemView) {
            super(itemView);
            label = itemView.findViewById(R.id.tvCategory);
        }
    }
}
