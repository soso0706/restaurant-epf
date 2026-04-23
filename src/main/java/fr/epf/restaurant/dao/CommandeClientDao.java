package fr.epf.restaurant.dao;

import fr.epf.restaurant.exception.ResourceNotFoundException;
import fr.epf.restaurant.model.CommandeClient;
import fr.epf.restaurant.model.LigneCommandeClient;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

@Repository
public class CommandeClientDao {

    private final JdbcTemplate jdbcTemplate;
    private final ClientDao clientDao;
    private final PlatDao platDao;

public CommandeClientDao(JdbcTemplate jdbcTemplate, ClientDao clientDao, PlatDao platDao) {
    this.jdbcTemplate = jdbcTemplate;
    this.clientDao = clientDao;
    this.platDao = platDao;
}

    private final RowMapper<CommandeClient> rowMapper = (rs, rowNum) -> {
        CommandeClient commande = new CommandeClient();
        commande.setId(rs.getLong("id"));
        commande.setClientId(rs.getLong("client_id"));
        commande.setStatut(rs.getString("statut"));
        commande.setDateCommande(rs.getTimestamp("date_commande"));
        return commande;
    };

    public List<CommandeClient> findAll() {
    String sql = "SELECT * FROM COMMANDE_CLIENT";
    List<CommandeClient> commandes = jdbcTemplate.query(sql, rowMapper);
    for (CommandeClient commande : commandes) {
        List<LigneCommandeClient> lignes = findLignesByCommandeId(commande.getId());
        for (LigneCommandeClient ligne : lignes) {
            ligne.setPlat(platDao.findById(ligne.getPlatId()));
        }
        commande.setLignes(lignes);
        commande.setClient(clientDao.findById(commande.getClientId()));
    }
    return commandes;
}

    public List<LigneCommandeClient> findLignesByCommandeId(Long commandeId) {
    String sql = "SELECT * FROM LIGNE_COMMANDE_CLIENT WHERE commande_client_id = ?";
    return jdbcTemplate.query(sql, (rs, rowNum) -> {
        LigneCommandeClient ligne = new LigneCommandeClient();
        ligne.setId(rs.getLong("id"));
        ligne.setCommandeClientId(rs.getLong("commande_client_id"));
        ligne.setPlatId(rs.getLong("plat_id"));
        ligne.setQuantite(rs.getInt("quantite"));
        return ligne;
    }, commandeId);
}

public CommandeClient findById(Long id) {
    String sql = "SELECT * FROM COMMANDE_CLIENT WHERE id = ?";
    try {
        CommandeClient commande = jdbcTemplate.queryForObject(sql, rowMapper, id);
        List<LigneCommandeClient> lignes = findLignesByCommandeId(id);
        for (LigneCommandeClient ligne : lignes) {
            ligne.setPlat(platDao.findById(ligne.getPlatId()));
        }
        commande.setLignes(lignes);
        commande.setClient(clientDao.findById(commande.getClientId()));
        return commande;
    } catch (EmptyResultDataAccessException e) {
        throw new ResourceNotFoundException("Commande introuvable : " + id);
    }
}

    public List<CommandeClient> findByStatut(String statut) {
    String sql = "SELECT * FROM COMMANDE_CLIENT WHERE statut = ?";
    List<CommandeClient> commandes = jdbcTemplate.query(sql, rowMapper, statut);
    for (CommandeClient commande : commandes) {
        List<LigneCommandeClient> lignes = findLignesByCommandeId(commande.getId());
        for (LigneCommandeClient ligne : lignes) {
            ligne.setPlat(platDao.findById(ligne.getPlatId()));
        }
        commande.setLignes(lignes);
        commande.setClient(clientDao.findById(commande.getClientId()));
    }
    return commandes;
}

    public Long save(Long clientId) {

        String sql = "INSERT INTO COMMANDE_CLIENT (client_id) VALUES (?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, clientId);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    public void addLigne(Long commandeId, Long platId, int quantite) {

        String sql = """
            INSERT INTO LIGNE_COMMANDE_CLIENT
            (commande_client_id, plat_id, quantite)
            VALUES (?, ?, ?)
        """;

        jdbcTemplate.update(sql, commandeId, platId, quantite);
    }

    public void updateStatut(Long id, String statut) {
        String sql = "UPDATE COMMANDE_CLIENT SET statut = ? WHERE id = ?";
        jdbcTemplate.update(sql, statut, id);
    }

    public void delete(Long id) {
    String sqlLignes = "DELETE FROM LIGNE_COMMANDE_CLIENT WHERE commande_client_id = ?";
    jdbcTemplate.update(sqlLignes, id);
    String sql = "DELETE FROM COMMANDE_CLIENT WHERE id = ?";
    jdbcTemplate.update(sql, id);
}

}
