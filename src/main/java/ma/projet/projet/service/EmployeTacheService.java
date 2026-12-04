package ma.projet.projet.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.projet.entity.EmployeTache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeTacheService {

    private final GenericDao dao;

    @Autowired
    public EmployeTacheService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(EmployeTache employeTache) {
        dao.create(employeTache);
    }

    @Transactional(readOnly = true)
    public List<EmployeTache> findAll() {
        return dao.findAll(EmployeTache.class);
    }
}
