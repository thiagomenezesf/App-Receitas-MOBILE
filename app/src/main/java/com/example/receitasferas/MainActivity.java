package com.example.receitasferas;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View; // IMPORTANTE: Adicione esta importação
import android.widget.Button;
import android.widget.LinearLayout; // IMPORTANTE: Adicione esta importação
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.receitasferas.adapter.RecipeAdapter;
import com.example.receitasferas.data.AppDatabase;
import com.example.receitasferas.model.MealApiModel;
import com.example.receitasferas.model.RecipeEntity;
import com.example.receitasferas.model.RecipeResponse;
import com.example.receitasferas.network.RecipeApiService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private RecipeAdapter adapter;
    private List<RecipeEntity> currentList;
    private RecipeApiService apiService;
    private AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Declaração do layout informativo
    private LinearLayout layoutTextosInformativos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewRecipes);
        SearchView searchView = findViewById(R.id.searchView);
        Button btnFavoritos = findViewById(R.id.btnFavoritos);

        // Inicialização do layout informativo
        layoutTextosInformativos = findViewById(R.id.layoutTextosInformativos);

        db = AppDatabase.getDatabase(this);

        currentList = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(currentList, new HashSet<>(), recipe -> {
            Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
            intent.putExtra("recipe", recipe);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.themealdb.com/api/json/v1/1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(RecipeApiService.class);

        btnFavoritos.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FavoritosActivity.class)));

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.trim().isEmpty()) {
                    // Esconde os textos informativos ao buscar
                    layoutTextosInformativos.setVisibility(View.GONE);
                    buscarReceitasNaInternet(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.trim().isEmpty()) {
                    currentList.clear();
                    adapter.notifyDataSetChanged();

                    // Mostra os textos informativos de volta se a busca for apagada
                    layoutTextosInformativos.setVisibility(View.VISIBLE);
                }
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarIconesFavoritos();
    }

    private void buscarReceitasNaInternet(String termoBusca) {
        apiService.searchRecipes(termoBusca).enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MealApiModel> meals = response.body().getMeals();

                    currentList.clear();
                    if (meals != null) {
                        for (MealApiModel meal : meals) {
                            currentList.add(meal.toRecipeEntity());
                        }
                    } else {
                        Toast.makeText(MainActivity.this, "Nenhuma receita encontrada.", Toast.LENGTH_SHORT).show();
                        // Opcional: Se quiser que os textos voltem caso não ache nada, use:
                        // layoutTextosInformativos.setVisibility(View.VISIBLE);
                    }
                    adapter.notifyDataSetChanged();
                    atualizarIconesFavoritos();
                } else {
                    Log.e("API_ERRO", "Resposta mal sucedida: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<RecipeResponse> call, Throwable t) {
                Log.e("API_ERRO", "Falha na conexão: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Erro de conexão com a internet", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void atualizarIconesFavoritos() {
        executor.execute(() -> {
            List<RecipeEntity> favoritos = db.recipeDao().getAllFavorites();
            Set<String> ids = new HashSet<>();
            for (RecipeEntity r : favoritos) {
                if (r.getMealId() != null) ids.add(r.getMealId());
            }
            runOnUiThread(() -> adapter.updateFavoriteIds(ids));
        });
    }
}