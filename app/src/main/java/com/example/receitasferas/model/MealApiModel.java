package com.example.receitasferas.model;

import com.google.gson.annotations.SerializedName;

public class MealApiModel {

    @SerializedName("idMeal")
    private String idMeal;

    @SerializedName("strMeal")
    private String strMeal;

    @SerializedName("strMealThumb")
    private String strMealThumb;

    @SerializedName("strInstructions")
    private String strInstructions;

    @SerializedName("strIngredient1") private String i1;
    @SerializedName("strIngredient2") private String i2;
    @SerializedName("strIngredient3") private String i3;
    @SerializedName("strIngredient4") private String i4;
    @SerializedName("strIngredient5") private String i5;
    @SerializedName("strIngredient6") private String i6;
    @SerializedName("strIngredient7") private String i7;
    @SerializedName("strIngredient8") private String i8;
    @SerializedName("strIngredient9") private String i9;
    @SerializedName("strIngredient10") private String i10;
    @SerializedName("strIngredient11") private String i11;
    @SerializedName("strIngredient12") private String i12;
    @SerializedName("strIngredient13") private String i13;
    @SerializedName("strIngredient14") private String i14;
    @SerializedName("strIngredient15") private String i15;
    @SerializedName("strIngredient16") private String i16;
    @SerializedName("strIngredient17") private String i17;
    @SerializedName("strIngredient18") private String i18;
    @SerializedName("strIngredient19") private String i19;
    @SerializedName("strIngredient20") private String i20;

    @SerializedName("strMeasure1") private String m1;
    @SerializedName("strMeasure2") private String m2;
    @SerializedName("strMeasure3") private String m3;
    @SerializedName("strMeasure4") private String m4;
    @SerializedName("strMeasure5") private String m5;
    @SerializedName("strMeasure6") private String m6;
    @SerializedName("strMeasure7") private String m7;
    @SerializedName("strMeasure8") private String m8;
    @SerializedName("strMeasure9") private String m9;
    @SerializedName("strMeasure10") private String m10;
    @SerializedName("strMeasure11") private String m11;
    @SerializedName("strMeasure12") private String m12;
    @SerializedName("strMeasure13") private String m13;
    @SerializedName("strMeasure14") private String m14;
    @SerializedName("strMeasure15") private String m15;
    @SerializedName("strMeasure16") private String m16;
    @SerializedName("strMeasure17") private String m17;
    @SerializedName("strMeasure18") private String m18;
    @SerializedName("strMeasure19") private String m19;
    @SerializedName("strMeasure20") private String m20;

    public String getIdMeal() { return idMeal; }
    public String getStrMeal() { return strMeal; }
    public String getStrMealThumb() { return strMealThumb; }
    public String getStrInstructions() { return strInstructions; }

    // Monta uma string única e legível com todos os ingredientes + medidas
    public String buildIngredientsText() {
        String[] ingredients = {i1,i2,i3,i4,i5,i6,i7,i8,i9,i10,i11,i12,i13,i14,i15,i16,i17,i18,i19,i20};
        String[] measures = {m1,m2,m3,m4,m5,m6,m7,m8,m9,m10,m11,m12,m13,m14,m15,m16,m17,m18,m19,m20};

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ingredients.length; i++) {
            String ing = ingredients[i];
            if (ing != null && !ing.trim().isEmpty()) {
                String meas = measures[i] != null ? measures[i].trim() : "";
                sb.append("• ").append(meas).append(" ").append(ing.trim()).append("\n");
            }
        }
        return sb.toString().trim();
    }

    // Converte o modelo da API para o modelo do Room (usado para exibir e favoritar)
    public RecipeEntity toRecipeEntity() {
        RecipeEntity entity = new RecipeEntity(
                strMeal,
                strMealThumb,
                buildIngredientsText(),
                strInstructions
        );
        entity.setMealId(idMeal);
        return entity;
    }
}