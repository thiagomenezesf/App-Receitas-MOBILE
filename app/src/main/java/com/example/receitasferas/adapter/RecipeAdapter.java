package com.example.receitasferas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.receitasferas.R;
import com.example.receitasferas.model.RecipeEntity;
import com.squareup.picasso.Picasso;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private final List<RecipeEntity> recipeList;
    private OnFavoriteClickListener favoriteClickListener;
    private List<String> favoriteTitles; // Lista auxiliar para o Adapter saber quem está favoritado

    public interface OnFavoriteClickListener {
        void onFavoriteClick(RecipeEntity recipe, boolean isCurrentlyFavorite);
    }

    public RecipeAdapter(List<RecipeEntity> recipeList) {
        this.recipeList = recipeList;
    }

    // Método para passar a lista de títulos favoritados do banco para o Adapter
    public void setFavoriteTitles(List<String> favoriteTitles) {
        this.favoriteTitles = favoriteTitles;
        notifyDataSetChanged();
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.favoriteClickListener = listener;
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

        // Carrega imagem
        if (recipe.getImageUrl() != null && !recipe.getImageUrl().isEmpty()) {
            Picasso.get()
                    .load(recipe.getImageUrl())
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(holder.imgRecipe);
        } else {
            holder.imgRecipe.setImageResource(R.mipmap.ic_launcher);
        }

        // Verifica se esta receita específica está favoritada
        boolean isFav = favoriteTitles != null && favoriteTitles.contains(recipe.getTitle());

        // Troca a cor da estrela usando recursos nativos do Android (Amarela/Cinza)
        if (isFav) {
            holder.imgFavorite.setImageResource(android.R.drawable.btn_star_big_on);
        } else {
            holder.imgFavorite.setImageResource(android.R.drawable.btn_star_big_off);
        }

        // Clique no botão de favoritos
        holder.imgFavorite.setOnClickListener(v -> {
            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(recipe, isFav);
            }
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