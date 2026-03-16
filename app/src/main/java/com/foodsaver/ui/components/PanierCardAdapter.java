package com.foodsaver.ui.components;

import android.content.Context;
import android.graphics.Paint;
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
import com.foodsaver.data.local.entity.PanierEntity;

import java.util.List;
import java.util.Locale;

public class PanierCardAdapter extends ArrayAdapter<PanierEntity> {
    private final LayoutInflater inflater;

    public PanierCardAdapter(@NonNull Context context, @NonNull List<PanierEntity> paniers) {
        super(context, 0, paniers);
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_panier_card, parent, false);
        }

        PanierEntity item = getItem(position);
        if (item == null) return view;

        ImageView image = view.findViewById(R.id.ivPanier);
        TextView title = view.findViewById(R.id.tvTitle);
        TextView price = view.findViewById(R.id.tvPrice);
        TextView oldPrice = view.findViewById(R.id.tvOldPrice);
        TextView savings = view.findViewById(R.id.tvSavings);
        TextView qty = view.findViewById(R.id.tvQty);
        TextView pickup = view.findViewById(R.id.tvPickup);

        double original = item.originalPrice > item.price ? item.originalPrice : item.price * 2.0;
        double saved = Math.max(0.0, original - item.price);
        title.setText(item.title == null || item.title.isBlank() ? "Panier Surprise" : item.title);
        price.setText(String.format(Locale.getDefault(), "Prix anti-gaspillage: %.2f MAD", item.price));
        oldPrice.setText(String.format(Locale.getDefault(), "Valeur reelle: %.2f MAD", original));
        oldPrice.setPaintFlags(oldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        savings.setText(String.format(Locale.getDefault(), "-%.0f%%", original <= 0 ? 0 : (saved / original) * 100));
        qty.setText("Quantite restante: " + item.quantity + " paniers");
        String start = (item.pickupStartHour == null || item.pickupStartHour.isBlank()) ? "18:00" : item.pickupStartHour;
        String end = (item.pickupEndHour == null || item.pickupEndHour.isBlank()) ? "22:00" : item.pickupEndHour;
        pickup.setText("Retrait sur place: " + start + " - " + end);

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

        return view;
    }
}



