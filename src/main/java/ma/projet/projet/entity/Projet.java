package ma.projet.projet.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToMany;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "projet")
@NamedQueries({
        @NamedQuery(name = "Projet.findAllOrdered",
                query = "SELECT DISTINCT p FROM Projet p ORDER BY p.id"),
        @NamedQuery(name = "Projet.parNom",
                query = "SELECT p FROM Projet p WHERE p.nom = :nom")
})
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nom;

    @Temporal(TemporalType.DATE)
    private Date dateDebut;

    @ManyToMany(mappedBy = "projetsGerés")
    private List<Employe> employes = new ArrayList<>();

    public Projet() {
    }

    public Projet(String nom, Date dateDebut) {
        this.nom = nom;
        this.dateDebut = dateDebut;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Date getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(Date dateDebut) {
        this.dateDebut = dateDebut;
    }

    public List<Employe> getEmployes() {
        return employes;
    }

    @Override
    public String toString() {
        return nom;
    }
}
