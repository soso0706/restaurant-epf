package fr.epf.restaurant.model;

import java.sql.Timestamp;
import java.util.List;

public class CommandeFournisseur {
     private Long id;
    private Long fournisseurId;
    private String statut; // EN_ATTENTE, ENVOYEE, RECUE
    private Timestamp dateCommande;
    private List<LigneCommandeFournisseur> lignes;

    public CommandeFournisseur() {}

    public CommandeFournisseur(Long id, Long fournisseurId, String statut,
        Timestamp dateCommande, List<LigneCommandeFournisseur> lignes) {
        this.id = id;
        this.fournisseurId = fournisseurId;
        this.statut = statut;
        this.dateCommande = dateCommande;
        this.lignes = lignes;
    }

    private Fournisseur fournisseur;

    public Fournisseur getFournisseur() {
        return fournisseur; }
    public void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur; }

    public Long getId() {
        return id; }
    public void setId(Long id) {
        this.id = id; }

    public Long getFournisseurId() {
        return fournisseurId; }
    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId; }

    public String getStatut() {
        return statut; }
    public void setStatut(String statut) {
        this.statut = statut; }

    public Timestamp getDateCommande() {
        return dateCommande; }
    public void setDateCommande(Timestamp dateCommande) {
        this.dateCommande = dateCommande; }

    public List<LigneCommandeFournisseur> getLignes() {
        return lignes; }
    public void setLignes(List<LigneCommandeFournisseur> lignes) {
        this.lignes = lignes; }
}
