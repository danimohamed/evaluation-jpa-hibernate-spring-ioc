package ma.projet.stock.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.stock.entity.Commande;
import ma.projet.stock.entity.LigneCommande;
import ma.projet.stock.entity.Produit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class LigneCommandeService {

    private final GenericDao dao;

    @Autowired
    public LigneCommandeService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public Commande creerCommandeAvecLignes(Date date, List<Produit> produits, List<Integer> quantites) {
        Commande commande = new Commande(date);
        for (int i = 0; i < produits.size(); i++) {
            commande.addLigne(produits.get(i), quantites.get(i));
        }
        dao.create(commande);
        return commande;
    }

    @Transactional
    public void create(LigneCommande ligne) {
        dao.create(ligne);
    }

    @Transactional(readOnly = true)
    public List<LigneCommande> findAll() {
        return dao.findAll(LigneCommande.class);
    }
}
