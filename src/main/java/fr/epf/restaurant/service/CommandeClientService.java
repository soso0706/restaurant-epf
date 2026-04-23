package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.ClientDao;
import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.dto.AlerteStockDto;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.PreparationResultDto;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.LigneCommandeClient;

import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

@Service
public class CommandeClientService {

    private final CommandeClientDao commandeClientDao;
    private final ClientDao clientDao;
    private final PlatDao platDao;
    private final StockService stockService;
    private final IngredientDao ingredientDao;

    public CommandeClientService(CommandeClientDao commandeClientDao,
                                  ClientDao clientDao,
                                  PlatDao platDao,
                                  StockService stockService,
                                  IngredientDao ingredientDao) {
        this.commandeClientDao = commandeClientDao;
        this.clientDao = clientDao;
        this.platDao = platDao;
        this.stockService = stockService;
        this.ingredientDao = ingredientDao;
    }

    public Long creerCommande(CreerCommandeClientRequest request) {
        try {
            clientDao.findById(request.getClientId());
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException("Client introuvable : " + request.getClientId());
        }

        Long commandeId = commandeClientDao.save(request.getClientId());

        for (CreerCommandeClientRequest.LigneCommandeClientDto ligne : request.getLignes()) {
            commandeClientDao.addLigne(commandeId, ligne.getPlatId(), ligne.getQuantite());
        }

        return commandeId;
    }

    public CommandeClient creerEtRetourner(CreerCommandeClientRequest request) {
        Long commandeId = creerCommande(request);
        CommandeClient commande = commandeClientDao.findById(commandeId);

        commande.setClient(clientDao.findById(commande.getClientId()));

        for (LigneCommandeClient ligne : commande.getLignes()) {
            ligne.setPlat(platDao.findById(ligne.getPlatId()));
        }

        return commande;
    }

    public PreparationResultDto preparer(Long commandeId) {
    CommandeClient commande = commandeClientDao.findById(commandeId);

    if (!commande.getStatut().equals("EN_ATTENTE")) {
        throw new IllegalStateException("La commande n'est pas en attente");
    }

    stockService.consommerStock(commande.getLignes());
    commandeClientDao.updateStatut(commandeId, "EN_PREPARATION");

    CommandeClient commandeMiseAJour = commandeClientDao.findById(commandeId);
    List<Ingredient> alertes = ingredientDao.findSousSeuil(); // les ingrédients sous seuil après consommation

    List<AlerteStockDto> alerteDtos = alertes.stream()
    .map(i -> new AlerteStockDto(
        i.getId(),
        i.getNom(),
        i.getStockActuel(),
        i.getSeuilAlerte(),
        i.getSeuilAlerte() > i.getStockActuel()
            ? 2 * (i.getSeuilAlerte() - i.getStockActuel())
            : i.getSeuilAlerte()
    ))
    .collect(java.util.stream.Collectors.toList());

    return new PreparationResultDto(commandeMiseAJour, alerteDtos);
}

public CommandeClient servir(Long commandeId) {
    CommandeClient commande = commandeClientDao.findById(commandeId);

    if (!commande.getStatut().equals("EN_PREPARATION")) {
        throw new IllegalStateException("La commande n'est pas en préparation");
    }

    commandeClientDao.updateStatut(commandeId, "SERVIE");
    return commandeClientDao.findById(commandeId);
}


}
