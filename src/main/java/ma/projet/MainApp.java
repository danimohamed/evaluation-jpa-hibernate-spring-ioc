package ma.projet;

import ma.projet.config.AppConfig;
import ma.projet.etatcivil.entity.Enfant;
import ma.projet.etatcivil.entity.Femme;
import ma.projet.etatcivil.entity.Homme;
import ma.projet.etatcivil.service.FemmeService;
import ma.projet.etatcivil.service.HommeService;
import ma.projet.etatcivil.service.MariageService;
import ma.projet.projet.entity.Employe;
import ma.projet.projet.entity.EmployeTache;
import ma.projet.projet.entity.Projet;
import ma.projet.projet.entity.Tache;
import ma.projet.projet.service.EmployeService;
import ma.projet.projet.service.EmployeTacheService;
import ma.projet.projet.service.ProjetService;
import ma.projet.projet.service.TacheService;
import ma.projet.stock.dao.GenericDao;
import ma.projet.stock.entity.Categorie;
import ma.projet.stock.entity.Commande;
import ma.projet.stock.entity.LigneCommande;
import ma.projet.stock.entity.Produit;
import ma.projet.stock.service.CategorieService;
import ma.projet.stock.service.CommandeService;
import ma.projet.stock.service.LigneCommandeService;
import ma.projet.stock.service.ProduitService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Evaluation JPA/Hibernate (3 exercices) executed against a real MySQL database.
 */
public final class MainApp {

    private static Date d(int year, int month, int day) {
        return Date.from(LocalDate.of(year, month, day).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static void main(String[] args) {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext(AppConfig.class);
        System.out.println("=== EVALUATION - JPA & Hibernate (Spring IoC) ===");
        System.out.println("[SPRING] Contexte initialise (" + ctx.getBeanDefinitionCount() + " beans)");

        resetData(ctx);

        exercice1(ctx);
        exercice2(ctx);
        exercice3(ctx);

        ctx.close();
        System.out.println("=== FIN DE L'EVALUATION ===");
    }

    private static void resetData(AnnotationConfigApplicationContext ctx) {
        GenericDao dao = ctx.getBean(GenericDao.class);
        HibernateTransactionManager txManager = ctx.getBean(HibernateTransactionManager.class);
        SessionFactory sf = dao.getSessionFactory();
        new TransactionTemplate(txManager).execute(status -> {
            // deletion order respects the foreign keys
            for (String e : new String[]{"EmployeTache", "Tache", "Projet", "Employe",
                    "LigneCommande", "Commande", "Produit", "Categorie",
                    "Enfant", "Mariage", "Femme", "Homme"}) {
                sf.getCurrentSession().createQuery("DELETE FROM " + e).executeUpdate();
            }
            return null;
        });
        System.out.println("[RESET ] Base videe avant l'execution (deterministe)");
    }

    // ------------------------------------------------------------------ EXERCICE 1
    private static void exercice1(AnnotationConfigApplicationContext ctx) {
        CategorieService categorieService = ctx.getBean(CategorieService.class);
        ProduitService produitService = ctx.getBean(ProduitService.class);
        LigneCommandeService ligneService = ctx.getBean(LigneCommandeService.class);

        System.out.println();
        System.out.println("---------- EXERCICE 1 : GESTION DE STOCK ----------");

        Categorie informatique = new Categorie("Informatique");
        Categorie bureautique = new Categorie("Bureautique");
        Categorie peripherique = new Categorie("Peripherique");
        categorieService.create(informatique);
        categorieService.create(bureautique);
        categorieService.create(peripherique);

        Produit es12 = new Produit("ES12", 120, informatique);
        Produit zr85 = new Produit("ZR85", 100, bureautique);
        Produit ee85 = new Produit("EE85", 200, peripherique);
        Produit ks50 = new Produit("KS50", 90, bureautique);
        Produit ml30 = new Produit("ML30", 350, informatique);
        produitService.create(es12);
        produitService.create(zr85);
        produitService.create(ee85);
        produitService.create(ks50);
        produitService.create(ml30);

        System.out.println("[CREATION] 3 categories, 5 produits");

        System.out.println();
        System.out.println(">> Produits de la categorie Bureautique :");
        produitService.produitsParCategorie("Bureautique").forEach(p -> System.out.println("   " + p));

        Commande premiere =
                ligneService.creerCommandeAvecLignes(d(2013, 3, 14), java.util.List.of(es12, zr85, ee85), java.util.List.of(7, 14, 5));
        ligneService.creerCommandeAvecLignes(d(2013, 5, 2), java.util.List.of(ml30, ks50), java.util.List.of(2, 10));

        System.out.println();
        System.out.println(">> Produits commandes entre le 01/01/2013 et le 31/12/2013 :");
        produitService.produitsCommandesEntreDeuxDates(d(2013, 1, 1), d(2013, 12, 31))
                .forEach(p -> System.out.println("   " + p));

        System.out.println();
        System.out.println(">> Produits de la commande " + premiere.getId() + " :");
        produitService.afficherProduitsDeCommande(premiere.getId());

        System.out.println();
        System.out.println(">> Produits dont le prix > 100 DH (requete nommee) :");
        produitService.produitsSuperieursA100().forEach(p -> System.out.println("   " + p));

        System.out.println();
        System.out.println(">> Nombre de produits par categorie :");
        categorieService.nombreProduitsParCategorie()
                .forEach(r -> System.out.println("   " + r[0] + " : " + r[1]));
    }

    // ------------------------------------------------------------------ EXERCICE 2
    private static void exercice2(AnnotationConfigApplicationContext ctx) {
        ProjetService projetService = ctx.getBean(ProjetService.class);
        EmployeService employeService = ctx.getBean(EmployeService.class);
        TacheService tacheService = ctx.getBean(TacheService.class);
        EmployeTacheService employeTacheService = ctx.getBean(EmployeTacheService.class);

        System.out.println();
        System.out.println("---------- EXERCICE 2 : GESTION DE PROJETS ----------");

        Projet gestionStock = new Projet("Gestion de stock", d(2013, 1, 14));
        Projet mobileApp = new Projet("Application mobile", d(2013, 6, 1));
        projetService.create(gestionStock);
        projetService.create(mobileApp);

        Employe alami = new Employe("ALAMI", "Karim");
        Employe bennani = new Employe("BENNANI", "Sara");
        employeService.create(alami);
        employeService.create(bennani);

        alami.getProjetsGerés().add(gestionStock);
        bennani.getProjetsGerés().add(mobileApp);
        employeService.update(alami);
        employeService.update(bennani);

        Tache analyse = task(gestionStock, "Analyse", 2500, d(2013, 1, 20), d(2013, 2, 10));
        Tache conception = task(gestionStock, "Conception", 3000, d(2013, 2, 11), d(2013, 3, 10));
        Tache dev = task(gestionStock, "Developpement", 5000, d(2013, 3, 11), d(2013, 4, 25));
        Tache tests = task(gestionStock, "Tests", 800, d(2013, 4, 26), d(2013, 5, 10));
        Tache maquette = task(mobileApp, "Maquettage", 1500, d(2013, 6, 5), d(2013, 6, 20));
        for (Tache t : new Tache[]{analyse, conception, dev, tests, maquette}) {
            tacheService.create(t);
        }

        employeTacheService.create(new EmployeTache(alami, analyse, d(2013, 2, 10), d(2013, 2, 20)));
        employeTacheService.create(new EmployeTache(alami, conception, d(2013, 3, 10), d(2013, 3, 15)));
        employeTacheService.create(new EmployeTache(bennani, dev, d(2013, 4, 10), d(2013, 4, 25)));
        employeTacheService.create(new EmployeTache(bennani, maquette, d(2013, 6, 6), d(2013, 6, 18)));

        System.out.println("[CREATION] 2 projets, 2 employes, 5 taches, 4 affectations");

        System.out.println();
        projetService.afficherTachesRealisees(gestionStock.getId());

        System.out.println();
        System.out.println(">> Cout global du projet '" + gestionStock.getNom() + "' : "
                + projetService.coutGlobal(gestionStock.getId()) + " DH");

        System.out.println();
        System.out.println(">> Taches dont le prix > 1000 DH (requete nommee) :");
        tacheService.tachesSuperieuresA1000()
                .forEach(t -> System.out.printf("   %-15s %.2f DH%n", t.getNom(), t.getPrix()));

        System.out.println();
        System.out.println(">> Taches realisees entre le 01/03/2013 et le 30/04/2013 :");
        tacheService.tachesRealiseesEntreDeuxDates(d(2013, 3, 1), d(2013, 4, 30))
                .forEach(et -> System.out.printf("   %-15s %s -> %s (%s)%n", et.getTache().getNom(),
                        et.getDateDebutReelle(), et.getDateFinReelle(), et.getEmploye().getNomComplet()));

        System.out.println();
        System.out.println(">> Taches realisees par " + bennani.getNomComplet() + " :");
        employeService.tachesRealiseesParEmploye(bennani.getId())
                .forEach(et -> System.out.printf("   %-15s %s -> %s%n", et.getTache().getNom(),
                        et.getDateDebutReelle(), et.getDateFinReelle()));
    }

    private static Tache task(Projet projet, String nom, double prix, Date debut, Date fin) {
        Tache t = new Tache(nom, prix);
        t.setProjet(projet);
        t.setDateDebutPrevue(debut);
        t.setDateFinPrevue(fin);
        return t;
    }

    // ------------------------------------------------------------------ EXERCICE 3
    private static void exercice3(AnnotationConfigApplicationContext ctx) {
        FemmeService femmeService = ctx.getBean(FemmeService.class);
        HommeService hommeService = ctx.getBean(HommeService.class);
        MariageService mariageService = ctx.getBean(MariageService.class);

        System.out.println();
        System.out.println("---------- EXERCICE 3 : ETAT CIVIL ----------");

        Femme[] femmes = {
                new Femme("RAMI", "Salima", d(1970, 4, 3)),
                new Femme("ALI", "Amal", d(1975, 7, 21)),
                new Femme("ALAOUI", "Wafa", d(1980, 11, 4)),
                new Femme("ALAMI", "Karima", d(1965, 1, 30)),
                new Femme("BENALI", "Nadia", d(1985, 2, 15)),
                new Femme("CHERKAOUI", "Latifa", d(1990, 6, 8)),
                new Femme("DOUMI", "Hind", d(1992, 9, 12)),
                new Femme("EL FASSI", "Imane", d(1988, 3, 19)),
                new Femme("TAZI", "Zineb", d(1995, 12, 1)),
                new Femme("OUAZZANI", "Kenza", d(1978, 8, 24))
        };
        for (Femme f : femmes) {
            femmeService.create(f);
        }

        Homme safi = new Homme("SAFI", "Said", d(1960, 5, 10));
        Homme idrissi = new Homme("IDRISSI", "Omar", d(1968, 2, 2));
        hommeService.create(safi);
        hommeService.create(idrissi);
        for (Homme h : new Homme[]{
                new Homme("BOUAZZA", "Youssef", d(1972, 3, 3)),
                new Homme("MASSAOUDI", "Hamza", d(1983, 10, 10)),
                new Homme("LAMRANI", "Rachid", d(1979, 7, 7))}) {
            hommeService.create(h);
        }

        System.out.println("[CREATION] 10 femmes, 5 hommes");

        mariageService.marier(safi, femmes[0], d(1990, 9, 3), null);
        mariageService.marier(safi, femmes[1], d(1995, 9, 3), null);
        mariageService.marier(safi, femmes[2], d(2000, 11, 4), null);
        mariageService.marier(safi, femmes[3], d(1989, 9, 3), d(1990, 9, 3));
        // femme deja mariee deux fois (histoires personnelles, pas de contrainte de genre ici)
        mariageService.marier(idrissi, femmes[4], d(2005, 1, 1), d(2008, 1, 1));
        mariageService.marier(idrissi, femmes[4], d(2010, 1, 1), null);

        femmeService.addEnfant(femmes[0], new Enfant("SAFI", "Yassine", d(1991, 2, 1), null));
        femmeService.addEnfant(femmes[0], new Enfant("SAFI", "Salma", d(1993, 4, 4), null));
        femmeService.addEnfant(femmes[0], new Enfant("SAFI", "Anas", d(1997, 6, 6), null));
        femmeService.addEnfant(femmes[0], new Enfant("SAFI", "Aya", d(2001, 9, 9), null));
        femmeService.addEnfant(femmes[1], new Enfant("SAFI", "Mehdi", d(1997, 1, 3), null));
        femmeService.addEnfant(femmes[1], new Enfant("SAFI", "Rania", d(2002, 2, 2), null));

        System.out.println();
        System.out.println(">> Liste des femmes :");
        femmeService.findAll().forEach(f -> System.out.println("   " + f.getNomComplet() + " - nee le " + f.getDateNaissance()));

        System.out.println();
        Femme plusAgee = femmeService.plusAgee();
        System.out.println(">> Femme la plus agee : " + (plusAgee != null ? plusAgee.getNomComplet() + " (" + plusAgee.getDateNaissance() + ")" : "-"));

        System.out.println();
        System.out.println(">> Epouses de " + safi.getNomComplet() + " mariees entre 1994 et 2001 :");
        hommeService.epousesEntreDeuxDates(safi.getId(), d(1994, 1, 1), d(2001, 12, 31))
                .forEach(f -> System.out.println("   " + f.getNomComplet()));

        System.out.println();
        System.out.println(">> Nombre d'enfants de " + femmes[0].getNomComplet() + " nes entre 1990 et 2000 : "
                + femmeService.nombreEnfantsEntreDeuxDates(femmes[0].getId(), d(1990, 1, 1), d(2000, 12, 31)));

        System.out.println();
        System.out.println(">> Femmes mariees au moins deux fois :");
        femmeService.femmesMarieesAuMoinsDeuxFois().forEach(f -> System.out.println("   " + f.getNomComplet()));

        System.out.println();
        System.out.println(">> Nombre d'hommes maries a >= 4 femmes entre 1985 et 2005 (Criteria) : "
                + hommeService.nombreHommesMariesQuatreFemmesEntreDeuxDates(d(1985, 1, 1), d(2005, 12, 31)));

        System.out.println();
        System.out.println(">> Hommes avec au moins 2 mariages entre 1985 et 2005 (Criteria) :");
        hommeService.hommesAvecAuMoinsNMariages(d(1985, 1, 1), d(2005, 12, 31), 2)
                .forEach(h -> System.out.println("   " + h.getNomComplet()));

        System.out.println();
        hommeService.afficherMariages(safi);
    }
}
