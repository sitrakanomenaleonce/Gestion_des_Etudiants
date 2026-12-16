<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, model.Matiere, model.NoteEtudiant" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Espace Professeur — Saisie des Notes</title>
    <style>
        :root {
            --primary: #1e3a8a;
            --primary-hover: #1d4ed8;
            --bg-body: #f1f5f9;
            --bg-card: #ffffff;
            --text-main: #0f172a;
            --text-muted: #64748b;
            --border-color: #e2e8f0;
            --success-bg: #dcfce7;
            --success-text: #166534;
            --danger: #dc2626;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            font-family: 'Segoe UI', Roboto, Arial, sans-serif;
            background-color: var(--bg-body);
            color: var(--text-main);
            min-height: 100vh;
            display: flex;
            flex-direction: column;
        }

        .navbar {
            background: linear-gradient(135deg, #0f172a 0%, #1e3a8a 100%);
            color: #ffffff;
            padding: 16px 40px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 4px 10px rgba(15, 23, 42, 0.12);
        }

        .brand {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .brand-badge {
            background: rgba(255, 255, 255, 0.16);
            padding: 5px 11px;
            border-radius: 6px;
            font-size: 0.78rem;
            font-weight: 700;
            letter-spacing: 0.6px;
            text-transform: uppercase;
        }

        .brand-title {
            font-size: 1.15rem;
            font-weight: 600;
        }

        .logout {
            background-color: rgba(220, 38, 38, 0.18);
            color: #fecaca;
            border: 1px solid rgba(248, 113, 113, 0.45);
            padding: 8px 16px;
            border-radius: 6px;
            font-size: 0.88rem;
            font-weight: 600;
            text-decoration: none;
            transition: all 0.2s ease;
        }

        .logout:hover {
            background-color: var(--danger);
            color: #ffffff;
            border-color: var(--danger);
        }

        .container {
            flex: 1;
            max-width: 980px;
            width: 100%;
            margin: 32px auto;
            padding: 0 20px;
        }

        .card {
            background: var(--bg-card);
            border-radius: 12px;
            border: 1px solid var(--border-color);
            box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.06);
            overflow: hidden;
        }

        .card-header {
            padding: 24px 28px;
            border-bottom: 1px solid var(--border-color);
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 12px;
        }

        .card-header h2 {
            font-size: 1.4rem;
            font-weight: 700;
            color: var(--text-main);
        }

        .card-header p {
            font-size: 0.9rem;
            color: var(--text-muted);
            margin-top: 4px;
        }

        .succes {
            background-color: var(--success-bg);
            color: var(--success-text);
            border-left: 4px solid #16a34a;
            padding: 14px 20px;
            margin: 20px 28px 0 28px;
            border-radius: 6px;
            font-weight: 600;
            font-size: 0.92rem;
        }

        .filter-box {
            background-color: #f8fafc;
            padding: 20px 28px;
            border-bottom: 1px solid var(--border-color);
            display: flex;
            flex-wrap: wrap;
            gap: 20px;
            align-items: flex-end;
        }

        .filter-group {
            display: flex;
            flex-direction: column;
            gap: 6px;
            flex: 1;
            min-width: 240px;
        }

        .filter-group.session-group {
            flex: 0 0 210px;
            min-width: 180px;
        }

        .filter-group label {
            font-size: 0.78rem;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.04em;
            color: var(--text-muted);
        }

        select,
        input[type="number"] {
            padding: 10px 14px;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            font-size: 0.94rem;
            color: var(--text-main);
            background-color: #ffffff;
            transition: border-color 0.2s, box-shadow 0.2s;
        }

        select:focus,
        input[type="number"]:focus {
            outline: none;
            border-color: var(--primary-hover);
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
        }

        .card-body {
            padding: 24px 28px 28px 28px;
        }

        .table-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 14px;
        }

        .table-meta-title {
            font-size: 0.95rem;
            font-weight: 600;
            color: var(--text-main);
        }

        .badge-count {
            background-color: #e0e7ff;
            color: var(--primary);
            padding: 4px 12px;
            border-radius: 999px;
            font-size: 0.82rem;
            font-weight: 700;
        }

        .table-wrapper {
            border: 1px solid var(--border-color);
            border-radius: 8px;
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            text-align: left;
        }

        th {
            background-color: #f8fafc;
            color: var(--text-muted);
            font-size: 0.78rem;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.05em;
            padding: 13px 16px;
            border-bottom: 2px solid var(--border-color);
        }

        td {
            padding: 13px 16px;
            border-bottom: 1px solid var(--border-color);
            font-size: 0.94rem;
            vertical-align: middle;
        }

        tbody tr:last-child td {
            border-bottom: none;
        }

        tbody tr:hover {
            background-color: #f8fafc;
        }

        .col-id {
            font-family: monospace;
            color: var(--text-muted);
            font-weight: 600;
        }

        .col-nom {
            font-weight: 600;
        }

        input[type="number"].note-field {
            width: 105px;
            text-align: center;
            font-weight: 600;
            padding: 8px 10px;
        }

        .status-pill {
            display: inline-block;
            padding: 4px 10px;
            border-radius: 6px;
            font-size: 0.78rem;
            font-weight: 600;
        }

        .status-valid {
            background-color: #dcfce7;
            color: #166534;
        }

        .status-fail {
            background-color: #fee2e2;
            color: #991b1b;
        }

        .status-empty {
            background-color: #f1f5f9;
            color: #64748b;
        }

        .actions-bar {
            margin-top: 22px;
            display: flex;
            justify-content: flex-end;
        }

        button[type="submit"] {
            padding: 11px 24px;
            background-color: var(--primary);
            color: #ffffff;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-size: 0.94rem;
            font-weight: 600;
            box-shadow: 0 4px 6px -1px rgba(30, 58, 138, 0.25);
            transition: background-color 0.2s, transform 0.1s;
        }

        button[type="submit"]:hover {
            background-color: var(--primary-hover);
        }

        button[type="submit"]:active {
            transform: translateY(1px);
        }

        .empty-state {
            text-align: center;
            padding: 42px 20px;
            background-color: #f8fafc;
            border: 1px dashed #cbd5e1;
            border-radius: 8px;
            color: var(--text-muted);
        }

        .empty-state strong {
            display: block;
            color: var(--text-main);
            font-size: 1rem;
            margin-bottom: 6px;
        }
    </style>
    <script>
        window.addEventListener("pageshow", function (event) {
            if (event.persisted || (window.performance && window.performance.navigation.type === 2)) {
                window.location.reload();
            }
        });
    </script>
</head>
<body>

    <header class="navbar">
        <div class="brand">
            <span class="brand-badge">Portail Enseignant</span>
            <span class="brand-title">Université Malagasy — Gestion des Notes</span>
        </div>
        <a class="logout" href="logout">Se déconnecter</a>
    </header>

    <main class="container">
        <div class="card">
            <div class="card-header">
                <div>
                    <h2>Espace Professeur — Saisie des Notes</h2>
                    <p>Sélectionnez une matière et une session pour consulter ou enregistrer les notes des étudiants.</p>
                </div>
            </div>
            <% 
               String erreur = (String) request.getAttribute("erreur");
               if (erreur != null) { 
            %>
          <div style="background-color: #fee2e2; color: #991b1b; border-left: 4px solid #dc2626; padding: 14px 20px; margin: 20px 28px 0 28px; border-radius: 6px; font-weight: 600;">
          <%= erreur %>
           </div>
          <% } %>
          
          

            <% if ("1".equals(request.getParameter("succes"))) { %>
                <div class="succes">Les notes ont été enregistrées avec succès !</div>
            <% } %>

            <%
                List<Matiere> matieres = (List<Matiere>) request.getAttribute("matieres");
                Integer idMatiereSel = (Integer) request.getAttribute("idMatiereSelectionnee");
                String sessionSel = (String) request.getAttribute("sessionSelectionnee");
            %>

            <!-- Sélecteur de matière et de session -->
            <form action="prof-notes" method="get" class="filter-box">
                <div class="filter-group">
                    <label for="idMatiere">Matière enseignée</label>
                    <select id="idMatiere" name="idMatiere" onchange="this.form.submit()">
                        <% if (matieres != null && !matieres.isEmpty()) {
                            for (Matiere m : matieres) { %>
                                <option value="<%= m.getId() %>" <%= (idMatiereSel != null && idMatiereSel == m.getId()) ? "selected" : "" %>>
                                    S<%= m.getSemestre() %> — <%= m.getNom() %> (<%= m.getLibelleParcours() %>, Coef. <%= m.getCoefficient() %>)
                                </option>
                            <% }
                        } else { %>
                            <option value="">Aucune matière disponible</option>
                        <% } %>
                    </select>
                </div>

                <div class="filter-group session-group">
                    <label for="session">Session</label>
                    <select id="session" name="session" onchange="this.form.submit()">
                        <option value="Normale" <%= "Normale".equals(sessionSel) ? "selected" : "" %>>Normale</option>
                        <option value="Rattrapage" <%= "Rattrapage".equals(sessionSel) ? "selected" : "" %>>Rattrapage</option>
                    </select>
                </div>
            </form>

            <!-- Formulaire de saisie des notes -->
            <div class="card-body">
                <%
                    List<NoteEtudiant> etudiantsNotes = (List<NoteEtudiant>) request.getAttribute("etudiantsNotes");
                    if (etudiantsNotes != null && !etudiantsNotes.isEmpty()) {
                %>
                    <div class="table-meta">
                        <span class="table-meta-title">Liste des étudiants inscrits</span>
                        <span class="badge-count"><%= etudiantsNotes.size() %> étudiant(s)</span>
                    </div>

                    <form action="prof-notes" method="post">
                        <input type="hidden" name="idMatiere" value="<%= idMatiereSel %>">
                        <input type="hidden" name="session" value="<%= sessionSel %>">

                        <div class="table-wrapper">
                            <table>
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Nom</th>
                                        <th>Prénom</th>
                                        <th>Note (/20)</th>
                                        <th>Statut</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% for (NoteEtudiant ne : etudiantsNotes) {
                                        Double val = ne.getValeur();
                                    %>
                                        <tr>
                                            <td class="col-id">
                                                #<%= ne.getIdEtudiant() %>
                                                <input type="hidden" name="idEtudiant" value="<%= ne.getIdEtudiant() %>">
                                            </td>
                                            <td class="col-nom"><%= ne.getNom() %></td>
                                            <td><%= ne.getPrenom() %></td>
                                            <td>
                                                <input class="note-field" type="number" step="0.25" min="0" max="20"
                                                       name="note_<%= ne.getIdEtudiant() %>" placeholder="Ex: 14.5"
                                                       value="<%= val != null ? val : "" %>">
                                            </td>
                                            <td>
                                                <% if (val == null) { %>
                                                    <span class="status-pill status-empty">Non saisie</span>
                                                <% } else if (val >= 10.0) { %>
                                                    <span class="status-pill status-valid">Validé</span>
                                                <% } else { %>
                                                    <span class="status-pill status-fail">Ajourné</span>
                                                <% } %>
                                            </td>
                                        </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>

                        <div class="actions-bar">
                            <button type="submit">Enregistrer toutes les notes</button>
                        </div>
                    </form>
                <% } else { %>
                    <div class="empty-state">
                        <strong>Aucun étudiant inscrit dans le parcours de cette matière pour le moment.</strong>
                        <span>Vérifiez les inscriptions dans le parcours sélectionné ou choisissez une autre matière.</span>
                    </div>
                <% } %>
            </div>
        </div>
    </main>

    <%@include file="/WEB-INF/fichiercommun/toutfooter.jsp"%>

</body>
</html>

