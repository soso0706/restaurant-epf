package fr.epf.restaurant;

import fr.epf.restaurant.config.AppConfig;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.CreerCommandeFournisseurRequest;
import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.service.CommandeClientService;
import fr.epf.restaurant.service.CommandeFournisseurService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringJUnitConfig(AppConfig.class)
public class RestaurantTests {

    @Autowired
    private CommandeClientService commandeClientService;

    @Autowired
    private CommandeFournisseurService commandeFournisseurService;

    @Autowired
    private IngredientDao ingredientDao;


    // Test 1 : Créer une commande avec un client inexistant -> ResourceNotFoundException
    @Test
    void creerCommandeclientInexistantleveException() {
        CreerCommandeClientRequest request = new CreerCommandeClientRequest();
        request.setClientId(9999L);
        CreerCommandeClientRequest.LigneCommandeClientDto ligne =
            new CreerCommandeClientRequest.LigneCommandeClientDto();
        ligne.setPlatId(1L);
        ligne.setQuantite(1);
        request.setLignes(List.of(ligne));

        assertThrows(ResourceNotFoundException.class,
            () -> commandeClientService.creerCommande(request));
    }

    // Test 2 : Passer en préparation avec stock insuffisant -> StockInsuffisantException
    @Test
    void preparerstockInsuffisantleveException() {
        // Vider le stock de tous les ingrédients
        List<Ingredient> ingredients = ingredientDao.findAll();
        for (Ingredient i : ingredients) {
            ingredientDao.updateStock(i.getId(), 0.0);
        }

        CreerCommandeClientRequest request = new CreerCommandeClientRequest();
        request.setClientId(1L);
        CreerCommandeClientRequest.LigneCommandeClientDto ligne =
            new CreerCommandeClientRequest.LigneCommandeClientDto();
        ligne.setPlatId(1L);
        ligne.setQuantite(1);
        request.setLignes(List.of(ligne));
        Long commandeId = commandeClientService.creerCommande(request);

        assertThrows(StockInsuffisantException.class,
            () -> commandeClientService.preparer(commandeId));
    }

    // Test 3 : Créer une commande fournisseur avec fournisseur inexistant -> ResourceNotFoundException
    @Test
    void creerCommandeFournisseurfournisseurInexistantleveException() {
        CreerCommandeFournisseurRequest request = new CreerCommandeFournisseurRequest();
        request.setFournisseurId(9999L);
        CreerCommandeFournisseurRequest.LigneCommandeFournisseurDto ligne =
            new CreerCommandeFournisseurRequest.LigneCommandeFournisseurDto();
        ligne.setIngredientId(1L);
        ligne.setQuantite(100.0);
        ligne.setPrixUnitaire(0.05);
        request.setLignes(List.of(ligne));

        assertThrows(ResourceNotFoundException.class,
            () -> commandeFournisseurService.creerCommande(request));
    }

    // Test 4 : Un ingrédient sous le seuil est bien retourné par findSousSeuil
    @Test
    void findIngredientsSousSeuilretourneBienLesAlertes() {
        ingredientDao.updateStock(1L, 10.0); // seuil = 200 → alerte

        List<Ingredient> alertes = ingredientDao.findSousSeuil();

        assertTrue(alertes.stream().anyMatch(i -> i.getId() == 1L));
    }

    // Test 5 : Un ingrédient exactement au seuil n'est pas en alerte
    @Test
    void findIngredientsSousSeuilexactementAuSeuilpasEnAlerte() {
        Ingredient ing = ingredientDao.findById(1L);
        ingredientDao.updateStock(1L, ing.getSeuilAlerte());

        List<Ingredient> alertes = ingredientDao.findSousSeuil();

        assertFalse(alertes.stream().anyMatch(i -> i.getId() == 1L));
    }

    // Test 6 : Recevoir une commande fournisseur met bien à jour le stock
    @Test
    void recevoircommandeFournisseurmetsAJourLeStock() {
        double stockAvant = ingredientDao.findById(1L).getStockActuel();

        CreerCommandeFournisseurRequest request = new CreerCommandeFournisseurRequest();
        request.setFournisseurId(1L);
        CreerCommandeFournisseurRequest.LigneCommandeFournisseurDto ligne =
            new CreerCommandeFournisseurRequest.LigneCommandeFournisseurDto();
        ligne.setIngredientId(1L);
        ligne.setQuantite(100.0);
        ligne.setPrixUnitaire(0.05);
        request.setLignes(List.of(ligne));

        CommandeFournisseur commande = commandeFournisseurService.creerCommande(request);
        commandeFournisseurService.envoyer(commande.getId());
        commandeFournisseurService.recevoir(commande.getId());

        double stockApres = ingredientDao.findById(1L).getStockActuel();
        assertEquals(stockAvant + 100.0, stockApres, 0.001);
    }

    // Test 7 : Marquer servie une commande EN_ATTENTE -> IllegalStateException
    @Test
    void servircommandeEnAttenteleveException() {
        CreerCommandeClientRequest request = new CreerCommandeClientRequest();
        request.setClientId(2L);
        CreerCommandeClientRequest.LigneCommandeClientDto ligne =
            new CreerCommandeClientRequest.LigneCommandeClientDto();
        ligne.setPlatId(2L);
        ligne.setQuantite(1);
        request.setLignes(List.of(ligne));
        Long commandeId = commandeClientService.creerCommande(request);

        assertThrows(IllegalStateException.class,
            () -> commandeClientService.servir(commandeId));
    }

    // Test 8 : Passer en préparation une commande déjà EN_PREPARATION -> IllegalStateException
    @Test
    void preparercommandeDejaEnPreparationleveException() {
        // Remettre le stock pour que la première préparation réussisse
        ingredientDao.updateStock(1L, 500.0);
        ingredientDao.updateStock(2L, 24.0);
        ingredientDao.updateStock(3L, 800.0);
        ingredientDao.updateStock(4L, 600.0);
        ingredientDao.updateStock(5L, 400.0);
        ingredientDao.updateStock(6L, 300.0);

        CreerCommandeClientRequest request = new CreerCommandeClientRequest();
        request.setClientId(1L);
        CreerCommandeClientRequest.LigneCommandeClientDto ligne =
            new CreerCommandeClientRequest.LigneCommandeClientDto();
        ligne.setPlatId(2L); // Omelette aux lardons
        ligne.setQuantite(1);
        request.setLignes(List.of(ligne));
        Long commandeId = commandeClientService.creerCommande(request);

        commandeClientService.preparer(commandeId);

        assertThrows(IllegalStateException.class,
            () -> commandeClientService.preparer(commandeId));
    }
}
