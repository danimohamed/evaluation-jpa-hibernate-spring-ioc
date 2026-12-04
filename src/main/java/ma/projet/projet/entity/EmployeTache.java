package ma.projet.projet.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

/**
 * Association Employe - Tache with the real execution dates of the work.
 */
@Entity
@Table(name = "employe_tache")
@NamedQueries({
        @NamedQuery(name = "EmployeTache.tachesParEmploye",
                query = "SELECT et FROM EmployeTache et WHERE et.employe.id = :employeId ORDER BY et.dateDebutReelle"),
        @NamedQuery(name = "EmployeTache.projetsParEmploye",
                query = "SELECT DISTINCT et.tache.projet FROM EmployeTache et WHERE et.employe.id = :employeId"),
        @NamedQuery(name = "EmployeTache.tachesRealiseesParProjet",
                query = "SELECT et FROM EmployeTache et WHERE et.tache.projet.id = :projetId "
                        + "AND et.dateFinReelle IS NOT NULL ORDER BY et.dateFinReelle"),
        @NamedQuery(name = "EmployeTache.tachesRealiseesEntreDeuxDates",
                query = "SELECT et FROM EmployeTache et WHERE et.dateFinReelle BETWEEN :debut AND :fin "
                        + "ORDER BY et.dateFinReelle")
})
public class EmployeTache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    private Employe employe;

    @ManyToOne
    private Tache tache;

    @Temporal(TemporalType.DATE)
    private Date dateDebutReelle;

    @Temporal(TemporalType.DATE)
    private Date dateFinReelle;

    public EmployeTache() {
    }

    public EmployeTache(Employe employe, Tache tache, Date debut, Date fin) {
        this.employe = employe;
        this.tache = tache;
        this.dateDebutReelle = debut;
        this.dateFinReelle = fin;
    }

    public int getId() {
        return id;
    }

    public Employe getEmploye() {
        return employe;
    }

    public Tache getTache() {
        return tache;
    }

    public Date getDateDebutReelle() {
        return dateDebutReelle;
    }

    public Date getDateFinReelle() {
        return dateFinReelle;
    }
}
