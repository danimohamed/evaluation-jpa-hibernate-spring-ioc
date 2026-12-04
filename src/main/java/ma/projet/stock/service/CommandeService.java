package ma.projet.stock.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.stock.entity.Commande;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommandeService {

    private final GenericDao dao;

    @Autowired
    public CommandeService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Commande commande) {
        dao.create(commande);
    }

    @Transactional(readOnly = true)
    public List<Commande> findAll() {
        return dao.findAll(Commande.class);
    }

    @Transactional(readOnly = true)
    public Commande findById(Long id) {
        return dao.findById(Commande.class, id);
    }
}
