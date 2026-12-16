<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, model.Parcours, model.Professeur, model.Matiere" %>

<!DOCTYPE html>
<html>
<head>
      <meta charset="UTF-8">
       <title>Administration Académique</title>
       
      <style>
        body { font-family: Arial, sans-serif; margin: 30px; background: #f4f7f9; }
        .container { max-width: 950px; margin: auto; background: white; padding: 25px; border-radius:8px; box-shadow: 0 2px 6px rgba(0,0,0,0.1); }
        .nav { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #0066cc; padding-bottom: 12px; margin-bottom: 20px; }
        .nav a { text-decoration: none; font-weight: bold; margin-left: 15px; }
        .section { margin-bottom: 30px; padding: 15px; border: 1px solid #e1e6eb; border-radius: 6px; }
        h3 { margin-top: 0; color: #0066cc; }
        form { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 15px; background: #eef2f7;padding: 12px; border-radius: 5px; }
        input, select { padding: 8px; border: 1px solid #ccc; border-radius: 4px; }
        button { padding: 8px 15px; background: #0066cc; color: white; border: none; border-radius: 4px;cursor: pointer; font-weight: bold; }
         table { width: 100%; border-collapse: collapse; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
         th { background: #0066cc; color: white; }
          .del { color: #c0392b; text-decoration: none; font-weight: bold; }
         .ok { background: #d4edda; color: #155724; padding: 10px; border-radius: 4px; margin-bottom:15px; }
         .err { background: #f8d7da; color: #721c24; padding: 10px; border-radius: 4px; margin-bottom:15px; }
      </style>
      
      <script>
            window.addEventListener("pageshow", function (e) {
              if (e.persisted || (window.performance && window.performance.navigation.type === 2))
                    window.location.reload();
                   });
      </script>
</head>
<body>
 <div class="container">
      <div class="nav">
        <h2>Administration Académique</h2>
            <div>
                <a href="etudiants" style="color: #0066cc;">Gestion des Étudiants</a>
                <a href="logout" style="color: #c0392b;">Se déconnecter</a>
            </div> 
            
            <% if (request.getParameter("msg") != null) { %><div class="ok"><%= request.getParameter("msg") %></div><% } %>
            <% if (request.getParameter("err") != null) { %><div class="err"><%= request.getParameter("err") %></div><% } %>
            
            <%
                List<Parcours> parcours = (List<Parcours>) request.getAttribute("parcours");
                List<Professeur> profs = (List<Professeur>) request.getAttribute("professeurs");
                List<Matiere> matieres = (List<Matiere>) request.getAttribute("matieres");
             %>
             
           <div class="section">
              <h3>1. Parcours / Filières</h3>
              <form action="admin-academique" method="post">
                   <input type="hidden" name="type" value="parcours">
                   <input type="text" name="code" placeholder="Code (ex: RES-L1)" required>
                   <input type="text" name="libelle" placeholder="Libellé (ex: Licence 1 Réseaux)" required style="flex:1;">
                   <button type="submit">Ajouter Parcours</button>
              </form>
              <table>
                  <tr>
                     <th>ID</th>
                     <th>Code</th>
                     <th>Libellé</th>
                     <th>Action</th>
                   </tr>
                  <% if (parcours != null) for (Parcours p : parcours) { %>
                <tr>
                  <td><%= p.getId() %></td>
                  <td><%= p.getCode() %></td>
                  <td><%= p.getLibelle() %></td>
                  <td><a class="del" href="admin-academique?action=delParcours&id=<%= p.getId() %>"
                  onclick="return confirm('Supprimer ?');">Supprimer</a></td>
                </tr>
                 <% } %>
               </table>
           </div>
           
           <div class="section">
              <h3>2. Professeurs (avec création de compte)</h3>
              <form action="admin-academique" method="post">
                 <input type="hidden" name="type" value="prof">
                 <input type="text" name="nom" placeholder="Nom" required>
                 <input type="text" name="prenom" placeholder="Prénom" required>
                 <input type="text" name="specialite" placeholder="Spécialité" required>
                 <input type="email" name="email" placeholder="Email connexion" required>
                 <input type="text" name="motDePasse" placeholder="Mot de passe" required>
                  <button type="submit">Ajouter Professeur</button>
              </form>
              <table>
                  <tr>
                    <th>ID</th>
                    <th>Nom & Prénom</th>
                    <th>Spécialité</th>
                    <th>Action</th>
                   </tr>
                  <% if (profs != null) for (Professeur pr : profs) { %>
                  <tr>
                     <td><%= pr.getId() %></td>
                     <td><%= pr.getNom() %> <%= pr.getPrenom() %></td>
                     <td><%=pr.getSpecialite() %></td>
                  <td><a class="del" href="admin-academique?action=delProf&id=<%= pr.getId() %>"
                   onclick="return confirm('Supprimer ?');">Supprimer</a></td>
                   </tr>
                   <% } %>
               </table>
             </div>
             
             <div class="section">
                <h3>3. Matières par Parcours & Semestre</h3>
                <form action="admin-academique" method="post">
                   <input type="hidden" name="type" value="matiere">
                   <input type="text" name="nom" placeholder="Nom de la matière" required>
                   <input type="number" name="coefficient" placeholder="Coef." min="1" max="10" required style="width:70px;">
                      <select name="semestre" required>
                         <option value="1">Semestre 1</option>
                         <option value="2">Semestre 2</option>
                       </select>
                      <select name="idParcours" required>
                        <% if (parcours != null) for (Parcours p : parcours) { %>
                          <option value="<%= p.getId()%>"><%= p.getCode() %> - <%= p.getLibelle() %></option>
                        <% } %>
                      </select>
                      
                     <select name="idProf" required>
                        <% if (profs != null) for (Professeur pr : profs) { %>
                          <option value="<%= pr.getId()%>">Prof. <%= pr.getNom() %> <%= pr.getPrenom() %></option>
                          <% } %>
                     </select>
                    <button type="submit">Ajouter Matière</button>
                  </form>
              <table>
                     <tr>
                        <th>ID</th>
                        <th>Matière</th>
                        <th>Semestre</th>
                        <th>Coef.</th>
                        <th>Parcours & Professeur</th>
                        <th>Action</th>
                      </tr>
                  <% if (matieres != null) for (Matiere m : matieres) { %>
                 <tr>
                   <td><%= m.getId() %></td>
                   <td><%= m.getNom() %></td>
                   <td>S<%= m.getSemestre() %></td>
                   <td><%= m.getCoefficient() %></td>
                   <td><%= m.getLibelleParcours() %></td>
                   <td><a class="del" href="admin-academique?action=delMatiere&id=<%= m.getId() %>"
                    onclick="return confirm('Supprimer ?');">Supprimer</a></td>
                 </tr>
                <% } %>
               </table>
             </div>
    </div>
   </div>           
</body>
</html>