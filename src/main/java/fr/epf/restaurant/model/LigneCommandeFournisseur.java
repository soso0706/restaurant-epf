package fr.epf.restaurant.model;

public class LigneCommandeFournisseur {
    private Long id;
    private Long commandeFournisseurId;
    private Long ingredientId;
    private Double quantiteCommandee;
    private Double prixUnitaire;

    public LigneCommandeFournisseur() {}

    public LigneCommandeFournisseur(Long id, Long commandeFournisseurId,
        Long ingredientId, Double quantiteCommandee, Double prixUnitaire) {
        this.id = id;
        this.commandeFournisseurId = commandeFournisseurId;
        this.ingredientId = ingredientId;
        this.quantiteCommandee = quantiteCommandee;
        this.prixUnitaire = prixUnitaire;
    }

    private Ingredient ingredient;

    public Ingredient getIngredient() {
        return ingredient; }
    public void setIngredient(Ingredient ingredient) {
        this.ingredient = ingredient; }

    public Long getId() {
        return id; }
    public void setId(Long id) {
        this.id = id; }

    public Long getCommandeFournisseurId() {
        return commandeFournisseurId; }
    public void setCommandeFournisseurId(Long commandeFournisseurId) {
        this.commandeFournisseurId = commandeFournisseurId; }

    public Long getIngredientId() {
        return ingredientId; }
    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId; }

    public Double getQuantiteCommandee() {
        return quantiteCommandee; }
    public void setQuantiteCommandee(Double quantiteCommandee) {
        this.quantiteCommandee = quantiteCommandee; }

    public Double getPrixUnitaire() {
        return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) {
        this.prixUnitaire = prixUnitaire; }
}
