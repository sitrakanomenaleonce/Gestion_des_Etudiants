<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, model.Etudiant,model.Parcours" %>
<!DOCTYPE html>
<html>
<head>
   
    <meta charset="UTF-8">
    <title>Gestion des Étudiants - CRUD Java EE</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; background-color: #f9f9f9; }
        .container { max-width: 800px; margin: auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        h2 { color: #333; }
        .alert-erreur { background: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; padding: 12px; border-radius: 4px; margin-bottom: 20px; }
        form { margin-bottom: 30px; padding: 15px; background: #eef2f7; border-radius: 5px; }
        input[type="text"], input[type="number"], input[type="email"], input[type="password"], select { padding: 8px; margin: 5px 10px 5px 0; border: 1px solid #ccc; border-radius: 4px; }
        button { padding: 8px 15px; background: #0066cc; color: white; border: none; border-radius: 4px; cursor: pointer; }
        button:hover { background: #004c99; }
        table { width: 100%; border-collapse: collapse; margin-top: 10px; }
        th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }
        th { background-color: #0066cc; color: white; }
        .btn-edit { color: #e67e22; text-decoration: none; font-weight: bold; margin-right: 10px; }
        .btn-del { color: #c0392b; text-decoration: none; font-weight: bold; }
    </style>
     <%@include file="/WEB-INF/fichiercommun/toutheader.jsp"%>
    
        <script>
        window.addEventListener("pageshow", function (event) {
            if (event.persisted || (window.performance && window.performance.navigation.type === 2)) {
                window.location.reload();
            }
        });
    </script>
    
</head>
<body>


<div class="container">

       <div style="text-align: right; margin-bottom: 10px;">
        <a href="logout" style="color: #c0392b; font-weight: bold; text-decoration: none;">
            Se déconnecter
        </a>
    </div>
       

    <%-- 1. Bloc d'affichage des anomalies capturées par la Servlet --%>
    <% String erreur = (String) request.getAttribute("erreur"); %>
    <% if (erreur != null) { %>
        <div class="alert-erreur">
            <strong>Anomalie détectée :</strong> <%= erreur %>
        </div>
    <% } %>

    <%-- 2. Préparation du formulaire (Mode Ajout ou Mode Modification) --%>
    <%
        Etudiant etudiantEdit = (Etudiant) request.getAttribute("etudiantEdit");
        boolean enEdition = (etudiantEdit != null);
        //Recuperation de la liste des parcours envoyee par EtudiantServlet
         List<Parcours> listeParcours = (List<Parcours>) request.getAttribute("listeParcours");
    %>

    <h2><%= enEdition ? "Modifier un étudiant" : "Ajouter un nouvel étudiant" %></h2>

    <form action="etudiants" method="post">
        <input type="hidden" name="id" value="<%= enEdition ? etudiantEdit.getId() : "" %>">

        <input type="text" name="nom" placeholder="Nom" required
               value="<%= enEdition ? etudiantEdit.getNom() : "" %>">

        <input type="text" name="prenom" placeholder="Prénom" required
               value="<%= enEdition ? etudiantEdit.getPrenom() : "" %>">
               
         <%-- Remplacement de <input name="filiere"> par la liste deroulante <select name="idParcours"> --%>
         <select name="idParcours" required>
            <option value="">-- Choisir un parcours --</option>
            <%
                if (listeParcours != null) {
                    for (Parcours p : listeParcours) {
                        boolean selectionne = enEdition && (p.getId() == etudiantEdit.getIdParcours());
            %>
                        <option value="<%= p.getId() %>" <%= selectionne ? "selected" : "" %>>
                            <%= p.getCode() %> - <%= p.getLibelle() %>
                        </option>
            <%
                    }
                }
            %>
        </select>
               
        <input type="number" name="age" placeholder="Age" required <%--  min="0" max="50"--%>
               value="<%= enEdition ? etudiantEdit.getAge() : "" %>"> 
               
               
               
         <%--      Champs de creation de compte requis par ajouterAvecCompte() (uniquement en mode Ajout) --%>
         <% if (!enEdition) { %>
            <input type="email" name="email" placeholder="Email de connexion" required>
            <input type="password" name="motDePasse" placeholder="Mot de passe initial" required>
        <% } %> 
        
        
        
        <button type="submit"><%= enEdition ? "Enregistrer les modifications" : "Ajouter" %></button>
        <% if (enEdition) { %>
            <a href="etudiants" style="margin-left: 10px;">Annuler</a>
        <% } %>
    </form>

    <%-- 3. Tableau d'affichage des étudiants --%>
    <h2>Liste des étudiants</h2>
    
        <%-- Barre de recherche --%>
    <form action="etudiants" method="get" style="display: flex; gap: 10px; align-items: center;">
        <input type="text" name="recherche" placeholder="Rechercher par nom, prénom ou filière..."
               style="flex: 1;"
               value="<%= request.getAttribute("recherche") != null ? request.getAttribute("recherche") : "" %>">
        <button type="submit">Rechercher</button>
        <% if (request.getAttribute("recherche") != null) { %>
            <a href="etudiants" style="text-decoration: none; color: #555;">Réinitialiser</a>
        <% } %>
    </form>
    
    
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Nom</th>
                <th>Prénom</th>
                <th>Parcours</th>
                <th>Age</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <%
                List<Etudiant> liste = (List<Etudiant>) request.getAttribute("listeEtudiants");
                if (liste != null && !liste.isEmpty()) {
                    for (Etudiant e : liste) {
            %>
            <tr>
                <td><%= e.getId() %></td>
                <td><%= e.getNom() %></td>
                <td><%= e.getPrenom() %></td>
                <td><%= e.getFiliere() %></td>   <%-- e.getFiliere() contient desormais COALESCE(p.libelle, e.filiere) grace a EtudiantDAO V2 --%>
                <td><%= e.getAge() %></td>
                <td>
                    <a class="btn-edit" href="etudiants?action=edit&id=<%= e.getId() %>">Modifier</a>
                    <a class="btn-del" href="etudiants?action=delete&id=<%= e.getId() %>"
                       onclick="return confirm('Voulez-vous vraiment supprimer cet étudiant ?');">Supprimer</a>
                </td>
            </tr>
            <%
                    }
                } else {
            %>
            <tr>
                <td colspan="6" style="text-align:center;">Aucun étudiant enregistré pour le moment.</td>
            </tr>
            <% } %>
        </tbody>
    </table>
</div>

<%@include file="/WEB-INF/fichiercommun/toutfooter.jsp"%>
</body>
</html>
