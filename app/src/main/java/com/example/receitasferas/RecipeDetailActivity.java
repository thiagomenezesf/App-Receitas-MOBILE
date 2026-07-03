package com.example.receitasferas;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.receitasferas.data.AppDatabase;
import com.example.receitasferas.model.RecipeEntity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RecipeDetailActivity extends AppCompatActivity {

    private AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private RecipeEntity recipe;
    private ImageView imgFavorite;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        db = AppDatabase.getDatabase(this);

        recipe = (RecipeEntity) getIntent().getSerializableExtra("recipe");
        if (recipe == null) {
            Toast.makeText(this, "Erro ao carregar receita.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView imgRecipe = findViewById(R.id.imgDetailRecipe);
        TextView txtTitle = findViewById(R.id.txtDetailTitle);
        TextView txtIngredients = findViewById(R.id.txtDetailIngredients);
        TextView txtInstructions = findViewById(R.id.txtDetailInstructions);
        imgFavorite = findViewById(R.id.btnFavoriteDetail);

        txtTitle.setText(recipe.getTitle());
        txtIngredients.setText(recipe.getIngredients());
        txtInstructions.setText(recipe.getInstructions());

        Glide.with(this)
                .load(recipe.getImageUrl())
                .placeholder(R.mipmap.ic_launcher)
                .centerCrop()
                .into(imgRecipe);

        verificarSeEhFavorito();

        imgFavorite.setOnClickListener(v -> alternarFavorito());
    }

    private void verificarSeEhFavorito() {
        executor.execute(() -> {
            boolean fav = recipe.getMealId() != null && db.recipeDao().isFavorite(recipe.getMealId());
            runOnUiThread(() -> {
                isFavorite = fav;
                atualizarIconeFavorito();
            });
        });
    }

    private void alternarFavorito() {
        if (isFavorite) {
            executor.execute(() -> {
                db.recipeDao().deleteFavoriteByMealId(recipe.getMealId());
                runOnUiThread(() -> {
                    isFavorite = false;
                    atualizarIconeFavorito();
                    Toast.makeText(this, "Receita removida dos favoritos.", Toast.LENGTH_SHORT).show();
                });
            });
        } else {
            executor.execute(() -> {
                db.recipeDao().insertFavorite(recipe);
                runOnUiThread(() -> {
                    isFavorite = true;
                    atualizarIconeFavorito();
                    Toast.makeText(this, "Receita salva nos favoritos!", Toast.LENGTH_SHORT).show();
                });
            });
        }
    }

    private void atualizarIconeFavorito() {
        imgFavorite.setImageResource(
                isFavorite ? android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off
        );
    }
}