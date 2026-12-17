<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, model.Parcours, model.Matiere, model.Utilisateur" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Filières & Parcours - UniPortail MIT</title>
    <style>
        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; background: #f4f6f9; color: #1e293b; }
        .container { max-width: 1150px; margin: 25px auto; padding: 0 20px; }
        .back-link { display: inline-block; margin-bottom: 15px; color: #2563eb; text-decoration: none; font-weight: 600; }
        .header-banner { background: #1a365d; color: #fff; padding: 25px 30px; border-radius: 8px; margin-bottom: 25px; }
        .header-banner h1 { margin: 0 0 8px 0; font-size: 24px; }
        .header-banner p { margin: 0; opacity: 0.9; font-size: 15px; }

        /* Alertes */
        .alert-succes { background: #dcfce7; color: #166534; border: 1px solid #86efac; padding: 12px 16px; border-radius: 6px; margin-bottom: 20px; font-weight: 500; }
        .alert-err { background: #fee2e2; color: #991b1b; border: 1px solid #fca5a5; padding: 12px 16px; border-radius: 6px; margin-bottom: 20px; font-weight: 500; }

        /* Section Gestion CRUD (Formulaire + Tableau) */
        .crud-layout { display: grid; grid-template-columns: 1fr 2fr; gap: 20px; margin-bottom: 35px; }
        @media (max-width: 850px) { .crud-layout { grid-template-columns: 1fr; } }
        .panel { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.06); }
        .panel h3 { margin-top: 0; color: #1a365d; border-bottom: 2px solid #e2e8f0; padding-bottom: 10px; }

        .form-group { margin-bottom: 14px; }
        .form-group label { display: block; font-weight: 600; margin-bottom: 6px; font-size: 14px; }
        .form-group input { width: 100%; padding: 9px 12px; border: 1px solid #cbd5e1; border-radius: 6px; box-sizing: border-box; font-size: 14px; }
        .btn { display: inline-block; padding: 8px 14px; border-radius: 6px; text-decoration: none; font-size: 13px; font-weight: 600; border: none; cursor: pointer; }
        .btn-primary { background: #2563eb; color: #fff; }
        .btn-primary:hover { background: #1d4ed8; }
        .btn-secondary { background: #64748b; color: #fff; }
        .btn-info { background: #0284c7; color: #fff; }
        .btn-warning { background: #d97706; color: #fff; }
        .btn-danger { background: #dc2626; color: #fff; }

        /* Tableau des parcours */
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { text-align: left; padding: 11px 12px; border-bottom: 1px solid #e2e8f0; }
        th { background: #f8fafc; color: #334155; font-weight: 700; }
        tr.row-active { background: #eff6ff; }
        .actions-cell { display: flex; gap: 6px; flex-wrap: wrap; }

        /* Maquette pédagogique & Cartes matières */
        .maquette-header { background: #fff; padding: 18px 24px; border-left: 6px solid #1a365d; border-radius: 6px; margin-bottom: 20px; box-shadow: 0 2px 5px rgba(0,0,0,0.05); }
        .maquette-header h2 { margin: 0; font-size: 20px; color: #0f172a; }
        .semestre-section { margin-bottom: 30px; }
        .semestre-title { background: #e2e8f0; padding: 10px 16px; border-left: 5px solid #2563eb; font-size: 17px; font-weight: bold; margin-bottom: 15px; border-radius: 4px; }
        .grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 16px; }
        .card { background: #fff; padding: 18px; border-radius: 8px; box-shadow: 0 2px 5px rgba(0,0,0,0.06); border-top: 3px solid #2563eb; }
        .card-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 10px; gap: 10px; }
        .card-title { font-weight: bold; font-size: 16px; color: #0f172a; }
        .badge-coef { background: #dbeafe; color: #1e40af; padding: 3px 9px; border-radius: 12px; font-size: 12px; font-weight: bold; white-space: nowrap; }
        .card-desc { font-size: 14px; color: #475569; line-height: 1.5; margin: 0; }
        .empty-msg { background: #fff; padding: 20px; border-radius: 6px; color: #64748b; font-style: italic; }
    </style>
</head>
<body>

<%@include file="/WEB-INF/fichiercommun/toutheader.jsp"%>

<%
        Utilisateur utilisateurConnecte = (Utilisateur) session.getAttribute("utilisateur");
        String role = (utilisateurConnecte != null) ? utilisateurConnecte.getRole() : "";
        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
         //calcule la var lienAccueil
        String lienAccueil = request.getContextPath() + "/index.jsp";
        if ("ETUDIANT".equalsIgnoreCase(role)) {
            lienAccueil = request.getContextPath() + "/mon-releve";
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            lienAccueil = request.getContextPath() + "/etudiants";
        } else if ("PROF".equalsIgnoreCase(role)) {
            lienAccueil = request.getContextPath() + "/prof-notes";
        }
   %>


<div class="container">
    <a href="<%= lienAccueil %>" class="back-link">&larr; Retour à l'accueil</a>

    <div class="header-banner">
        <h1>Mention Informatique et Technologie (MIT)</h1>
        <p>Faculté des Sciences – Université d'Antananarivo | Gestion des Parcours et Maquettes Pédagogiques</p>
    </div>

    <%-- Messages de succès ou d'erreur --%>
    <%
        String succes = request.getParameter("succes");
        String erreur = (String) request.getAttribute("erreur");
        if (succes != null && !succes.trim().isEmpty()) {
    %>
        <div class="alert-succes"><%= succes %></div>
    <% } %>

    <% if (erreur != null && !erreur.trim().isEmpty()) { %>
        <div class="alert-err"><%= erreur %></div>
    <% } %>
 <%-- on recupere les roles--%>
    <%
        List<Parcours> listeParcours = (List<Parcours>) request.getAttribute("listeParcours");
        Parcours parcoursEdit = (Parcours) request.getAttribute("parcoursEdit");
        Parcours parcoursDetail = (Parcours) request.getAttribute("parcoursDetails");
        List<Matiere> matieresS7 = (List<Matiere>) request.getAttribute("matieresS7");
        List<Matiere> matieresS8 = (List<Matiere>) request.getAttribute("matieresS8");
        List<Matiere> autresMatieres = (List<Matiere>) request.getAttribute("autresMatieres");
        
        Utilisateur utilisateurConnecte = (Utilisateur) session.getAttribute("utilisateur");
        boolean isAdmin = (utilisateurConnecte != null && "ADMIN".equalsIgnoreCase(utilisateurConnecte.getRole()));
    %>

    <%-- PARTIE 1 : FORMULAIRE (AJOUT / MODIFICATION) & LISTE DES PARCOURS --%>
    <div class="crud-layout" style="<%= isAdmin ? "" : "grid-template-columns: 1fr;" %>">
        <!--   Grille à 1 colonne si étudiant, 2 colonnes si admin
             Afficher le formulaire uniquement pour l'admin  
        -->
        
        <% if (isAdmin) { %>       <%--  Formulaire Ajout / Modification --%>
        <div class="panel">
            <h3><%= (parcoursEdit != null) ? "Modifier le parcours" : "Ajouter un parcours" %></h3>
            <form action="<%= request.getContextPath() %>/parcours" method="post">
                <input type="hidden" name="id" value="<%= (parcoursEdit != null) ? parcoursEdit.getId() : "" %>">

                <div class="form-group">
                    <label for="code">Code du parcours (ex: M1-INT)</label>
                    <input type="text" id="code" name="code" required
                           value="<%= (parcoursEdit != null) ? parcoursEdit.getCode() : "" %>"
                           placeholder="Ex: M1-INT">
                </div>

                <div class="form-group">
                    <label for="libelle">Libellé complet</label>
                    <input type="text" id="libelle" name="libelle" required
                           value="<%= (parcoursEdit != null) ? parcoursEdit.getLibelle() : "" %>"
                           placeholder="Ex: Master 1 Innovation et Technologie">
                </div>

                <button type="submit" class="btn btn-primary">
                    <%= (parcoursEdit != null) ? "Enregistrer les modifications" : "Ajouter le parcours" %>
                </button>

                <% if (parcoursEdit != null) { %>
                    <a href="<%= request.getContextPath() %>/parcours" class="btn btn-secondary">Annuler</a>
                <% } %>
            </form>
        </div>
       <% } %>

        <!-- Tableau des parcours -->
        <div class="panel">
            <h3>Catalogue des Parcours disponibles</h3>
            <% if (listeParcours != null && !listeParcours.isEmpty()) { %>
                <table>
                    <thead>
                        <tr>
                            <th>Code</th>
                            <th>Libellé</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% for (Parcours p : listeParcours) {
                            boolean isSelected = (parcoursDetail  != null && p.getId() == parcoursDetail.getId());
                        %>
                            <tr class="<%= isSelected ? "row-active" : "" %>">
                                <td><strong><%= p.getCode() %></strong></td>
                                <td><%= p.getLibelle() %></td>
                                <td class="actions-cell">
                                    <a href="<%= request.getContextPath() %>/parcours?action=details&id=<%= p.getId() %>" class="btn btn-info">Détails</a>
                                    
                                    <% if (isAdmin) { %>
                                    <a href="<%= request.getContextPath() %>/parcours?action=edit&id=<%= p.getId() %>" class="btn btn-warning">Modifier</a>
                                    <a href="<%= request.getContextPath() %>/parcours?action=delete&id=<%= p.getId() %>"
                                       class="btn btn-danger"
                                       onclick="return confirm('Voulez-vous vraiment supprimer le parcours <%= p.getCode() %> ?');">Supprimer</a>
                                     <% } %>
                                </td>
                            </tr>
                        <% } %>
                    </tbody>
                </table>
            <% } else { %>
                <p class="empty-msg">Aucun parcours enregistré dans la base de données.</p>
            <% } %>
        </div>
    </div>

    <%-- PARTIE 2 : PROGRAMME DÉTAILLÉ DU PARCOURS SÉLECTIONNÉ --%>
    <% if (parcoursDetail  != null) { %>
        <div class="maquette-header">
            <h2>Programme pédagogique : <%= parcoursDetail .getLibelle() %> (<%= parcoursDetail .getCode() %>)</h2>
        </div>

        <% boolean hasAnyMatiere = (matieresS7 != null && !matieresS7.isEmpty())
                                || (matieresS8 != null && !matieresS8.isEmpty())
                                || (autresMatieres != null && !autresMatieres.isEmpty()); %>

        <% if (!hasAnyMatiere) { %>
            <div class="empty-msg">Aucune matière n'est encore associée à ce parcours.</div>
        <% } %>

        <!-- SEMESTRE 7 -->
        <% if (matieresS7 != null && !matieresS7.isEmpty()) { %>
                <div class="semestre-section">
                <div class="semestre-title">Semestre 7 (Master 1 – Génie Logiciel &amp; Calcul Scientifique)</div>
                <div class="grid">
                    <% for (Matiere m : matieresS7) { %>
                        <div class="card">
                            <div class="card-header">
                                <span class="card-title"><%= m.getNom() %></span>
                                <span class="badge-coef">Coef. <%= m.getCoefficient() %></span>
                            </div>
                            <p class="card-desc">
                                <%= (m.getDescription() != null && !m.getDescription().isEmpty()) ? m.getDescription() : "Description à venir." %>
                            </p>
                        </div>
                    <% } %>
                </div>
            </div>
        <% } %>

        <!-- SEMESTRE 8 -->
        <% if (matieresS8 != null && !matieresS8.isEmpty()) { %>
            <div class="semestre-section">
                <div class="semestre-title">Semestre 8 (Master 1 – Intelligence Artificielle &amp; Systèmes Distribués)</div>
                <div class="grid">
                    <% for (Matiere m : matieresS8) { %>
                        <div class="card">
                            <div class="card-header">
                                <span class="card-title"><%= m.getNom() %></span>
                                <span class="badge-coef">Coef. <%= m.getCoefficient() %></span>
                            </div>
                            <p class="card-desc">
                                <%= (m.getDescription() != null && !m.getDescription().isEmpty()) ? m.getDescription() : "Description à venir." %>
                            </p>
                        </div>
                    <% } %>
                </div>
            </div>
        <% } %>

        <!-- AUTRES SEMESTRES -->
        <% if (autresMatieres != null && !autresMatieres.isEmpty()) { %>
            <div class="semestre-section">
                <div class="semestre-title">Unités d'Enseignement du parcours</div>
                <div class="grid">
                    <% for (Matiere m : autresMatieres) { %>
                        <div class="card">
                            <div class="card-header">
                                <span class="card-title">S<%= m.getSemestre() %> – <%= m.getNom() %></span>
                                <span class="badge-coef">Coef. <%= m.getCoefficient() %></span>
                            </div>
                            <p class="card-desc">
                                <%= (m.getDescription() != null && !m.getDescription().isEmpty()) ? m.getDescription() : "Description à venir." %>
                            </p>
                        </div>
                    <% } %>
                </div>
            </div>
        <% } %>
    <% } %>
</div>

<%@include file="/WEB-INF/fichiercommun/toutfooter.jsp"%>
</body>
</html>
             
