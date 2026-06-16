package com.example.receitasferas.network;

import com.example.receitasferas.model.RecipeResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface RecipeApiService {

    // O endpoint de busca por nome da TheMealDB é "search.php" e o parâmetro é "s"
    @GET("search.php")
    Call<RecipeResponse> searchRecipes(@Query("s") String query);
}