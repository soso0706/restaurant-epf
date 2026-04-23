package fr.epf.restaurant.service;

import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.LigneCommandeClient;
import fr.epf.restaurant.model.PlatIngredient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {

    private final IngredientDao ingredientDao;
    private final PlatDao platDao;

    public StockService(IngredientDao ingredientDao, PlatDao platDao) {
        this.ingredientDao = ingredientDao;
        this.platDao = platDao;
    }

    public void consommerStock(List<LigneCommandeClient> lignes) {
        // 1. Vérifier que le stock est suffisant pour toutes les lignes
        for (LigneCommandeClient ligne : lignes) {
            List<PlatIngredient> ingredients = platDao.findIngredientsByPlatId(ligne.getPlatId());
            for (PlatIngredient pi : ingredients) {
                double quantiteNecessaire = pi.getQuantiteRequise() * ligne.getQuantite();
                if (pi.getIngredient().getStockActuel() < quantiteNecessaire) {
                    throw new StockInsuffisantException(
                        "Stock insuffisant pour l'ingrédient : " + pi.getIngredient().getNom()
                    );
                }
            }
        }

        for (LigneCommandeClient ligne : lignes) {
            List<PlatIngredient> ingredients = platDao.findIngredientsByPlatId(ligne.getPlatId());
            for (PlatIngredient pi : ingredients) {
                double quantiteNecessaire = pi.getQuantiteRequise() * ligne.getQuantite();
                double nouveauStock = pi.getIngredient().getStockActuel() - quantiteNecessaire;
                ingredientDao.updateStock(pi.getIngredient().getId(), nouveauStock);
            }
        }
    }
}
