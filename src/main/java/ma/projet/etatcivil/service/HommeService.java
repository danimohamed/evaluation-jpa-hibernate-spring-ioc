package ma.projet.etatcivil.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.etatcivil.entity.Femme;
import ma.projet.etatcivil.entity.Homme;
import ma.projet.etatcivil.entity.Mariage;
import org.hibernate.Criteria;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class HommeService {

    private final GenericDao dao;

    @Autowired
    public HommeService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Homme homme) {
        dao.create(homme);
    }

    @Transactional(readOnly = true)
    public List<Homme> findAll() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Homme.findAllOrdered")
                .list();
    }

    @Transactional(readOnly = true)
    public Homme findById(Long id) {
        return dao.findById(Homme.class, id);
    }

    /** Epouses d'un homme mariees entre deux dates (requete nommee). */
    @Transactional(readOnly = true)
    public List<Femme> epousesEntreDeuxDates(int hommeId, Date debut, Date fin) {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Mariage.epousesEntreDeuxDates")
                .setParameter("hommeId", hommeId)
                .setParameter("debut", debut)
                .setParameter("fin", fin)
                .list();
    }

    /** Nombre de femmes mariees a un homme entre deux dates (requete nommee). */
    @Transactional(readOnly = true)
    public long nombreEpousesEntreDeuxDates(int hommeId, Date debut, Date fin) {
        return epousesEntreDeuxDates(hommeId, debut, fin).size();
    }

    /**
     * API Criteria : nombre d'hommes maries a AU MOINS quatre femmes dont le mariage
     * a demarre entre deux dates.
     */
    @Transactional(readOnly = true)
    public long nombreHommesMariesQuatreFemmesEntreDeuxDates(Date debut, Date fin) {
        return hommesAvecAuMoinsNMariages(debut, fin, 4).size();
    }

    /** Criteria : hommes avec au moins N mariages commencant entre deux dates. */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<Homme> hommesAvecAuMoinsNMariages(Date debut, Date fin, int n) {
        // Etape 1 : groupement Criteria -> une ligne par homme (count des mariages dans l'intervalle)
        List<Object[]> rows = dao.getSessionFactory().getCurrentSession().createCriteria(Mariage.class)
                .add(Restrictions.between("dateDebut", debut, fin))
                .setProjection(Projections.projectionList()
                        .add(Projections.groupProperty("homme"))
                        .add(Projections.rowCount(), "nb"))
                .list();

        // Etape 2 : filtrage en memoire sur le nombre (alias non filtrable dans le WHERE)
        List<Integer> ids = rows.stream()
                .filter(r -> ((Number) r[1]).longValue() >= n)
                .map(r -> ((Homme) r[0]).getId())
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }

        // Etape 3 : chargement des entites completes via Criteria
        return dao.getSessionFactory().getCurrentSession().createCriteria(Homme.class)
                .add(Restrictions.in("id", ids))
                .addOrder(org.hibernate.criterion.Order.asc("nom"))
                .list();
    }

    /** Tous les mariages d'un homme, avec toutes les details demandees. */
    @Transactional(readOnly = true)
    public void afficherMariages(Homme homme) {
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
        System.out.println("Nom : " + homme.getNomComplet());

        System.out.println("Mariages En Cours :");
        List<Mariage> enCours = dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Mariage.enCoursParHomme")
                .setParameter("hommeId", homme.getId())
                .list();
        int i = 1;
        for (Mariage m : enCours) {
            System.out.printf("   %d. Femme : %-22s Date Debut : %s    Nbr Enfants : %d%n",
                    i++, m.getFemme().getNomComplet(), fmt.format(m.getDateDebut()), nbEnfants(m));
        }

        System.out.println("Mariages echoues :");
        List<Mariage> echoues = dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Mariage.echouesParHomme")
                .setParameter("hommeId", homme.getId())
                .list();
        i = 1;
        for (Mariage m : echoues) {
            System.out.printf("   %d. Femme : %-22s Date Debut : %s    Date Fin : %s    Nbr Enfants : %d%n",
                    i++, m.getFemme().getNomComplet(), fmt.format(m.getDateDebut()),
                    fmt.format(m.getDateFin()), nbEnfants(m));
        }
    }

    private long nbEnfants(Mariage mariage) {
        Number n = (Number) dao.getSessionFactory().getCurrentSession()
                .createNativeQuery("SELECT COUNT(*) FROM enfant WHERE femme_id = :fid AND dateNaissance BETWEEN :d AND :f")
                .setParameter("fid", mariage.getFemme().getId())
                .setParameter("d", mariage.getDateDebut())
                .setParameter("f", mariage.getDateFin() != null ? mariage.getDateFin() : new Date(4102444800000L))
                .uniqueResult();
        return n == null ? 0 : n.longValue();
    }
}
