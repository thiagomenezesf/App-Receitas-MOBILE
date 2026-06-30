package com.example.receitasferas.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RecipeResponse {

    @SerializedName("meals")
    private List<MealApiModel> meals;

    public List<MealApiModel> getMeals() {
        return meals;
    }
}