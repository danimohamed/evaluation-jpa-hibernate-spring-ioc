package ma.projet.projet.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.projet.entity.Tache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class TacheService {

    private final GenericDao dao;

    @Autowired
    public TacheService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Tache tache) {
        dao.create(tache);
    }

    @Transactional(readOnly = true)
    public List<Tache> findAll() {
        return dao.findAll(Tache.class);
    }

    /** Taches dont le prix est superieur a 1000 DH (requete nommee). */
    @Transactional(readOnly = true)
    public List<Tache> tachesSuperieuresA1000() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Tache.prixSuperieurA1000")
                .list();
    }

    /** Taches realisees entre deux dates (dates reelles portees par l'affectation employe/tache). */
    @Transactional(readOnly = true)
    public List<ma.projet.projet.entity.EmployeTache> tachesRealiseesEntreDeuxDates(Date debut, Date fin) {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("EmployeTache.tachesRealiseesEntreDeuxDates")
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .list();
    }
}
