<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="model.Utilisateur" %>
<%
    Utilisateur u = (Utilisateur) session.getAttribute("utilisateur");
    String role = (u != null) ? u.getRole() : "";

    boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
    boolean isProf = "PROF".equalsIgnoreCase(role);
    boolean peutEditer = isAdmin || isProf;

    String lienAccueil = (String) request.getAttribute("lienAccueil");
    if (lienAccueil == null) {
        if ("ETUDIANT".equalsIgnoreCase(role)) lienAccueil = request.getContextPath() + "/mon-releve";
        else if (isAdmin) lienAccueil = request.getContextPath() + "/etudiants";
        else if (isProf) lienAccueil = request.getContextPath() + "/prof-notes";
        else lienAccueil = request.getContextPath() + "/index.jsp";
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Calendrier Universitaire - UniPortail MIT</title>
    <style>
        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; background: #f4f6f9; color: #1e293b; }
        .container { max-width: 1100px; margin: 25px auto; padding: 0 20px; }
        .back-link { display: inline-block; margin-bottom: 15px; color: #2563eb; text-decoration: none; font-weight: 600; }
        .header-banner { background: #1a365d; color: #fff; padding: 25px 30px; border-radius: 8px; margin-bottom: 25px; }
        .header-banner h1 { margin: 0 0 8px 0; font-size: 24px; }
        .panel { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.06); }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { text-align: left; padding: 12px; border-bottom: 1px solid #e2e8f0; }
        th { background: #f8fafc; color: #334155; font-weight: 700; }
        .badge { padding: 4px 10px; border-radius: 12px; font-size: 12px; font-weight: 600; }
        .badge-cours { background: #dbeafe; color: #1e40af; }
        .badge-exam { background: #fee2e2; color: #991b1b; }
        .badge-vac { background: #dcfce7; color: #166534; }
        .btn { padding: 6px 11px; border-radius: 5px; text-decoration: none; font-size: 13px; font-weight: 600; color: #fff; display: inline-block; }
        .btn-primary { background: #2563eb; margin-bottom: 15px; }
        .btn-warning { background: #d97706; }
        .btn-danger { background: #dc2626; }
        .text-muted { color: #94a3b8; font-size: 12px; font-style: italic; }
    </style>
</head>
<body>

<%@include file="/WEB-INF/fichiercommun/toutheader.jsp"%>

<div class="container">
    <a href="<%= lienAccueil %>" class="back-link">&larr; Retour à l'accueil</a>

    <div class="header-banner">
        <h1>Calendrier Universitaire 2026 - 2027</h1>
        <p>Mention Informatique et Technologie (MIT) – Périodes d'enseignement et d'examens</p>
    </div>

    <div class="panel">
        <%-- Bouton Ajouter : ADMIN (tout) ou PROF (Examens / Rattrapages uniquement) --%>
        <% if (isAdmin) { %>
            <a href="#" class="btn btn-primary">+ Ajouter un événement</a>
        <% } else if (isProf) { %>
            <a href="#" class="btn btn-primary">+ Ajouter un examen / rattrapage</a>
        <% } %>

        <table>
            <thead>
                <tr>
                    <th>Période</th>
                    <th>Événement</th>
                    <th>Type</th>
                    <% if (peutEditer) { %>
                        <th>Actions</th>
                    <% } %>
                </tr>
            </thead>
            <tbody>
                <!-- Ligne 1 : Enseignement (ADMIN uniquement) -->
                <tr>
                    <td><strong>Octobre – Janvier</strong></td>
                    <td>Cours et Travaux Dirigés – Semestres Impairs (S1, S3, S5, S7)</td>
                    <td><span class="badge badge-cours">Enseignement</span></td>
                    <% if (peutEditer) { %>
                        <td>
                            <% if (isAdmin) { %>
                                <a href="#" class="btn btn-warning">Modifier</a>
                                <a href="#" class="btn btn-danger">Supprimer</a>
                            <% } else { %>
                                <span class="text-muted">Lecture seule</span>
                            <% } %>
                        </td>
                    <% } %>
                </tr>

                <!-- Ligne 2 : Examens (ADMIN et PROF peuvent modifier) -->
                <tr>
                    <td><strong>Février</strong></td>
                    <td>Session d'examens – Semestres Impairs</td>
                    <td><span class="badge badge-exam">Examens</span></td>
                    <% if (peutEditer) { %>
                        <td>
                            <a href="#" class="btn btn-warning">Modifier</a>
                            <% if (isAdmin) { %>
                                <a href="#" class="btn btn-danger">Supprimer</a>
                            <% } %>
                        </td>
                    <% } %>
                </tr>

                <!-- Ligne 3 : Enseignement (ADMIN uniquement) -->
                <tr>
                    <td><strong>Mars – Juin</strong></td>
                    <td>Cours et Projets – Semestres Pairs (S2, S4, S6, S8)</td>
                    <td><span class="badge badge-cours">Enseignement</span></td>
                    <% if (peutEditer) { %>
                        <td>
                            <% if (isAdmin) { %>
                                <a href="#" class="btn btn-warning">Modifier</a>
                                <a href="#" class="btn btn-danger">Supprimer</a>
                            <% } else { %>
                                <span class="text-muted">Lecture seule</span>
                            <% } %>
                        </td>
                    <% } %>
                </tr>

                <!-- Ligne 4 : Examens (ADMIN et PROF peuvent modifier) -->
                <tr>
                    <td><strong>Juillet</strong></td>
                    <td>Session d'examens &amp; Soutenances de stages</td>
                    <td><span class="badge badge-exam">Examens</span></td>
                    <% if (peutEditer) { %>
                        <td>
                            <a href="#" class="btn btn-warning">Modifier</a>
                            <% if (isAdmin) { %>
                                <a href="#" class="btn btn-danger">Supprimer</a>
                            <% } %>
                        </td>
                    <% } %>
                </tr>

                <!-- Ligne 5 : Rattrapage (ADMIN et PROF peuvent modifier) -->
                <tr>
                    <td><strong>Août – Septembre</strong></td>
                    <td>Session de rattrapage &amp; Vacances universitaires</td>
                    <td><span class="badge badge-vac">Rattrapage / Congés</span></td>
                    <% if (peutEditer) { %>
                        <td>
                            <a href="#" class="btn btn-warning">Modifier</a>
                            <% if (isAdmin) { %>
                                <a href="#" class="btn btn-danger">Supprimer</a>
                            <% } %>
                        </td>
                    <% } %>
                </tr>
            </tbody>
        </table>
    </div>
</div>

<%@include file="/WEB-INF/fichiercommun/toutfooter.jsp"%>
</body>
</html>
