package ma.projet.stock.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.stock.entity.Categorie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategorieService {

    private final GenericDao dao;

    @Autowired
    public CategorieService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Categorie categorie) {
        dao.create(categorie);
    }

    @Transactional(readOnly = true)
    public List<Categorie> findAll() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Categorie.findAllOrdered")
                .list();
    }

    /** Nombre de produits par categorie (requete nommee avec GROUP BY). */
    @Transactional(readOnly = true)
    public List<Object[]> nombreProduitsParCategorie() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Categorie.nbProduits")
                .list();
    }
}
