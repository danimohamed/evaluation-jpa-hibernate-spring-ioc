package ma.projet.stock.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

/**
 * Named queries required by exercise 1:
 * <ul>
 *     <li>{@code Produit.superieursA100} : products whose price is greater than 100 DH</li>
 *     <li>{@code Produit.parCategorie} : products grouped by category label</li>
 * </ul>
 */
@Entity
@Table(name = "produit")
@NamedQueries({
        @NamedQuery(name = "Produit.superieursA100",
                query = "SELECT p FROM Produit p WHERE p.prix > 100 ORDER BY p.prix DESC"),
        @NamedQuery(name = "Produit.parCategorie",
                query = "SELECT p FROM Produit p WHERE p.categorie.libelle = :libelle ORDER BY p.reference"),
        @NamedQuery(name = "Produit.findParReference",
                query = "SELECT p FROM Produit p WHERE p.reference = :reference")
})
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String reference;

    private double prix;

    @ManyToOne
    private Categorie categorie;

    public Produit() {
    }

    public Produit(String reference, double prix, Categorie categorie) {
        this.reference = reference;
        this.prix = prix;
        this.categorie = categorie;
    }

    public int getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-8.2f DH  (categorie: %s)", reference, prix,
                categorie != null ? categorie.getLibelle() : "-");
    }
}
