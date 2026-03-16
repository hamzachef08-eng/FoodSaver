package com.foodsaver.ui.components;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.foodsaver.R;
import com.foodsaver.data.local.entity.CommerceEntity;

import java.util.List;

public class CommerceCardAdapter extends ArrayAdapter<CommerceEntity> {
    private final LayoutInflater inflater;

    public CommerceCardAdapter(@NonNull Context context, @NonNull List<CommerceEntity> commerces) {
        super(context, 0, commerces);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_commerce_card, parent, false);
        }

        CommerceEntity item = getItem(position);
        if (item == null) return view;

        ImageView image = view.findViewById(R.id.ivCommerce);
        TextView name = view.findViewById(R.id.tvName);
        TextView desc = view.findViewById(R.id.tvDesc);
        TextView address = view.findViewById(R.id.tvAddress);

        name.setText(item.name);
        desc.setText(item.description);
        address.setText(item.address);

        Glide.with(getContext())
            .load(item.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(image);

        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(120).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });
        view.setAlpha(0f);
        view.setTranslationY(14f);
        view.animate().alpha(1f).translationY(0f).setDuration(260).start();

        return view;
    }
}
