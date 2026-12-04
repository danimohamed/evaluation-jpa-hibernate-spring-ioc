package ma.projet.stock.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categorie")
@NamedQueries({
        @NamedQuery(name = "Categorie.findAllOrdered",
                query = "SELECT c FROM Categorie c ORDER BY c.libelle"),
        @NamedQuery(name = "Categorie.nbProduits",
                query = "SELECT c.libelle, COUNT(p) FROM Categorie c LEFT JOIN c.produits p GROUP BY c.libelle")
})
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String libelle;

    @OneToMany(mappedBy = "categorie")
    private List<Produit> produits = new ArrayList<>();

    public Categorie() {
    }

    public Categorie(String libelle) {
        this.libelle = libelle;
    }

    public int getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public List<Produit> getProduits() {
        return produits;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
