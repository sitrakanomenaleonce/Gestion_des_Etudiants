# Gestion des Étudiants & Notes (Java EE)

Application web de gestion académique développée en **Java EE (JSP, Servlets, JDBC/DAO)** permettant de gérer les étudiants, les matières et l'attribution des notes avec un système d'authentification sécurisé.

---

## Fonctionnalités principales

* **Authentification & Sécurité :**
  * Système de connexion et déconnexion (`AuthFilter`, gestion des sessions utilisateurs).
  * Contrôle d'accès aux pages protégées.
* **Gestion des Étudiants (CRUD) :**
  * Ajout, affichage, modification et suppression des étudiants (`Etudiant`, `EtudiantDAO`, `EtudiantServlet`).
  * Gestion des exceptions et validation des données (`EtudiantException`, `UserException`).
* **Gestion des Matières & Notes :**
  * Enregistrement et consultation des notes par matière pour chaque étudiant (`Matiere`, `NoteEtudiant`, `NoteDAO`, `ProfNoteServlet`, `prof-notes.jsp`).

---

## Architecture & Technologies

* **Langage :** Java (JDK)
* **Backend Web :** Java EE / Jakarta EE (Servlets, Filtres HTTP, JSP)
* **Frontend :** HTML5, CSS3, JSP
* **Base de données :** MySQL (connexion via `mysql-connector-j`)
* **Architecture :** Pattern MVC (Model - View - Controller) et DAO (Data Access Object)
* **Environnement de développement :** Eclipse IDE & Apache Tomcat

---

## Structure du projet

```text
Gestion_des_Etudiants/
├── src/
│   └── main/
│       ├── java/
│       │   ├── controller/   # Servlets et Filtres (AuthFilter, EtudiantServlet, ProfNoteServlet)
│       │   ├── dao/          # Accès aux données JDBC (EtudiantDAO, NoteDAO)
│       │   └── model/        # Entités et Exceptions (Etudiant, Matiere, NoteEtudiant, User)
│       └── webapp/
│           ├── WEB-INF/      # Configuration (web.xml) et librairies (mysql-connector)
│           └── *.jsp         # Interfaces utilisateur (index.jsp, prof-notes.jsp, etc.)
└── README.md
```

---

## Installation et exécution

1. **Cloner le dépôt :**
   ```bash
   git clone https://github.com
   ```
2. **Importer dans Eclipse :**
   * Ouvrir Eclipse > *File > Import... > General > Existing Projects into Workspace*.
   * Sélectionner le dossier `Gestion_des_Etudiants`.
3. **Configurer la base de données :**
   * Créer la base de données MySQL correspondante et importer les tables (`etudiant`, `matiere`, `note`, `user`).
   * Vérifier les identifiants de connexion JDBC dans `EtudiantDAO.java` et `NoteDAO.java`.
4. **Lancer le serveur :**
   * Faire un clic droit sur le projet > *Run As > Run on Server* (Apache Tomcat).
   * Ouvrir `http://localhost:8080/Gestion_des_Etudiants/` dans un navigateur.

---

## Auteur

* **Sitraka Nomena Léonce** – [Profil GitHub](https://github.com)
