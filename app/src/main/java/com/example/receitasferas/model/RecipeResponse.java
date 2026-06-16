package com.example.receitasferas.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RecipeResponse {

    // CORRIGIDO: A TheMealDB retorna a lista dentro da chave "meals"
    @SerializedName("meals")
    private List<RecipeEntity> recipes;

    public List<RecipeEntity> getRecipes() {
        return recipes;
    }

    public void setRecipes(List<RecipeEntity> recipes) {
        this.recipes = recipes;
    }
}