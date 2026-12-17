# Guide d'organisation GitHub — Équipe AlloTech (P1 à P6)

Ce dossier contient les **6 modules séparés sans aucun conflit de fichiers** (sauf le remplacement documenté du `MainApp.java` provisoire de P1 par le `MainApp.java` final de P2).

## 1. Répartition des dossiers

| Membre | Branche Git | Responsabilité | Fichiers principaux |
|---|---|---|---|
| **P1 — Kaoutar Aassib** | `p1-infra` (base `main`) | Infrastructure, MySQL (16 tables), `pom.xml`, `BaseDAO`, `util/*`, enums, CRUD Catégorie, scripts `setup_db.bat` / `run.bat`, Docker | `database/`, `pom.xml`, `util/`, `Categorie*`, `*.bat`, `*.sh`, `Dockerfile`, `docker-compose.yml` |
| **P2 — Mouad Jarry** | `p2-comptes-ui` | Connexion, Inscription, Statut technicien, Paramètres, Notifications (thread 5s), Navigation, Shells & Design System Figma | `Utilisateur*`, `Client`, `Technicien`, `Administrateur`, `Notification*`, `AuthService`, `Session`, `SceneNavigator`, `ShellController`, `UiIcons`, `FileStorageUtil`, `allotech.css`, `MainApp` |
| **P3** | `p3-client-recherche` | Recherche multicritère, Profil public technicien, Problèmes & Demandes, Expiration auto (thread 60s) | `Probleme*`, `Demande*`, `TechnicienApercu`, `Recherche*`, `ProfilTechnicienController`, `profil_technicien_public.fxml` |
| **P4 — Aymane Aghenda** | `p4-technicien` | Espace Technicien : Mon profil pro, Horaires (CRUD), Galerie photos, Invitations + Chat/Offres | `Disponibilite*`, `PhotoTravail*`, `TechnicienDAO`, `TechnicienService`, `ProfilProTechnicienController`, `InvitationsTechnicienController` |
| **P5** | `p5-messagerie-avis` | Messagerie client, Offres de prix (verrouillage devis), Avis (1–5★ + score moyen) & Historique signalements | `Conversation*`, `Message*`, `Offre*`, `Avis*`, `Messagerie*`, `AvisClientController`, `AvisTechnicienController` |
| **P6** | `p6-admin-abonnement` | Tableau de bord Admin (KPI + Graphiques JavaFX + Export rapport), Validation CIN, Réclamations, Utilisateurs, Paramètres Admin, Abonnements | `PlanAbonnement*`, `Abonnement*`, `Reclamation*`, `DashboardStats`, `ValidationTechnicien*`, `StatistiqueService`, `Admin*`, `AbonnementTechnicienController` |

---

## 2. Procédure GitHub pour chaque membre

1. Cloner le dépôt initial contenant **P1** sur `main` :
   ```bash
   git clone https://github.com/AlloTech-team-s5/AlloTech-JavaFx.git
   cd AlloTech-JavaFx
   ```
2. Créer sa branche depuis `main` (exemple pour P2) :
   ```bash
   git checkout -b p2-comptes-ui
   ```
3. Copier le contenu du dossier correspondant (`P2/`, `P3/`, `P4/`, `P5/` ou `P6/`) à la racine du dépôt.
4. Pousser sa branche sur GitHub :
   ```bash
   git add -A
   git commit -m "Iteration 3 - Module P2 : Comptes, authentification et design system Figma"
   git push -u origin p2-comptes-ui
   ```
5. Ouvrir une **Pull Request** vers `main` et fusionner (`Merge`). Aucun conflit ne se produit car chaque membre possède ses propres fichiers.

---

## 3. Lancement après fusion sur un nouveau PC

1. Vérifier que **JDK 23+** (Temurin 25), **Maven 3.9+** et **MySQL 8.0+** (service démarré) sont installés.
2. Double-cliquer sur **`setup_db.bat`** (Windows) ou lancer `./setup_db.sh` (Linux/macOS) pour créer la base `allotech`, importer les données et générer `config.properties`.
3. Double-cliquer sur **`run.bat`** (ou `./run.sh`) pour lancer l'application.
4. Pour exécuter tous les tests : `mvn test`.
