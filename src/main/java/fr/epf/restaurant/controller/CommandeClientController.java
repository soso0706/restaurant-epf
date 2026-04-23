package fr.epf.restaurant.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.epf.restaurant.dao.CommandeClientDao;
import fr.epf.restaurant.dto.CreerCommandeClientRequest;
import fr.epf.restaurant.dto.PreparationResultDto;
import fr.epf.restaurant.exception.StockInsuffisantException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.service.CommandeClientService;

@RestController
@RequestMapping("/api/commandes/client")
public class CommandeClientController {
    private final CommandeClientDao commandeClientDao;
    private final CommandeClientService commandeClientService;

    public CommandeClientController(CommandeClientDao commandeClientDao, CommandeClientService commandeClientService) {
        this.commandeClientDao = commandeClientDao;
        this.commandeClientService = commandeClientService;
    }

    @GetMapping
    public List<CommandeClient> getCommandesClients(@RequestParam(required = false) String statut) {
        if (statut != null) {
            return commandeClientDao.findByStatut(statut);
        }
        return commandeClientDao.findAll();
    }

    @GetMapping("/{id}")
    public CommandeClient getCommandeById(@PathVariable Long id) {
        return commandeClientDao.findById(id);
    }

    @PostMapping
    public ResponseEntity<CommandeClient> creerCommande(@RequestBody CreerCommandeClientRequest request) {
    CommandeClient commande = commandeClientService.creerEtRetourner(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(commande);
    }

    @PutMapping("/{id}/preparer")
public ResponseEntity<?> preparer(@PathVariable Long id) {
    try {
        PreparationResultDto result = commandeClientService.preparer(id);
        return ResponseEntity.ok(result);
    } catch (StockInsuffisantException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of("status", 422, "message", e.getMessage()));
    }
}

    @PutMapping("/{id}/servir")
public ResponseEntity<?> servir(@PathVariable Long id) {
    try {
        CommandeClient commande = commandeClientService.servir(id);
        return ResponseEntity.ok(commande);
    } catch (IllegalStateException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("status", 400, "message", e.getMessage()));
    }
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> supprimerCommande(@PathVariable Long id) {
    commandeClientDao.delete(id);
    return ResponseEntity.noContent().build();
}

}
