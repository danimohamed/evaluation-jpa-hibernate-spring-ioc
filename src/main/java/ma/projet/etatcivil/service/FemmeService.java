package ma.projet.etatcivil.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.etatcivil.entity.Enfant;
import ma.projet.etatcivil.entity.Femme;
import ma.projet.etatcivil.entity.Mariage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class FemmeService {

    private final GenericDao dao;

    @Autowired
    public FemmeService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Femme femme) {
        dao.create(femme);
    }

    @Transactional
    public void addEnfant(Femme femme, Enfant enfant) {
        enfant = new Enfant(enfant.getNom(), enfant.getPrenom(), enfant.getDateNaissance(), femme);
        dao.create(enfant);
    }

    @Transactional(readOnly = true)
    public List<Femme> findAll() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Femme.findAllOrdered")
                .list();
    }

    @Transactional(readOnly = true)
    public Femme findById(Long id) {
        return dao.findById(Femme.class, id);
    }

    /** Femme la plus agee (premier resultat par date de naissance croissante). */
    @Transactional(readOnly = true)
    public Femme plusAgee() {
        List<Femme> result = dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Femme.plusAgee")
                .setMaxResults(1)
                .list();
        return result.isEmpty() ? null : result.get(0);
    }

    /** Requete native nommee : nombre d'enfants d'une femme nes entre deux dates. */
    @Transactional(readOnly = true)
    public long nombreEnfantsEntreDeuxDates(int femmeId, Date debut, Date fin) {
        Number result = (Number) dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Femme.nbEnfantsEntreDeuxDates")
                .setParameter("femmeId", femmeId)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .uniqueResult();
        return result == null ? 0 : result.longValue();
    }

    /** Requete nommee : femmes mariees au moins deux fois. */
    @Transactional(readOnly = true)
    public List<Femme> femmesMarieesAuMoinsDeuxFois() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Femme.marieesAuMoinsDeuxFois")
                .list();
    }

    /** Details complets des mariages d'une femme (femme, dates, nombre d'enfants pendant le mariage). */
    @Transactional(readOnly = true)
    public void afficherMariages(Femme femme) {
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
        System.out.println("Nom : " + femme.getNomComplet());
        System.out.println("Mariages :");
        int i = 1;
        for (Mariage m : femme.getMariages()) {
            long enfants = nombreEnfantsEntreDeuxDates(femme.getId(), m.getDateDebut(),
                    m.getDateFin() != null ? m.getDateFin() : new Date());
            System.out.printf("   %d. Homme : %-22s Date Debut : %s   %-18s Nbr Enfants : %d%n",
                    i++, m.getHomme().getNomComplet(), fmt.format(m.getDateDebut()),
                    m.getDateFin() == null ? "En cours" : "Date Fin : " + fmt.format(m.getDateFin()), enfants);
        }
    }
}
