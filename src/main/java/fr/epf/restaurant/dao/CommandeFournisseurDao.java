package fr.epf.restaurant.dao;

import fr.epf.restaurant.model.CommandeFournisseur;
import fr.epf.restaurant.model.LigneCommandeFournisseur;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class CommandeFournisseurDao {

    private final JdbcTemplate jdbcTemplate;
    private final FournisseurDao fournisseurDao;
private final IngredientDao ingredientDao;

public CommandeFournisseurDao(JdbcTemplate jdbcTemplate, FournisseurDao fournisseurDao, IngredientDao ingredientDao) {
    this.jdbcTemplate = jdbcTemplate;
    this.fournisseurDao = fournisseurDao;
    this.ingredientDao = ingredientDao;
}


    private final RowMapper<CommandeFournisseur> rowMapper = (rs, rowNum) -> {
        CommandeFournisseur commande = new CommandeFournisseur();
        commande.setId(rs.getLong("id"));
        commande.setFournisseurId(rs.getLong("fournisseur_id"));
        commande.setStatut(rs.getString("statut"));
        commande.setDateCommande(rs.getTimestamp("date_commande"));
        return commande;
    };

    public CommandeFournisseur findById(Long id) {
    String sql = "SELECT * FROM COMMANDE_FOURNISSEUR WHERE id = ?";
    CommandeFournisseur commande = jdbcTemplate.queryForObject(sql, rowMapper, id);
    commande.setFournisseur(fournisseurDao.findById(commande.getFournisseurId()));
    commande.setLignes(findLignesByCommandeId(id));
    return commande;
}

public List<LigneCommandeFournisseur> findLignesByCommandeId(Long commandeId) {
    String sql = "SELECT * FROM LIGNE_COMMANDE_FOURNISSEUR WHERE commande_fournisseur_id = ?";
    return jdbcTemplate.query(sql, (rs, rowNum) -> {
        LigneCommandeFournisseur ligne = new LigneCommandeFournisseur();
        ligne.setId(rs.getLong("id"));
        ligne.setCommandeFournisseurId(rs.getLong("commande_fournisseur_id"));
        ligne.setIngredientId(rs.getLong("ingredient_id"));
        ligne.setQuantiteCommandee(rs.getDouble("quantite_commandee"));
        ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        ligne.setIngredient(ingredientDao.findById(ligne.getIngredientId()));
        return ligne;
    }, commandeId);
}


    public List<CommandeFournisseur> findAll() {
    String sql = "SELECT * FROM COMMANDE_FOURNISSEUR";
    List<CommandeFournisseur> commandes = jdbcTemplate.query(sql, rowMapper);
    for (CommandeFournisseur commande : commandes) {
        List<LigneCommandeFournisseur> lignes = findLignesByCommandeId(commande.getId());
        for (LigneCommandeFournisseur ligne : lignes) {
            ligne.setIngredient(ingredientDao.findById(ligne.getIngredientId()));
        }
        commande.setLignes(lignes);
        commande.setFournisseur(fournisseurDao.findById(commande.getFournisseurId()));
    }
    return commandes;
}


    public Long save(Long fournisseurId) {
    String sql = "INSERT INTO COMMANDE_FOURNISSEUR (fournisseur_id) VALUES (?)";
    KeyHolder keyHolder = new GeneratedKeyHolder();
    jdbcTemplate.update(connection -> {
        PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
        ps.setLong(1, fournisseurId);
        return ps;
    }, keyHolder);
    return keyHolder.getKey().longValue();
}

    public void addLigne(Long commandeId, Long ingredientId, double quantite, double prixUnitaire) {

        String sql = """
            INSERT INTO LIGNE_COMMANDE_FOURNISSEUR
            (commande_fournisseur_id, ingredient_id, quantite_commandee, prix_unitaire)
            VALUES (?, ?, ?, ?)
        """;

        jdbcTemplate.update(sql, commandeId, ingredientId, quantite, prixUnitaire);
    }

    public void updateStatut(Long id, String statut) {
        String sql = "UPDATE COMMANDE_FOURNISSEUR SET statut = ? WHERE id = ?";
        jdbcTemplate.update(sql, statut, id);
    }

    public void delete(Long id) {
    String sqlLignes = "DELETE FROM LIGNE_COMMANDE_FOURNISSEUR WHERE commande_fournisseur_id = ?";
    jdbcTemplate.update(sqlLignes, id);
    String sql = "DELETE FROM COMMANDE_FOURNISSEUR WHERE id = ?";
    jdbcTemplate.update(sql, id);
}
}
