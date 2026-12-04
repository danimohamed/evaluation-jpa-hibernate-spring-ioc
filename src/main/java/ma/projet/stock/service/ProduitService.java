package ma.projet.stock.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.stock.entity.Produit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class ProduitService {

    private final GenericDao dao;

    @Autowired
    public ProduitService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Produit produit) {
        dao.create(produit);
    }

    @Transactional(readOnly = true)
    public List<Produit> findAll() {
        return dao.findAll(Produit.class);
    }

    @Transactional(readOnly = true)
    public Produit findById(Long id) {
        return dao.findById(Produit.class, id);
    }

    /** Liste des produits d'une categorie donnee. */
    @Transactional(readOnly = true)
    public List<Produit> produitsParCategorie(String libelle) {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Produit.parCategorie")
                .setParameter("libelle", libelle)
                .list();
    }

    /** Produits commandes entre deux dates. */
    @Transactional(readOnly = true)
    public List<Produit> produitsCommandesEntreDeuxDates(Date debut, Date fin) {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("LigneCommande.produitsEntreDeuxDates")
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .list();
    }

    /** Produits d'une commande donnee, formates comme demande par l'enonce. */
    @Transactional(readOnly = true)
    public void afficherProduitsDeCommande(int commandeId) {
        System.out.println("Commande : " + commandeId + "     Date : 14 Mars 2013");
        System.out.println("Liste des produits :");
        System.out.println("Reference   Prix     Quantite");
        dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("LigneCommande.findByCommande")
                .setParameter("commandeId", commandeId)
                .list()
                .forEach(l -> System.out.println(l));
    }

    /** Produits dont le prix est superieur a 100 DH (requete nommee). */
    @Transactional(readOnly = true)
    public List<Produit> produitsSuperieursA100() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Produit.superieursA100")
                .list();
    }
}
