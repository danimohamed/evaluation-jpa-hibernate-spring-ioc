package ma.projet.etatcivil.entity;

import javax.persistence.Entity;
import javax.persistence.NamedNativeQueries;
import javax.persistence.NamedNativeQuery;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * Exercise 3 requirements implemented as named queries:
 * <ul>
 *     <li>{@code Femme.nbEnfantsEntreDeuxDates} — <b>native</b> named query: number of children
 *     of a woman born between two dates;</li>
 *     <li>{@code Femme.marieesAuMoinsDeuxFois} — named query: women married at least twice.</li>
 * </ul>
 */
@Entity
@Table(name = "femme")
@NamedQueries({
        @NamedQuery(name = "Femme.findAllOrdered",
                query = "SELECT f FROM Femme f ORDER BY f.nom, f.prenom"),
        @NamedQuery(name = "Femme.plusAgee",
                query = "SELECT f FROM Femme f ORDER BY f.dateNaissance ASC"),
        @NamedQuery(name = "Femme.marieesAuMoinsDeuxFois",
                query = "SELECT m.femme FROM Mariage m GROUP BY m.femme HAVING COUNT(m) >= 2")
})
@NamedNativeQueries({
        @NamedNativeQuery(name = "Femme.nbEnfantsEntreDeuxDates",
                query = "SELECT COUNT(*) FROM enfant WHERE femme_id = :femmeId "
                        + "AND dateNaissance BETWEEN :debut AND :fin")
})
public class Femme extends Personne {

    @OneToMany(mappedBy = "femme")
    private List<Mariage> mariages = new ArrayList<>();

    @OneToMany(mappedBy = "femme")
    private List<Enfant> enfants = new ArrayList<>();

    public Femme() {
    }

    public Femme(String nom, String prenom, java.util.Date dateNaissance) {
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
    }

    public List<Mariage> getMariages() {
        return mariages;
    }

    public List<Enfant> getEnfants() {
        return enfants;
    }
}
