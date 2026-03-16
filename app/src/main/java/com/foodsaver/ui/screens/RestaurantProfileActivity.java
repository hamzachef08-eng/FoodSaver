package com.foodsaver.ui.screens;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.foodsaver.R;
import com.foodsaver.ui.model.DraftReservationItem;
import com.foodsaver.utils.DraftReservationManager;
import com.foodsaver.utils.FavoritesManager;
import com.foodsaver.utils.ReviewManager;
import com.foodsaver.viewmodel.AuthViewModel;
import com.foodsaver.viewmodel.ClientViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class RestaurantProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_profile);

        String commerceId = getIntent().getStringExtra("commerceId");
        String merchantId = getIntent().getStringExtra("merchantId");
        String commerceName = getIntent().getStringExtra("commerceName");
        String commerceDescription = getIntent().getStringExtra("commerceDescription");
        String commerceAddress = getIntent().getStringExtra("commerceAddress");
        String commerceImage = getIntent().getStringExtra("commerceImage");

        ImageView cover = findViewById(R.id.ivRestaurantCover);
        TextView tvName = findViewById(R.id.tvRestaurantName);
        TextView tvRating = findViewById(R.id.tvRestaurantRating);
        ImageButton btnFavorite = findViewById(R.id.btnFavorite);
        TextView tvAddress = findViewById(R.id.tvRestaurantAddress);
        TextView tvDescription = findViewById(R.id.tvRestaurantDescription);
        TextView tvInfoCuisine = findViewById(R.id.tvInfoCuisine);
        TextView tvInfoAddress = findViewById(R.id.tvInfoAddress);
        TextView tvInfoHours = findViewById(R.id.tvInfoHours);
        TextView tvInfoPickup = findViewById(R.id.tvInfoPickup);
        TextView tvReviewSummary = findViewById(R.id.tvReviewSummary);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        EditText etReview = findViewById(R.id.etReview);
        MaterialButton btnSubmitReview = findViewById(R.id.btnSubmitReview);
        LinearLayout reviewsContainer = findViewById(R.id.reviewsContainer);
        TextView tvEmpty = findViewById(R.id.tvBasketsEmpty);
        MaterialButton btnViewBaskets = findViewById(R.id.btnViewBaskets);
        NestedScrollView scroll = findViewById(R.id.profileScroll);
        TextView sectionTitle = findViewById(R.id.tvBasketsSectionTitle);
        LinearLayout basketContainer = findViewById(R.id.basketContainer);

        tvName.setText(commerceName == null ? "Restaurant" : commerceName);
        tvAddress.setText(commerceAddress == null ? "" : commerceAddress);
        tvDescription.setText(commerceDescription == null ? "" : commerceDescription);
        tvRating.setText(String.format(Locale.getDefault(), "\u2605 %.1f", 4.6));
        tvInfoCuisine.setText("Cuisine: " + inferCuisine(commerceName, commerceDescription));
        tvInfoAddress.setText("Address: " + (commerceAddress == null ? "N/A" : commerceAddress));
        tvInfoHours.setText("Open: 10:00 - 23:00");
        tvInfoPickup.setText("Retrait sur place uniquement (pas de livraison)");

        FavoritesManager favoritesManager = new FavoritesManager(this);
        ReviewManager reviewManager = new ReviewManager(this);
        updateFavoriteIcon(btnFavorite, favoritesManager.isFavorite(commerceId));
        btnFavorite.setOnClickListener(v -> {
            boolean nowFav = favoritesManager.toggleFavorite(commerceId);
            updateFavoriteIcon(btnFavorite, nowFav);
            Toast.makeText(this, nowFav ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();
        });

        renderReviews(reviewManager, commerceId, tvReviewSummary, reviewsContainer, tvRating);
        btnSubmitReview.setOnClickListener(v -> {
            int stars = Math.round(ratingBar.getRating());
            String comment = etReview.getText().toString().trim();
            if (stars < 1) {
                Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
                return;
            }
            reviewManager.addReview(commerceId, stars, comment);
            etReview.setText("");
            ratingBar.setRating(0f);
            renderReviews(reviewManager, commerceId, tvReviewSummary, reviewsContainer, tvRating);
            Toast.makeText(this, "Review added", Toast.LENGTH_SHORT).show();
        });

        Glide.with(this)
            .load(commerceImage)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .centerCrop()
            .into(cover);

        btnViewBaskets.setOnClickListener(v -> scroll.smoothScrollTo(0, sectionTitle.getTop() - 24));

        ClientViewModel clientVm = new ViewModelProvider(this).get(ClientViewModel.class);
        AuthViewModel authVm = new ViewModelProvider(this).get(AuthViewModel.class);
        DraftReservationManager draftManager = new DraftReservationManager(this);

        if (commerceId == null) return;
        clientVm.paniers(commerceId).observe(this, paniers -> {
            basketContainer.removeAllViews();
            tvEmpty.setVisibility(paniers.isEmpty() ? View.VISIBLE : View.GONE);
            LayoutInflater inflater = LayoutInflater.from(this);

            for (var panier : paniers) {
                View card = inflater.inflate(R.layout.item_panier_card, basketContainer, false);

                ImageView image = card.findViewById(R.id.ivPanier);
                TextView title = card.findViewById(R.id.tvTitle);
                TextView price = card.findViewById(R.id.tvPrice);
                TextView oldPrice = card.findViewById(R.id.tvOldPrice);
                TextView savings = card.findViewById(R.id.tvSavings);
                TextView qty = card.findViewById(R.id.tvQty);
                TextView pickup = card.findViewById(R.id.tvPickup);

                double original = panier.originalPrice > panier.price ? panier.originalPrice : panier.price * 2.0;
                double saved = original - panier.price;
                title.setText(panier.title);
                price.setText(String.format(Locale.getDefault(), "Prix anti-gaspillage: %.2f MAD", panier.price));
                oldPrice.setText(String.format(Locale.getDefault(), "Valeur reelle: %.2f MAD", original));
                oldPrice.setPaintFlags(oldPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                savings.setText(String.format(Locale.getDefault(), "-%.0f%%", (saved / original) * 100));
                qty.setText("Quantite restante: " + panier.quantity + " paniers");
                String start = (panier.pickupStartHour == null || panier.pickupStartHour.isBlank()) ? "18:00" : panier.pickupStartHour;
                String end = (panier.pickupEndHour == null || panier.pickupEndHour.isBlank()) ? "22:00" : panier.pickupEndHour;
                pickup.setText("Retrait sur place: " + start + " - " + end);

                Glide.with(this)
                    .load(panier.imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(image);

                card.setOnClickListener(v -> {
                    String userId = authVm.sessionUserId();
                    if (userId == null) return;
                    if (panier.quantity <= 0) {
                        Toast.makeText(this, "This basket is out of stock", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    EditText etQty = new EditText(this);
                    etQty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                    etQty.setText("1");
                    etQty.setHint("1 to " + panier.quantity);
                    int pad = (int) (16 * getResources().getDisplayMetrics().density);
                    LinearLayout holder = new LinearLayout(this);
                    holder.setPadding(pad, pad / 2, pad, 0);
                    holder.addView(etQty, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ));

                    new AlertDialog.Builder(this)
                        .setTitle("Confirmer le panier anti-gaspillage")
                        .setMessage("Panier surprise: " + panier.title + "\nPrix anti-gaspillage: " + String.format(Locale.getDefault(), "%.2f MAD", panier.price) + "\nRetrait: " + start + " - " + end + "\nDisponible: " + panier.quantity + "\n\nChoisissez la quantite:")
                        .setView(holder)
                        .setPositiveButton("Confirm", (dialog, which) -> {
                            int qtySelected = parseInt(etQty.getText().toString().trim());
                            if (qtySelected <= 0 || qtySelected > panier.quantity) {
                                Toast.makeText(this, "Please select quantity between 1 and " + panier.quantity, Toast.LENGTH_SHORT).show();
                                return;
                            }
                            double total = panier.price * qtySelected;
                            draftManager.addOrReplace(new DraftReservationItem(
                                panier.id,
                                panier.title,
                                commerceId,
                                commerceName == null ? "Restaurant" : commerceName,
                                merchantId == null ? "" : merchantId,
                                panier.price,
                                qtySelected,
                                panier.imageUrl
                            ));
                            Toast.makeText(this, "Ajoute au panier de reservation | Total: " + String.format(Locale.getDefault(), "%.2f MAD", total), Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                });

                basketContainer.addView(card);
            }
        });

        View root = findViewById(R.id.restaurantProfileRoot);
        root.setAlpha(0f);
        root.setTranslationY(20f);
        root.animate().alpha(1f).translationY(0f).setDuration(360).start();
    }

    private String inferCuisine(String name, String description) {
        String text = ((name == null ? "" : name) + " " + (description == null ? "" : description)).toLowerCase(Locale.ROOT);
        if (text.contains("pizza") || text.contains("italian")) return "Italian";
        if (text.contains("sushi")) return "Japanese";
        if (text.contains("burger")) return "Fast food";
        if (text.contains("seafood") || text.contains("fish")) return "Seafood";
        if (text.contains("moroccan")) return "Moroccan";
        return "Mixed";
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateFavoriteIcon(ImageButton button, boolean favorite) {
        button.setImageResource(favorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
    }

    private void renderReviews(ReviewManager manager, String commerceId, TextView summary, LinearLayout container, TextView headerRating) {
        List<ReviewManager.Review> list = manager.getReviews(commerceId);
        summary.setText(manager.summary(commerceId));

        if (!list.isEmpty()) {
            float avg = 0f;
            for (ReviewManager.Review review : list) avg += review.rating;
            avg = avg / list.size();
            headerRating.setText(String.format(Locale.getDefault(), "\u2605 %.1f", avg));
        }

        container.removeAllViews();
        int count = Math.min(5, list.size());
        for (int i = 0; i < count; i++) {
            ReviewManager.Review review = list.get(i);
            TextView item = new TextView(this);
            String stars = buildStars(review.rating);
            item.setText(stars + "  " + (review.comment == null || review.comment.isEmpty() ? "No comment" : review.comment));
            item.setTextColor(getColor(R.color.text_secondary));
            item.setTextSize(13f);
            item.setPadding(0, 6, 0, 6);
            container.addView(item);
        }
    }

    private String buildStars(int rating) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < rating ? '\u2605' : '\u2606');
        }
        return sb.toString();
    }
}


