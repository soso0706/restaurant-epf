package fr.epf.restaurant.dao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import fr.epf.restaurant.model.Fournisseur;
import fr.epf.restaurant.model.FournisseurIngredient;

@Repository
public class FournisseurDao {
        private final JdbcTemplate jdbcTemplate;

    public FournisseurDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Fournisseur> rowMapper = (rs, rowNum) -> {
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setId(rs.getLong("id"));
        fournisseur.setNom(rs.getString("nom"));
        fournisseur.setContact(rs.getString("contact"));
        fournisseur.setEmail(rs.getString("email"));
        return fournisseur;
    };

    // Récupère tous les fournisseurs
    public List<Fournisseur> findAll() {
        String sql = "SELECT * FROM FOURNISSEUR";
        return jdbcTemplate.query(sql, rowMapper);
    }

    // Récupère un fournisseur par id
    public Fournisseur findById(Long id) {
        String sql = "SELECT * FROM FOURNISSEUR WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    // Insère un nouveau fournisseur
    public void save(Fournisseur fournisseur) {
        String sql = "INSERT INTO FOURNISSEUR (nom, contact, email) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql,
                fournisseur.getNom(),
                fournisseur.getContact(),
                fournisseur.getEmail()
        );
    }

    // RowMapper pour le catalogue
private final RowMapper<FournisseurIngredient> catalogueRowMapper = (rs, rowNum) -> {
    FournisseurIngredient fi = new FournisseurIngredient();
    fi.setIngredientId(rs.getLong("ingredient_id"));
    fi.setIngredientNom(rs.getString("ingredient_nom"));
    fi.setIngredientUnite(rs.getString("ingredient_unite"));
    fi.setPrixUnitaire(rs.getDouble("prix_unitaire"));
    return fi;
};

public List<FournisseurIngredient> findCatalogueByFournisseurId(Long fournisseurId) {
    String sql = """
        SELECT fi.ingredient_id,
               i.nom    AS ingredient_nom,
               i.unite  AS ingredient_unite,
               fi.prix_unitaire
        FROM FOURNISSEUR_INGREDIENT fi
        JOIN INGREDIENT i ON i.id = fi.ingredient_id
        WHERE fi.fournisseur_id = ?
        """;
    return jdbcTemplate.query(sql, catalogueRowMapper, fournisseurId);
}

public List<FournisseurIngredient> findPrixByIngredientId(Long ingredientId) {
    String sql = """
        SELECT fi.fournisseur_id,
               f.nom AS fournisseur_nom,
               fi.prix_unitaire
        FROM FOURNISSEUR_INGREDIENT fi
        JOIN FOURNISSEUR f ON f.id = fi.fournisseur_id
        WHERE fi.ingredient_id = ?
        ORDER BY fi.prix_unitaire ASC
    """;
    return jdbcTemplate.query(sql, (rs, rowNum) -> {
        FournisseurIngredient fi = new FournisseurIngredient();
        fi.setFournisseurId(rs.getLong("fournisseur_id"));
        fi.setFournisseurNom(rs.getString("fournisseur_nom"));
        fi.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        return fi;
    }, ingredientId);
}

public FournisseurIngredient findMoinsCherPourIngredient(Long ingredientId) {
    String sql = """
        SELECT fi.fournisseur_id,
               f.nom AS fournisseur_nom,
               fi.prix_unitaire
        FROM FOURNISSEUR_INGREDIENT fi
        JOIN FOURNISSEUR f ON f.id = fi.fournisseur_id
        WHERE fi.ingredient_id = ?
        ORDER BY fi.prix_unitaire ASC
        LIMIT 1
    """;
    return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
        FournisseurIngredient fi = new FournisseurIngredient();
        fi.setFournisseurId(rs.getLong("fournisseur_id"));
        fi.setFournisseurNom(rs.getString("fournisseur_nom"));
        fi.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        return fi;
    }, ingredientId);
}


}
