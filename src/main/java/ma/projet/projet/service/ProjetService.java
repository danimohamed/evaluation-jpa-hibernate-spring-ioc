package ma.projet.projet.service;

import ma.projet.stock.dao.GenericDao;
import ma.projet.projet.entity.EmployeTache;
import ma.projet.projet.entity.Projet;
import ma.projet.projet.entity.Tache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.List;

@Service
public class ProjetService {

    private final GenericDao dao;

    @Autowired
    public ProjetService(GenericDao dao) {
        this.dao = dao;
    }

    @Transactional
    public void create(Projet projet) {
        dao.create(projet);
    }

    @Transactional(readOnly = true)
    public List<Projet> findAll() {
        return dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Projet.findAllOrdered")
                .list();
    }

    @Transactional(readOnly = true)
    public Projet findById(Long id) {
        return dao.findById(Projet.class, id);
    }

    /** Taches planifiees d'un projet, avec leur employe quand il est affecte. */
    @Transactional(readOnly = true)
    public void afficherTachesPlanifiees(int projetId) {
        Projet projet = dao.getSessionFactory().getCurrentSession().get(Projet.class, projetId);
        if (projet == null) {
            System.out.println("Projet introuvable");
            return;
        }
        System.out.println("Taches planifiees du projet : " + projet.getNom());
        dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("Tache.planifieesPourProjet")
                .setParameter("projetId", projetId)
                .list()
                .forEach(t -> {
                    Tache tache = (Tache) t;
                    System.out.printf("   %-15s prix=%-9.2f prevue: %s -> %s%n", tache.getNom(), tache.getPrix(),
                            fmt(tache.getDateDebutPrevue()), fmt(tache.getDateFinPrevue()));
                });
    }

    /** Taches realisees d'un projet, avec les dates reelles. */
    @Transactional(readOnly = true)
    public void afficherTachesRealisees(int projetId) {
        Projet projet = dao.getSessionFactory().getCurrentSession().get(Projet.class, projetId);
        if (projet == null) {
            System.out.println("Projet introuvable");
            return;
        }
        SimpleDateFormat shortFmt = new SimpleDateFormat("dd/MM/yyyy");
        System.out.println("Projet : " + projet.getId() + "      Nom : " + projet.getNom()
                + "     Date debut : " + fmt(projet.getDateDebut()));
        System.out.println("Liste des taches:");
        System.out.printf("   %-4s %-16s %-14s %-14s %s%n", "Id", "Nom", "Date Debut", "Date Fin", "Employe");
        List<EmployeTache> realised = dao.getSessionFactory().getCurrentSession()
                .getNamedQuery("EmployeTache.tachesRealiseesParProjet")
                .setParameter("projetId", projetId)
                .list();
        for (EmployeTache et : realised) {
            System.out.printf("   %-4d %-16s %-14s %-14s %s%n",
                    et.getTache().getId(), et.getTache().getNom(),
                    shortFmt.format(et.getDateDebutReelle()),
                    shortFmt.format(et.getDateFinReelle()),
                    et.getEmploye() != null ? et.getEmploye().getNomComplet() : "-");
        }
    }

    /** Cout global du projet : somme des prix des taches. */
    @Transactional(readOnly = true)
    public double coutGlobal(int projetId) {
        Double total = (Double) dao.getSessionFactory().getCurrentSession()
                .createQuery("SELECT COALESCE(SUM(t.prix), 0) FROM Tache t WHERE t.projet.id = :id", Double.class)
                .setParameter("id", projetId)
                .uniqueResult();
        return total == null ? 0 : total;
    }

    private static String fmt(java.util.Date d) {
        return d == null ? "-" : new SimpleDateFormat("dd MMMM yyyy", java.util.Locale.FRENCH).format(d);
    }
}
