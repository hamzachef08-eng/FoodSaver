package com.foodsaver.ui.components;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.foodsaver.R;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReservationHistoryAdapter extends ArrayAdapter<ReservationHistoryAdapter.Item> {
    public interface OnCancelClick {
        void onCancel(String reservationId);
    }

    public static class Item {
        public final String reservationId;
        public final String panierName;
        public final String commerceName;
        public final long date;
        public final String status;
        public final double totalPrice;

        public Item(String reservationId, String panierName, String commerceName, long date, String status, double totalPrice) {
            this.reservationId = reservationId;
            this.panierName = panierName;
            this.commerceName = commerceName;
            this.date = date;
            this.status = status;
            this.totalPrice = totalPrice;
        }
    }

    private final LayoutInflater inflater;
    private final OnCancelClick onCancelClick;

    public ReservationHistoryAdapter(@NonNull Context context, @NonNull List<Item> items, OnCancelClick onCancelClick) {
        super(context, 0, items);
        this.inflater = LayoutInflater.from(context);
        this.onCancelClick = onCancelClick;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_reservation_card, parent, false);
        }

        Item item = getItem(position);
        if (item == null) return view;

        TextView tvPanier = view.findViewById(R.id.tvReservationTitle);
        TextView tvCommerce = view.findViewById(R.id.tvReservationCommerce);
        TextView tvDate = view.findViewById(R.id.tvReservationDate);
        TextView tvMeta = view.findViewById(R.id.tvReservationMeta);
        TextView tvStatus = view.findViewById(R.id.tvReservationStatus);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelReservation);

        tvPanier.setText("Panier: " + item.panierName);
        tvCommerce.setText("Commerce: " + item.commerceName);
        tvDate.setText("Date: " + formatDate(item.date));
        tvMeta.setText("Total: " + String.format(Locale.getDefault(), "%.2f MAD", item.totalPrice));
        tvStatus.setText("Status: " + item.status);

        boolean canCancel = !"COMPLETED".equalsIgnoreCase(item.status) && !"CANCELED".equalsIgnoreCase(item.status);
        btnCancel.setVisibility(canCancel ? View.VISIBLE : View.GONE);
        btnCancel.setOnClickListener(v -> onCancelClick.onCancel(item.reservationId));

        return view;
    }

    private static String formatDate(long millis) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(millis));
    }
}
