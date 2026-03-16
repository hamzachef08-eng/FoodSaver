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

import java.util.List;

public class ModernListAdapter extends ArrayAdapter<String> {
    private final LayoutInflater inflater;

    public ModernListAdapter(@NonNull Context context, @NonNull List<String> items) {
        super(context, 0, items);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = inflater.inflate(R.layout.item_modern_list, parent, false);
        }
        TextView tv = view.findViewById(R.id.tvLine);
        String item = getItem(position);
        tv.setText(format(item == null ? "" : item));
        return view;
    }

    private String format(String raw) {
        String[] parts = raw.split("\\|");
        if (parts.length <= 1) return raw;
        StringBuilder sb = new StringBuilder(parts[0].trim());
        for (int i = 1; i < parts.length; i++) {
            sb.append('\n').append("- ").append(parts[i].trim());
        }
        return sb.toString();
    }
}
