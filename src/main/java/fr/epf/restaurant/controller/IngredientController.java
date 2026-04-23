package fr.epf.restaurant.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.dao.IngredientDao;
import fr.epf.restaurant.dto.RecommandationDto;
import fr.epf.restaurant.model.FournisseurIngredient;
import fr.epf.restaurant.model.Ingredient;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {
         private final IngredientDao ingredientDao;
         private final FournisseurDao fournisseurDao;

    public IngredientController(IngredientDao ingredientDao, FournisseurDao fournisseurDao) { // MODIFIÉ
        this.ingredientDao = ingredientDao;
        this.fournisseurDao = fournisseurDao;
    }

    @GetMapping
    public List<Ingredient> getIngredients() {
        return ingredientDao.findAll();
    }

    @GetMapping("/alertes")
    public List<Ingredient> getIngredientsSousAlerte() {
        return ingredientDao.findSousSeuil();
    }

    @GetMapping("/{id}/prix")
    public List<FournisseurIngredient> getPrixParFournisseur(@PathVariable Long id) {
        return fournisseurDao.findPrixByIngredientId(id);
    }

    @GetMapping("/{id}/recommandation")
public RecommandationDto getRecommandation(@PathVariable Long id) {
    Ingredient ingredient = ingredientDao.findById(id);
    FournisseurIngredient moinsCher = fournisseurDao.findMoinsCherPourIngredient(id);

    double quantite;
    if (ingredient.getSeuilAlerte() > ingredient.getStockActuel()) {
        quantite = 2 * (ingredient.getSeuilAlerte() - ingredient.getStockActuel());
    } else {
        quantite = ingredient.getSeuilAlerte();
    }

    return new RecommandationDto(
        moinsCher.getFournisseurId(),
        moinsCher.getFournisseurNom(),
        moinsCher.getPrixUnitaire(),
        quantite
    );
}


}
