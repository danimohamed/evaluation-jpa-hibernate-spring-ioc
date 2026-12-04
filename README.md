# Évaluation — JPA & Hibernate (Spring IoC)

Trois exercices pratiques sur une même base : **Spring 5.3 IoC**, **Hibernate 5.6**, **DAO générique**,
requêtes **HQL / requêtes nommées / requête native / API Criteria**, transactions `@Transactional`,
persistance **MySQL**.

| Exercice | Domaine |
|---|---|
| 1 | Gestion de stock (Catégories, Produits, Commandes, Lignes) |
| 2 | Gestion de projets (Projets, Tâches, Employés, Affectations) |
| 3 | État civil (Personnes, Hommes, Femmes, Mariages, Enfants) |

## Exercice 1 — Gestion de stock

![Exercice 1 - Stock](screenshots/01-exercice1-stock.png)

## Exercice 2 — Gestion de projets

![Exercice 2 - Projets](screenshots/02-exercice2-projets.png)

## Exercice 3 — État civil

![Exercice 3 - État civil](screenshots/03-exercice3-etat-civil.png)

## Base de données MySQL

![MySQL Database](screenshots/04-mysql-database.png)

## Exécution

```bash
docker run -d --name mlia-mysql -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=evaluation_jpa mysql:8.0

mvn clean package
run.cmd
```

## Structure

```
ma.projet
├── config/      AppConfig (DataSource, SessionFactory, TransactionManager)
├── stock/       entity · service (ProduitService, CategorieService, CommandeService, LigneCommandeService)
├── projet/      entity · service (ProjetService, TacheService, EmployeService, EmployeTacheService)
└── etatcivil/   entity · service (HommeService, FemmeService, MariageService)
```

## Points techniques couverts

- `@NamedQuery` (produits > 100 DH, tâches > 1000 DH, femmes mariées ≥ 2 fois)
- `@NamedNativeQuery` (nombre d'enfants d'une femme entre deux dates)
- API **Criteria** (nombre d'hommes mariés à ≥ 4 femmes entre deux dates)
- `BETWEEN` sur dates réelles, agrégations `COUNT` / `SUM` / `GROUP BY`
