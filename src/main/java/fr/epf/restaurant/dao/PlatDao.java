package fr.epf.restaurant.dao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.Ingredient;
import fr.epf.restaurant.model.Plat;
import fr.epf.restaurant.model.PlatIngredient;

@Repository
public class PlatDao {
        private final JdbcTemplate jdbcTemplate;

    public PlatDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Plat> rowMapper = (rs, rowNum) -> {
        Plat plat = new Plat();
        plat.setId(rs.getLong("id"));
        plat.setNom(rs.getString("nom"));
        plat.setDescription(rs.getString("description"));
        plat.setPrix(rs.getDouble("prix"));
        return plat;
    };

    // Récupère tous les plats
    public List<Plat> findAll() {
    String sql = "SELECT * FROM PLAT";
    List<Plat> plats = jdbcTemplate.query(sql, rowMapper);
    for (Plat plat : plats) {
        plat.setIngredients(findIngredientsByPlatId(plat.getId()));
    }
    return plats;
}

    // Récupère un plat par id
    public Plat findById(Long id) {
    String sql = "SELECT * FROM PLAT WHERE id = ?";
    Plat plat = jdbcTemplate.queryForObject(sql, rowMapper, id);
    plat.setIngredients(findIngredientsByPlatId(id));
    return plat;
}

    // Insère un nouveau plat
    public void save(Plat plat) {
        String sql = "INSERT INTO PLAT (nom, description, prix) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql,
                plat.getNom(),
                plat.getDescription(),
                plat.getPrix()
        );
    }

    public List<PlatIngredient> findIngredientsByPlatId(Long platId) {
    String sql = """
            SELECT pi.quantite_requise,
                   i.id    AS ingredient_id,
                   i.nom   AS ingredient_nom,
                   i.unite AS ingredient_unite,
                   i.stock_actuel,
                   i.seuil_alerte
            FROM PLAT_INGREDIENT pi
            JOIN INGREDIENT i ON i.id = pi.ingredient_id
            WHERE pi.plat_id = ?
            """;
    return jdbcTemplate.query(sql, (rs, rowNum) -> {
        PlatIngredient pi = new PlatIngredient();
        Ingredient i = new Ingredient();
        i.setId(rs.getLong("ingredient_id"));
        i.setNom(rs.getString("ingredient_nom"));
        i.setUnite(rs.getString("ingredient_unite"));
        i.setStockActuel(rs.getDouble("stock_actuel"));
        i.setSeuilAlerte(rs.getDouble("seuil_alerte"));
        pi.setQuantite(rs.getDouble("quantite_requise"));
        pi.setIngredient(i);
        return pi;
    }, platId);
}

public Plat findByIdWithIngredients(Long id) {
    Plat plat = findById(id);
    plat.setIngredients(findIngredientsByPlatId(id));
    return plat;
}
}
