package fr.epf.restaurant.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.FournisseurDao;
import fr.epf.restaurant.model.Fournisseur;
import fr.epf.restaurant.model.FournisseurIngredient;

@RestController
@RequestMapping("/api/fournisseurs")
public class FournisseurController {

    private final FournisseurDao fournisseurDao;

    public FournisseurController(FournisseurDao fournisseurDao) {
        this.fournisseurDao = fournisseurDao;
    }

    @GetMapping
    public List<Fournisseur> getFournisseurs() {
        return fournisseurDao.findAll();
    }

    @GetMapping("/{id}/catalogue")
    public List<FournisseurIngredient> getCatalogue(@PathVariable Long id) {
    return fournisseurDao.findCatalogueByFournisseurId(id);
    }
}
