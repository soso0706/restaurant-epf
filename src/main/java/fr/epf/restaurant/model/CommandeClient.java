package fr.epf.restaurant.model;

import java.sql.Timestamp;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class CommandeClient {
private Long id;
    private Long clientId;
    private String statut; // EN_ATTENTE, EN_PREPARATION, SERVIE
    private Timestamp dateCommande;
    private List<LigneCommandeClient> lignes;

    public CommandeClient() {}

    public CommandeClient(Long id,Long clientId,String statut,
        Timestamp dateCommande,List<LigneCommandeClient>lignes) {
        this.id = id;
        this.clientId = clientId;
        this.statut = statut;
        this.dateCommande = dateCommande;
        this.lignes = lignes;
    }

    public Long getId() {
        return id; }
    public void setId(Long id) {
        this.id = id; }

    @JsonIgnore
    public Long getClientId() {
        return clientId; }
    public void setClientId(Long clientId) {
        this.clientId = clientId; }

    public String getStatut() {
        return statut; }
    public void setStatut(String statut) {
        this.statut = statut; }

    public Timestamp getDateCommande() {
        return dateCommande; }
    public void setDateCommande(Timestamp dateCommande) {
        this.dateCommande = dateCommande; }

    public List<LigneCommandeClient> getLignes() {
        return lignes; }
    public void setLignes(List<LigneCommandeClient> lignes) {
        this.lignes = lignes; }

    private Client client;

    public Client getClient() {
        return client; }
    public void setClient(Client client) {
        this.client = client; }
}
