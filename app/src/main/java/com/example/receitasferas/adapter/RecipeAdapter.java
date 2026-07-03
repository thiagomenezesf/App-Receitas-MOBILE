package com.example.receitasferas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.receitasferas.R;
import com.example.receitasferas.model.RecipeEntity;
import java.util.List;
import java.util.Set;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    public interface OnRecipeClickListener {
        void onRecipeClick(RecipeEntity recipe);
    }

    private List<RecipeEntity> recipeList;
    private Set<String> favoriteIds; // ids (mealId) que já são favoritos, para exibir coração preenchido
    private final OnRecipeClickListener listener;

    public RecipeAdapter(List<RecipeEntity> recipeList, Set<String> favoriteIds, OnRecipeClickListener listener) {
        this.recipeList = recipeList;
        this.favoriteIds = favoriteIds;
        this.listener = listener;
    }

    public void updateFavoriteIds(Set<String> favoriteIds) {
        this.favoriteIds = favoriteIds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        RecipeEntity recipe = recipeList.get(position);

        holder.txtTitle.setText(recipe.getTitle());

        Glide.with(holder.imgRecipe.getContext())
                .load(recipe.getImageUrl())
                .placeholder(R.mipmap.ic_launcher)
                .centerCrop()
                .into(holder.imgRecipe);

        boolean isFav = favoriteIds != null && recipe.getMealId() != null
                && favoriteIds.contains(recipe.getMealId());
        holder.imgFavorite.setImageResource(
                isFav ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRecipeClick(recipe);
        });
    }

    @Override
    public int getItemCount() {
        return recipeList != null ? recipeList.size() : 0;
    }

    public static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle;
        ImageView imgRecipe;
        ImageView imgFavorite;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtRecipeTitle);
            imgRecipe = itemView.findViewById(R.id.imgRecipe);
            imgFavorite = itemView.findViewById(R.id.imgFavoriteHeart);
        }
    }
}