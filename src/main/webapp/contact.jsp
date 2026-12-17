<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="model.Utilisateur" %>
<%
    Utilisateur user = (Utilisateur) session.getAttribute("utilisateur");
    String role = (user != null) ? user.getRole() : "";
    boolean isAdmin = "ADMIN".equalsIgnoreCase(role);

    String lienAccueil = (String) request.getAttribute("lienAccueil");
    if (lienAccueil == null) {
        if ("ETUDIANT".equalsIgnoreCase(role)) lienAccueil = request.getContextPath() + "/mon-releve";
        else if (isAdmin) lienAccueil = request.getContextPath() + "/etudiants";
        else if ("PROF".equalsIgnoreCase(role)) lienAccueil = request.getContextPath() + "/prof-notes";
        else lienAccueil = request.getContextPath() + "/index.jsp";
    }

    // Pré-remplissage automatique si l'utilisateur est connecté
    String nomDefaut = "";
    if (user != null) {
        nomDefaut = user.getEmail(); // Remplacez par user.getNom() si votre classe Utilisateur possède getNom()
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Scolarité &amp; Contact - UniPortail MIT</title>
    <style>
        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; background: #f4f6f9; color: #1e293b; }
        .container { max-width: 1100px; margin: 25px auto; padding: 0 20px; }
        .back-link { display: inline-block; margin-bottom: 15px; color: #2563eb; text-decoration: none; font-weight: 600; }
        .header-banner { background: #1a365d; color: #fff; padding: 25px 30px; border-radius: 8px; margin-bottom: 25px; }
        .header-banner h1 { margin: 0 0 8px 0; font-size: 24px; }
        .grid-contact { display: grid; grid-template-columns: 1fr 1.3fr; gap: 25px; }
        @media (max-width: 800px) { .grid-contact { grid-template-columns: 1fr; } }
        .panel { background: #fff; padding: 22px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.06); }
        .panel h3 { margin-top: 0; color: #1a365d; border-bottom: 2px solid #e2e8f0; padding-bottom: 10px; }
        .info-item { margin-bottom: 14px; font-size: 14px; line-height: 1.5; }
        .form-group { margin-bottom: 14px; }
        .form-group label { display: block; font-weight: 600; margin-bottom: 6px; font-size: 14px; }
        .form-group input, .form-group select, .form-group textarea { width: 100%; padding: 9px 12px; border: 1px solid #cbd5e1; border-radius: 6px; box-sizing: border-box; font-size: 14px; font-family: inherit; }
        .btn-primary { background: #2563eb; color: #fff; padding: 10px 18px; border: none; border-radius: 6px; font-weight: 600; cursor: pointer; }
        .btn-primary:hover { background: #1d4ed8; }
        .alert-succes { background: #dcfce7; color: #166534; border: 1px solid #86efac; padding: 12px 16px; border-radius: 6px; margin-bottom: 20px; }
        .alert-err { background: #fee2e2; color: #991b1b; border: 1px solid #fca5a5; padding: 12px 16px; border-radius: 6px; margin-bottom: 20px; }
    </style>
</head>
<body>

<%@include file="/WEB-INF/fichiercommun/toutheader.jsp"%>

<div class="container">
    <a href="<%= lienAccueil %>" class="back-link">&larr; Retour à l'accueil</a>

    <div class="header-banner">
        <h1>Service de la Scolarité &amp; Contact</h1>
        <p>Mention Informatique et Technologie (MIT) – Faculté des Sciences, Ankatso</p>
    </div>

    <% String succes = (String) request.getAttribute("succes");
       String erreur = (String) request.getAttribute("erreur");
       if (succes != null) { %><div class="alert-succes"><%= succes %></div><% }
       if (erreur != null) { %><div class="alert-err"><%= erreur %></div><% } %>

    <div class="grid-contact">
        <!-- Colonne gauche : Coordonnées (visible pour tous) -->
        <div class="panel">
            <h3>Coordonnées &amp; Horaires</h3>
            <div class="info-item"><strong>Adresse :</strong><br>Bâtiment MIT, Faculté des Sciences<br>Université d'Antananarivo, Ankatso</div>
            <div class="info-item"><strong>Horaires d'ouverture :</strong><br>Lundi au Vendredi : 08h00 – 12h00 / 13h30 – 16h30</div>
            <div class="info-item"><strong>Email :</strong><br>scolarite.mit@univ-antananarivo.mg</div>
            <div class="info-item"><strong>Téléphone :</strong><br>+261 20 22 000 00</div>
        </div>

        <!-- Colonne droite : Formulaire (Étudiant/Prof) ou Espace Admin -->
        <div class="panel">
            <% if (isAdmin) { %>
                <h3>Administration de la Scolarité</h3>
                <p style="font-size: 14px; color: #475569;">
                    Vous êtes connecté en tant qu'<strong>Administrateur</strong>. Les demandes envoyées par les étudiants et les enseignants via ce formulaire sont transmises au secrétariat de la Mention MIT.
                </p>
            <% } else { %>
                <h3>Envoyer une demande à la scolarité</h3>
                <form action="<%= request.getContextPath() %>/contact" method="post">
                    <div class="form-group">
                        <label for="nom">Nom complet ou Email</label>
                        <input type="text" id="nom" name="nom" value="<%= nomDefaut %>" required placeholder="Votre nom ou email">
                    </div>

                    <div class="form-group">
                        <label for="sujet">Objet de la demande</label>
                        <select id="sujet" name="sujet">
                            <% if ("PROF".equalsIgnoreCase(role)) { %>
                                <option value="Réservation de salle / Matériel">Réservation de salle / Matériel</option>
                                <option value="Modification de planning d'examen">Modification de planning d'examen</option>
                                <option value="Autre demande enseignante">Autre demande enseignante</option>
                            <% } else { %>
                                <option value="Demande de relevé de notes / Attestation">Demande de relevé de notes / Attestation</option>
                                <option value="Réclamation sur une note">Réclamation sur une note</option>
                                <option value="Problème d'inscription pédagogique">Problème d'inscription pédagogique</option>
                                <option value="Autre renseignement">Autre renseignement</option>
                            <% } %>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="message">Message</label>
                        <textarea id="message" name="message" rows="5" required placeholder="Détaillez votre demande..."></textarea>
                    </div>

                    <button type="submit" class="btn-primary">Envoyer le message</button>
                </form>
            <% } %>
        </div>
    </div>
</div>

<%@include file="/WEB-INF/fichiercommun/toutfooter.jsp"%>
</body>
</html>
