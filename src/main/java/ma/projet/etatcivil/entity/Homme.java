package ma.projet.etatcivil.entity;

import javax.persistence.Entity;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "homme")
@NamedQueries({
        @NamedQuery(name = "Homme.findAllOrdered",
                query = "SELECT h FROM Homme h ORDER BY h.nom, h.prenom"),
        @NamedQuery(name = "Homme.mariesQuatreFemmes",
                query = "SELECT m.homme FROM Mariage m GROUP BY m.homme HAVING COUNT(m) >= 4")
})
public class Homme extends Personne {

    @OneToMany(mappedBy = "homme")
    private List<Mariage> mariages = new ArrayList<>();

    public Homme() {
    }

    public Homme(String nom, String prenom, java.util.Date dateNaissance) {
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
    }

    public List<Mariage> getMariages() {
        return mariages;
    }
}
