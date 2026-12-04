package ma.projet.stock.dao;

import ma.projet.stock.entity.Categorie;
import ma.projet.stock.entity.Commande;
import ma.projet.stock.entity.LigneCommande;
import ma.projet.stock.entity.Produit;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Generic DAO (lab requirement: one generic {@code IDao<T>} reused by every service).
 */
@Repository
public class GenericDao {

    private final SessionFactory sessionFactory;

    @Autowired
    public GenericDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public <T> void create(T entity) {
        sessionFactory.getCurrentSession().save(entity);
    }

    public <T> void update(T entity) {
        sessionFactory.getCurrentSession().update(entity);
    }

    public <T> void delete(T entity) {
        sessionFactory.getCurrentSession().delete(entity);
    }

    public <T> T findById(Class<T> type, Long id) {
        return sessionFactory.getCurrentSession().get(type, id);
    }

    public <T> List<T> findAll(Class<T> type) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM " + type.getSimpleName(), type)
                .list();
    }

    public void deleteAll(String... entityNames) {
        for (String name : entityNames) {
            sessionFactory.getCurrentSession().createQuery("DELETE FROM " + name).executeUpdate();
        }
    }
}
