package com.foodsaver.ui.components;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.foodsaver.R;
import com.foodsaver.ui.model.DraftReservationItem;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class DraftReservationAdapter extends ArrayAdapter<DraftReservationItem> {
    public interface OnRemove {
        void onRemove(DraftReservationItem item);
    }

    private final LayoutInflater inflater;
    private final OnRemove onRemove;

    public DraftReservationAdapter(@NonNull Context context, @NonNull List<DraftReservationItem> items, OnRemove onRemove) {
        super(context, 0, items);
        this.inflater = LayoutInflater.from(context);
        this.onRemove = onRemove;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) view = inflater.inflate(R.layout.item_draft_reservation, parent, false);

        DraftReservationItem item = getItem(position);
        if (item == null) return view;

        ImageView iv = view.findViewById(R.id.ivDraft);
        TextView panier = view.findViewById(R.id.tvDraftPanier);
        TextView commerce = view.findViewById(R.id.tvDraftCommerce);
        TextView meta = view.findViewById(R.id.tvDraftMeta);
        MaterialButton remove = view.findViewById(R.id.btnRemoveDraft);

        panier.setText(item.panierTitle);
        commerce.setText(item.commerceName);
        meta.setText("Qty: " + item.quantity + "  Ã¢â‚¬Â¢  Total: " + String.format(Locale.getDefault(), "%.2f MAD", item.unitPrice * item.quantity));
        remove.setOnClickListener(v -> onRemove.onRemove(item));

        Glide.with(getContext())
            .load(item.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(iv);

        return view;
    }
}
