package com.foodsaver.ui.components;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsaver.R;
import com.foodsaver.ui.model.OnboardingItem;

import java.util.List;

public class OnboardingPagerAdapter extends RecyclerView.Adapter<OnboardingPagerAdapter.VH> {
    private final List<OnboardingItem> items;

    public OnboardingPagerAdapter(List<OnboardingItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding_page, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        OnboardingItem item = items.get(position);
        h.title.setText(item.title);
        h.description.setText(item.description);
        h.mainIcon.setText(item.mainEmoji);
        h.floatOne.setText(item.float1);
        h.floatTwo.setText(item.float2);
        h.floatThree.setText(item.float3);

        h.itemView.setAlpha(0f);
        h.itemView.setTranslationX(40f);
        h.itemView.animate().alpha(1f).translationX(0f).setDuration(350).start();

        startFloating(h.floatOne, -16f, 10f, 2300);
        startFloating(h.floatTwo, -10f, 14f, 2600);
        startFloating(h.floatThree, -14f, 8f, 2400);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private static void startFloating(View view, float from, float to, long duration) {
        ObjectAnimator animator = ObjectAnimator.ofFloat(view, "translationY", from, to);
        animator.setDuration(duration);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.start();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title;
        TextView description;
        TextView mainIcon;
        TextView floatOne;
        TextView floatTwo;
        TextView floatThree;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvOnboardingTitle);
            description = itemView.findViewById(R.id.tvOnboardingDescription);
            mainIcon = itemView.findViewById(R.id.tvMainIllustration);
            floatOne = itemView.findViewById(R.id.tvFloat1);
            floatTwo = itemView.findViewById(R.id.tvFloat2);
            floatThree = itemView.findViewById(R.id.tvFloat3);
        }
    }
}
