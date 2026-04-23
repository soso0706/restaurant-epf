package fr.epf.restaurant.dao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.Ingredient;

@Repository
public class IngredientDao {
     private final JdbcTemplate jdbcTemplate;

    public IngredientDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Ingredient> rowMapper = (rs, rowNum) -> {
        Ingredient ingredient = new Ingredient();
        ingredient.setId(rs.getLong("id"));
        ingredient.setNom(rs.getString("nom"));
        ingredient.setUnite(rs.getString("unite"));
        ingredient.setStockActuel(rs.getDouble("stock_actuel"));
        ingredient.setSeuilAlerte(rs.getDouble("seuil_alerte"));
        return ingredient;
    };

    // Récupère tous les ingrédients
    public List<Ingredient> findAll() {
        String sql = "SELECT * FROM INGREDIENT";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // Récupère un ingrédient par id
    public Ingredient findById(Long id) {
        String sql = "SELECT * FROM INGREDIENT WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    // Met à jour le stock actuel d’un ingrédient
    public void updateStock(Long id, double nouveauStock) {
        String sql = "UPDATE INGREDIENT SET stock_actuel = ? WHERE id = ?";
        jdbcTemplate.update(sql, nouveauStock, id);
    }

    // Récupère les ingrédients avec un stock strictement inférieur au seuil d'alerte
    public List<Ingredient> findSousSeuil() {
        String sql = "SELECT * FROM INGREDIENT WHERE stock_actuel < seuil_alerte";
        return jdbcTemplate.query(sql, rowMapper);
    }
}
