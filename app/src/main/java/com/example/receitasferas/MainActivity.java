package com.example.receitasferas;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.receitasferas.adapter.RecipeAdapter;
import com.example.receitasferas.data.AppDatabase;
import com.example.receitasferas.model.RecipeEntity;
import com.example.receitasferas.model.RecipeResponse;
import com.example.receitasferas.network.RecipeApiService;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private RecipeAdapter adapter;
    private List<RecipeEntity> temporaryList;
    private RecipeApiService apiService;
    private AppDatabase database;

    private List<String> listFavTitles = new ArrayList<>();
    private boolean mostrandoApenasFavoritos = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) { // CORRIGIDO AQUI
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = androidx.room.Room.databaseBuilder(
                getApplicationContext(),
                AppDatabase.class,
                "recipe_database"
        ).build();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewRecipes);
        SearchView searchView = findViewById(R.id.searchView);
        Button btnToggleFavorites = findViewById(R.id.btnToggleFavorites);

        temporaryList = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(temporaryList);
        recyclerView.setAdapter(adapter);

        // Carrega o estado inicial das estrelas amarela/cinza vindas do banco
        atualizarListaDeEstrelas();

        // Configuração do clique no Favorito (Adiciona ou Remove)
        adapter.setOnFavoriteClickListener(new RecipeAdapter.OnFavoriteClickListener() {
            @Override
            public void onFavoriteClick(RecipeEntity recipe, boolean isCurrentlyFavorite) {
                gerenciarFavorito(recipe, isCurrentlyFavorite);
            }
        });

        // Alternar entre aba de buscas da internet e aba de favoritados salvos
        btnToggleFavorites.setOnClickListener(v -> {
            mostrandoApenasFavoritos = !mostrandoApenasFavoritos;
            if (mostrandoApenasFavoritos) {
                btnToggleFavorites.setText("Voltar para a Busca");
                carregarFavoritosDoBanco();
            } else {
                btnToggleFavorites.setText("Ver Favoritos");
                buscarReceitasNaInternet("b");
            }
        });

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.themealdb.com/api/json/v1/1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(RecipeApiService.class);
        buscarReceitasNaInternet("b");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!mostrandoApenasFavoritos && !query.trim().isEmpty()) {
                    buscarReceitasNaInternet(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (!mostrandoApenasFavoritos && newText.isEmpty()) {
                    buscarReceitasNaInternet("b");
                }
                return true;
            }
        });
    }

    private void buscarReceitasNaInternet(String termoBusca) {
        apiService.searchRecipes(termoBusca).enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<RecipeEntity> receitas = response.body().getRecipes();
                    temporaryList.clear();
                    if (receitas != null) temporaryList.addAll(receitas);
                    adapter.notifyDataSetChanged();
                }
            }
            @Override public void onFailure(Call<RecipeResponse> call, Throwable t) {}
        });
    }

    // Gerencia se adiciona ou remove do SQLite baseado no estado atual da estrela
    // Gerencia se adiciona ou remove do SQLite baseado no estado atual da estrela
    private void gerenciarFavorito(RecipeEntity recipe, boolean jáEraFavorito) {
        new Thread(() -> {
            try {
                if (jáEraFavorito) {
                    // CORRIGIDO: Agora deleta explicitamente pelo título da receita
                    database.recipeDao().deleteByTitle(recipe.getTitle());

                    runOnUiThread(() -> Toast.makeText(this, "Removido dos favoritos", Toast.LENGTH_SHORT).show());
                } else {
                    database.recipeDao().insertFavorite(recipe);
                    runOnUiThread(() -> Toast.makeText(this, "Adicionado aos favoritos!", Toast.LENGTH_SHORT).show());
                }

                // Recarrega as listas para atualizar as cores das estrelas imediatamente
                atualizarListaDeEstrelas();

                // Se estiver na aba de favoritos, atualiza a tela para sumir com o item deletado
                if (mostrandoApenasFavoritos) {
                    carregarFavoritosDoBanco();
                }
            } catch (Exception e) {
                Log.e("ROOM_ERRO", "Erro ao alternar favorito: " + e.getMessage());
            }
        }).start();
    }

    // Busca todos do banco e atualiza o Adapter para colorir as estrelas de amarelo
    private void atualizarListaDeEstrelas() {
        new Thread(() -> {
            List<RecipeEntity> favs = database.recipeDao().getAllFavorites();
            listFavTitles.clear();
            for (RecipeEntity r : favs) {
                listFavTitles.add(r.getTitle());
            }
            runOnUiThread(() -> adapter.setFavoriteTitles(listFavTitles));
        }).start();
    }

    // Altera a lista do RecyclerView para exibir apenas o que está guardado no Room
    private void carregarFavoritosDoBanco() {
        new Thread(() -> {
            List<RecipeEntity> favs = database.recipeDao().getAllFavorites();
            runOnUiThread(() -> {
                temporaryList.clear();
                temporaryList.addAll(favs);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }
}