package fr.epf.restaurant.model;

public class FournisseurIngredient {
    private Long fournisseurId;
    private Long ingredientId;
    private Double prixUnitaire;
    private String ingredientNom;
    private String ingredientUnite;


    public FournisseurIngredient() {}

    public FournisseurIngredient(Long fournisseurId, Long ingredientId, Double prixUnitaire) {
        this.fournisseurId = fournisseurId;
        this.ingredientId = ingredientId;
        this.prixUnitaire = prixUnitaire;

    }

    public FournisseurIngredient(Long fournisseurId, Long ingredientId, Double prixUnitaire,
         String ingredientNom, String ingredientUnite) {
    this.fournisseurId = fournisseurId;
    this.ingredientId = ingredientId;
    this.prixUnitaire = prixUnitaire;
    this.ingredientNom = ingredientNom;
    this.ingredientUnite = ingredientUnite;

    }

    public Long getFournisseurId() {
        return fournisseurId; }
    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId; }

    public Long getIngredientId() {
        return ingredientId; }
    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId; }

    public Double getPrixUnitaire() {
        return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) {
        this.prixUnitaire = prixUnitaire; }

    public String getIngredientNom() {
         return ingredientNom; }
    public void setIngredientNom(String ingredientNom) {
         this.ingredientNom = ingredientNom; }

    public String getIngredientUnite() {
         return ingredientUnite; }
    public void setIngredientUnite(String ingredientUnite) {
         this.ingredientUnite = ingredientUnite; }


    private String fournisseurNom;

    public String getFournisseurNom() {
        return fournisseurNom;
    }

    public void setFournisseurNom(String fournisseurNom) {
        this.fournisseurNom = fournisseurNom;
    }

}
