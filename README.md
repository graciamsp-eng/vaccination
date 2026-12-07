# Suivi de la vaccination et carnet de santé (Thème 8)

Projet Spring Boot - INPTIC, Licence 2 Génie Informatique - Module « Framework Java » (2025-2026).

Application web de suivi vaccinal : enregistrement des enfants et parents, calendrier vaccinal,
administration des doses avec contrôle des règles de gestion, carnet imprimable, enfants en retard,
stock de vaccins par centre et statistiques de couverture.

## Prérequis
- JDK 17 ou supérieur
- Maven 3.9+ (ou un IDE : IntelliJ IDEA, Eclipse, VS Code avec « Extension Pack for Java »)
- MySQL 8 en marche (`localhost:3306`)
- **Lombok** : activer l'« annotation processing » dans l'IDE (IntelliJ : Settings > Build > Compiler > Annotation Processors)

## Installation et lancement
1. **Créer la base et les données de démonstration** (une seule fois) :
   ```
   mysql -u root -p < database/vaccination.sql
   ```
   (ou ouvrir `database/vaccination.sql` dans MySQL Workbench et l'exécuter).
2. **Indiquer l'accès MySQL** par variables d'environnement (jamais de mot de passe dans le dépôt) :
   - Windows PowerShell : `$env:DB_USERNAME="root"; $env:DB_PASSWORD="votre_mot_de_passe"`
   - Linux / macOS : `export DB_USERNAME=root DB_PASSWORD=votre_mot_de_passe`
3. **Lancer l'application** (une seule commande) :
   ```
   mvn spring-boot:run
   ```
4. Ouvrir http://localhost:8080

## Comptes de test (créés au premier démarrage, mots de passe chiffrés en BCrypt)
| Rôle | Utilisateur | Mot de passe | Accès |
|------|-------------|--------------|-------|
| Agent de santé | `agent` | `agent123` | parents, enfants, vaccinations, carnets, retards |
| Responsable de centre | `responsable` | `resp123` | tout ce que fait l'agent + calendrier, vaccins, centres, stocks, couverture, journal |
| Parent | `parent` | `parent123` | lecture seule des carnets de ses propres enfants |

## Règles de gestion (cahier des charges)
- **R1** : une dose n'est enregistrée que si l'âge minimum est atteint (`DoseService`)
- **R2** : un intervalle minimal est exigé entre deux doses, et la dose précédente doit exister (`DoseService`)
- **R3** : le stock du centre est décrémenté à chaque dose, dans la même transaction `@Transactional` (`DoseService`)

## Fonctionnalités
| Code | Fonctionnalité | Où la trouver |
|------|----------------|---------------|
| F1 | Enfants et parents | menus Parents, Enfants |
| F2 | Calendrier vaccinal | Administration > Calendrier vaccinal |
| F3 | Doses avec numéro de lot | menu Vaccinations |
| F4 | Carnet imprimable | bouton « Carnet » d'un enfant |
| F5 | Enfants en retard | menu Retards |
| F6 | Stock par centre | Administration > Stocks |
| F7 | Couverture vaccinale | Administration > Couverture vaccinale |
| E2 | Export CSV des statistiques | bouton sur la page Couverture vaccinale |

Socle commun : S1 rôles (Spring Security), S2 CRUD + confirmation de suppression, S3 recherche/tri/pagination
(Parents, Enfants, Doses), S4 validation en français, S5 `@ControllerAdvice` + pages d'erreur, S6 `@Transactional`,
S7 tableau de bord (5 indicateurs), S8 journal des actions.

## Tests
```
mvn test
```
7 tests unitaires JUnit 5 + Mockito sur `DoseService` (règles R1, R2, R3, doublons, dates).

## Structure
```
src/main/java/ga/inptic/vaccination
  config/      sécurité et comptes de test
  controller/  contrôleurs web (aucune logique métier)
  dto/         formulaires et objets de transfert
  entity/      entités JPA et énumérations
  exception/   exceptions métier et @ControllerAdvice
  repository/  interfaces Spring Data JPA
  service/     logique métier et règles de gestion
  util/        pagination, formatage des âges
src/main/resources/templates   vues Thymeleaf (Bootstrap 5 via CDN : connexion internet requise)
database/vaccination.sql       script SQL (structure + données de démonstration)
```

## Remarque
Le calendrier vaccinal fourni est **indicatif** : à adapter au calendrier officiel du programme élargi de vaccination.
