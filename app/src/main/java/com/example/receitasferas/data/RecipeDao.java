package com.example.receitasferas.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.receitasferas.model.RecipeEntity;
import java.util.List;

@Dao
public interface RecipeDao {

    @Insert
    void insertFavorite(RecipeEntity recipe);

    @Query("DELETE FROM recipes_favorites WHERE meal_id = :mealId")
    void deleteFavoriteByMealId(String mealId);

    @Query("SELECT * FROM recipes_favorites ORDER BY id DESC")
    List<RecipeEntity> getAllFavorites();

    @Query("SELECT EXISTS(SELECT * FROM recipes_favorites WHERE meal_id = :mealId)")
    boolean isFavorite(String mealId);
}