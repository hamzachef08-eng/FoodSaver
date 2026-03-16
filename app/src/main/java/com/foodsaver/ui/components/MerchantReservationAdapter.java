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
import com.foodsaver.data.local.entity.ReservationEntity;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MerchantReservationAdapter extends ArrayAdapter<ReservationEntity> {
    public interface OnConfirm {
        void onConfirm(ReservationEntity reservation);
    }

    private final LayoutInflater inflater;
    private final OnConfirm onConfirm;

    public MerchantReservationAdapter(@NonNull Context context, @NonNull List<ReservationEntity> items, OnConfirm onConfirm) {
        super(context, 0, items);
        inflater = LayoutInflater.from(context);
        this.onConfirm = onConfirm;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_reservation_card, parent, false);
        }

        ReservationEntity item = getItem(position);
        if (item == null) return view;

        TextView title = view.findViewById(R.id.tvReservationTitle);
        TextView meta = view.findViewById(R.id.tvReservationMeta);
        TextView status = view.findViewById(R.id.tvReservationStatus);
        MaterialButton action = view.findViewById(R.id.btnCancelReservation);

        title.setText("Reservation #" + shortId(item.id));
        meta.setText(formatDate(item.date) + "  Ã¢â‚¬Â¢  " + String.format(Locale.getDefault(), "%.2f MAD", item.totalPrice));
        status.setText("Status: " + item.status);

        if ("PENDING".equalsIgnoreCase(item.status)) {
            action.setVisibility(View.VISIBLE);
            action.setText("Confirm");
            action.setOnClickListener(v -> onConfirm.onConfirm(item));
        } else {
            action.setVisibility(View.GONE);
        }

        return view;
    }

    private static String shortId(String id) {
        if (id == null) return "--";
        return id.length() <= 8 ? id : id.substring(0, 8);
    }

    private static String formatDate(long millis) {
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(new Date(millis));
    }
}
