package ma.projet.etatcivil.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "mariage")
@NamedQueries({
        @NamedQuery(name = "Mariage.enCoursParHomme",
                query = "SELECT m FROM Mariage m WHERE m.homme.id = :hommeId AND m.dateFin IS NULL ORDER BY m.dateDebut"),
        @NamedQuery(name = "Mariage.echouesParHomme",
                query = "SELECT m FROM Mariage m WHERE m.homme.id = :hommeId AND m.dateFin IS NOT NULL ORDER BY m.dateDebut"),
        @NamedQuery(name = "Mariage.epousesEntreDeuxDates",
                query = "SELECT m.femme FROM Mariage m WHERE m.homme.id = :hommeId AND m.dateDebut BETWEEN :debut AND :fin ORDER BY m.dateDebut"),
        @NamedQuery(name = "Mariage.femmesMarieesAuMoinsDeuxFois",
                query = "SELECT m.femme FROM Mariage m GROUP BY m.femme HAVING COUNT(m) >= 2"),
        @NamedQuery(name = "Mariage.findAll",
                query = "SELECT m FROM Mariage m ORDER BY m.dateDebut")
})
public class Mariage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Temporal(TemporalType.DATE)
    private Date dateDebut;

    @Temporal(TemporalType.DATE)
    private Date dateFin;

    @ManyToOne
    @JoinColumn(name = "homme_id", nullable = false)
    private Homme homme;

    @ManyToOne
    @JoinColumn(name = "femme_id", nullable = false)
    private Femme femme;

    public Mariage() {
    }

    public Mariage(Homme homme, Femme femme, Date dateDebut, Date dateFin) {
        this.homme = homme;
        this.femme = femme;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public int getId() {
        return id;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public Date getDateFin() {
        return dateFin;
    }

    public Homme getHomme() {
        return homme;
    }

    public Femme getFemme() {
        return femme;
    }

    public boolean isEnCours() {
        return dateFin == null;
    }

    @Override
    public String toString() {
        return "Mariage{" + homme.getNomComplet() + " - " + femme.getNomComplet()
                + ", " + dateDebut + " -> " + (dateFin == null ? "en cours" : dateFin) + "}";
    }
}
