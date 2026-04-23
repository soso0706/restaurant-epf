package fr.epf.restaurant.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.PlatDao;
import fr.epf.restaurant.model.Plat;

@RestController
@RequestMapping("/api/plats")
public class PlatController {
    private final PlatDao platDao;

    public PlatController(PlatDao platDao) {
        this.platDao = platDao;
    }

    @GetMapping
    public List<Plat> getPlats() {
        return platDao.findAll();
    }

    @GetMapping("/{id}")
    public Plat getPlatById(@PathVariable Long id) {
    return platDao.findByIdWithIngredients(id);
    }
}
