package com.example.receitasferas;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.receitasferas.adapter.RecipeAdapter;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Vincular componentes do XML
        RecyclerView recyclerView = findViewById(R.id.recyclerViewRecipes);
        SearchView searchView = findViewById(R.id.searchView);

        // 2. Inicializar a lista vazia e o Adapter
        temporaryList = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(temporaryList);
        recyclerView.setAdapter(adapter);

        // 3. Configurar o Retrofit com a URL Base da API TheMealDBc
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://www.themealdb.com/api/json/v1/1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(RecipeApiService.class);

        // 4. Fazer uma busca inicial automática por receitas com a letra "b" (ex: beef, bread)
        // Só para a tela não abrir totalmente em branco
        buscarReceitasNaInternet("b");

        // 5. Configurar a Lógica de Busca no SearchView
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.trim().isEmpty()) {
                    buscarReceitasNaInternet(query);
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Se o usuário apagar tudo, voltamos a trazer a lista padrão de teste
                if (newText.isEmpty()) {
                    buscarReceitasNaInternet("b");
                }
                return true;
            }
        });
    }

    // Método que faz a chamada de rede assíncrona usando o Retrofit
    private void buscarReceitasNaInternet(String termoBusca) {
        apiService.searchRecipes(termoBusca).enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<RecipeEntity> receitasVindasDaInternet = response.body().getRecipes();

                    temporaryList.clear();
                    if (receitasVindasDaInternet != null) {
                        temporaryList.addAll(receitasVindasDaInternet);
                    } else {
                        Toast.makeText(MainActivity.this, "Nenhuma receita encontrada.", Toast.LENGTH_SHORT).show();
                    }
                    adapter.notifyDataSetChanged(); // Força o RecyclerView a se atualizar com os dados da internet
                } else {
                    Log.e("API_ERRO", "Resposta mal sucedida: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<RecipeResponse> call, Throwable t) {
                // Entra aqui se não houver internet ou a URL estiver errada
                Log.e("API_ERRO", "Falha na conexão: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Erro de conexão com a internet", Toast.LENGTH_SHORT).show();
            }
        });
    }
}