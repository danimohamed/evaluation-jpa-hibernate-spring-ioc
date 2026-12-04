package ma.projet.projet.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.projet.entity.Employe;
import ma.projet.projet.entity.EmployeTache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeService {

    private final GenericDao dao;

    @Autowired
    public EmployeService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Employe employe) {
        dao.create(employe);
    }

    @Transactional
    public void update(Employe employe) {
        dao.update(employe);
    }

    @Transactional(readOnly = true)
    public List<Employe> findAll() {
        return dao.findAll(Employe.class);
    }

    @Transactional(readOnly = true)
    public Employe findById(Long id) {
        return dao.findById(Employe.class, id);
    }

    /** Taches realisees par un employe (avec les dates reelles). */
    @Transactional(readOnly = true)
    public List<EmployeTache> tachesRealiseesParEmploye(int employeId) {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("EmployeTache.tachesParEmploye")
                .setParameter("employeId", employeId)
                .list();
    }

    /** Projets geres par un employe. */
    @Transactional(readOnly = true)
    public List<Object> projetsGeresParEmploye(int employeId) {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("EmployeTache.projetsParEmploye")
                .setParameter("employeId", employeId)
                .list();
    }
}
