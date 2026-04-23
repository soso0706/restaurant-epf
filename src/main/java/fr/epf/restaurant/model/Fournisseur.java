package fr.epf.restaurant.model;

import java.util.List;

public class Fournisseur {
     private Long id;
    private String nom;
    private String contact;
    private String email;
    private List<FournisseurIngredient> catalogue;

    public Fournisseur() {}

    public Fournisseur(Long id, String nom, String contact, String email, List<FournisseurIngredient> catalogue) {
        this.id = id;
        this.nom = nom;
        this.contact = contact;
        this.email = email;
        this.catalogue = catalogue;
    }

    public Long getId() {
        return id; }
    public void setId(Long id) {
        this.id = id; }

    public String getNom() {
        return nom; }
    public void setNom(String nom) {
        this.nom = nom; }

    public String getContact() {
        return contact; }
    public void setContact(String contact) {
        this.contact = contact; }

    public String getEmail() {
        return email; }
    public void setEmail(String email) {
        this.email = email; }

    public List<FournisseurIngredient> getCatalogue() {
        return catalogue; }
    public void setCatalogue(List<FournisseurIngredient> catalogue) {
        this.catalogue = catalogue; }
}
