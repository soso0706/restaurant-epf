package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.CommandeFournisseurDao;
import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.LigneCommandeFournisseur;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

@Service
public class CommandeFournisseurService {

    private final CommandeFournisseurDao commandeFournisseurDao;
    private final FournisseurDao fournisseurDao;
    private final IngredientDao ingredientDao;

    public CommandeFournisseurService(CommandeFournisseurDao commandeFournisseurDao,
                                       FournisseurDao fournisseurDao,
                                       IngredientDao ingredientDao) {
        this.commandeFournisseurDao = commandeFournisseurDao;
        this.fournisseurDao = fournisseurDao;
        this.ingredientDao = ingredientDao;
    }

    public CommandeFournisseur creerCommande(CreerCommandeFournisseurRequest request) {
        try {
            fournisseurDao.findById(request.getFournisseurId());
        } catch (EmptyResultDataAccessException e) {
            throw new ResourceNotFoundException("Fournisseur introuvable : " + request.getFournisseurId());
        }

        Long commandeId = commandeFournisseurDao.save(request.getFournisseurId());

        for (CreerCommandeFournisseurRequest.LigneCommandeFournisseurDto ligne : request.getLignes()) {
            commandeFournisseurDao.addLigne(
                commandeId,
                ligne.getIngredientId(),
                ligne.getQuantite(),
                ligne.getPrixUnitaire()
            );
        }

        return commandeFournisseurDao.findById(commandeId);
    }

    public CommandeFournisseur envoyer(Long commandeId) {
        CommandeFournisseur commande = commandeFournisseurDao.findById(commandeId);

        if (!commande.getStatut().equals("EN_ATTENTE")) {
            throw new IllegalStateException("La commande n'est pas en attente");
        }

        commandeFournisseurDao.updateStatut(commandeId, "ENVOYEE");
        return commandeFournisseurDao.findById(commandeId);
    }

    public CommandeFournisseur recevoir(Long commandeId) {
        CommandeFournisseur commande = commandeFournisseurDao.findById(commandeId);

        if (!commande.getStatut().equals("ENVOYEE")) {
            throw new IllegalStateException("La commande n'a pas été envoyée");
        }

        for (LigneCommandeFournisseur ligne : commande.getLignes()) {
            Ingredient ingredient = ingredientDao.findById(ligne.getIngredientId());
            ingredientDao.updateStock(
                ligne.getIngredientId(),
                ingredient.getStockActuel() + ligne.getQuantiteCommandee()
            );
        }

        commandeFournisseurDao.updateStatut(commandeId, "RECUE");
        return commandeFournisseurDao.findById(commandeId);
    }
}
