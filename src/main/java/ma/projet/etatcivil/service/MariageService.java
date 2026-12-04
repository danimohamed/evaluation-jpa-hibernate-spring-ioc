package ma.projet.etatcivil.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.etatcivil.entity.Femme;
import ma.projet.etatcivil.entity.Homme;
import ma.projet.etatcivil.entity.Mariage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class MariageService {

    private final GenericDao dao;

    @Autowired
    public MariageService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Mariage mariage) {
        dao.create(mariage);
    }

    @Transactional
    public void marier(Homme homme, Femme femme, Date debut, Date fin) {
        dao.create(new Mariage(homme, femme, debut, fin));
    }

    @Transactional(readOnly = true)
    public List<Mariage> findAll() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Mariage.findAll")
                .list();
    }
}
