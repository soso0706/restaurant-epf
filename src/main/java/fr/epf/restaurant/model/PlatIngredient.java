package fr.epf.restaurant.model;

public class PlatIngredient {
    private Long platId;
    private Long ingredientId;
    private double quantite;
    private Ingredient ingredient;

    public PlatIngredient() {
    }

    public PlatIngredient(Long platId, Long ingredientId, double quantite) {
        this.platId = platId;
        this.ingredientId = ingredientId;
        this.quantite = quantite;
    }

    public Long getPlatId() {
        return platId;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public double getQuantiteRequise() {
        return quantite;
    }

    public void setPlatId(Long platId) {
        this.platId = platId;
    }

    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public void setQuantite(double quantite) {
        this.quantite = quantite;
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public void setIngredient(Ingredient ingredient) {
        this.ingredient = ingredient;
    }
}
