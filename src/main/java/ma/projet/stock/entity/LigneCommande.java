package ma.projet.stock.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

@Entity
@Table(name = "ligne_commande")
@NamedQueries({
        @NamedQuery(name = "LigneCommande.findByCommande",
                query = "SELECT l FROM LigneCommande l WHERE l.commande.id = :commandeId ORDER BY l.produit.reference"),
        @NamedQuery(name = "LigneCommande.produitsEntreDeuxDates",
                query = "SELECT DISTINCT l.produit FROM LigneCommande l WHERE l.commande.date BETWEEN :debut AND :fin ORDER BY l.produit.reference")
})
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @ManyToOne
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    private int quantite;

    public LigneCommande() {
    }

    public LigneCommande(Commande commande, Produit produit, int quantite) {
        this.commande = commande;
        this.produit = produit;
        this.quantite = quantite;
    }

    public int getId() {
        return id;
    }

    public Commande getCommande() {
        return commande;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantite() {
        return quantite;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-8.2f DH  %d", produit.getReference(), produit.getPrix(), quantite);
    }
}
