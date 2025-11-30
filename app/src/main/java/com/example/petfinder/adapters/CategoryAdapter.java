package com.example.petfinder.adapters;


import android.content.Context;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView; // ⭐ NOUVEAU: Ajout de l'importation pour CardView
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.petfinder.R;
import com.example.petfinder.models.Category;

import java.util.List;

// Adaptateur pour la liste horizontale des catégories
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategorySelectedListener {
        void onCategorySelected(String categoryName);
    }
    private final Context context;
    private final List<Category> categories;
    private OnCategorySelectedListener listener;

    private String selectedCategoryName = "Dog";

    public CategoryAdapter(Context context, List<Category> categories, OnCategorySelectedListener listener) {
        this.context = context;
        this.categories = categories;
        this.listener = listener;
    }

    public void setSelectedCategory(String categoryName) {
        this.selectedCategoryName = categoryName;
        // ⭐ Optimisation: Nous n'avons besoin de rafraîchir que l'ancienne et la nouvelle catégorie sélectionnée
        // Cependant, notifyDataSetChanged() est plus sûr ici si vous ne suivez pas les index.
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.categoryName.setText(category.getName());
        holder.categoryIcon.setImageResource(category.getIconResourceId());

        boolean isSelected = category.getName().equals(selectedCategoryName);

        // Récupération des couleurs
        int selectedColor = ContextCompat.getColor(context, R.color.cyan_highlight);
        int defaultColor = ContextCompat.getColor(context, R.color.gray_dark);
        int whiteColor = ContextCompat.getColor(context, R.color.white);

        if (isSelected) {
            // Pas de fond pour le conteneur (Linear Layout)
            holder.itemView.setBackgroundResource(0);

            // Fond du cercle (CardView) en couleur d'accentuation
            holder.categoryCard.setCardBackgroundColor(selectedColor);

            // Icône en blanc pour le contraste
            holder.categoryIcon.setColorFilter(whiteColor, PorterDuff.Mode.SRC_IN);

            // Texte en couleur d'accentuation
            holder.categoryName.setTextColor(selectedColor);
        } else {
            // Pas de fond pour le conteneur
            holder.itemView.setBackgroundResource(0);

            // Fond du cercle (CardView) en blanc
            holder.categoryCard.setCardBackgroundColor(whiteColor);

            // Icône en gris foncé
            holder.categoryIcon.setColorFilter(defaultColor, PorterDuff.Mode.SRC_IN);

            // Texte en gris foncé
            holder.categoryName.setTextColor(defaultColor);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategorySelected(category.getName());
                setSelectedCategory(category.getName());
            }
        });

    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {

        // ⭐ CORRECTION: Déclaration de la variable categoryCard
        CardView categoryCard;

        ImageView categoryIcon;
        TextView categoryName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);

            // ⭐ Liaison de la vue (R.id.categoryCard doit exister dans item_category.xml)
            categoryCard = itemView.findViewById(R.id.categoryCard);

            categoryIcon = itemView.findViewById(R.id.categoryIcon);
            categoryName = itemView.findViewById(R.id.categoryName);
        }
    }
}