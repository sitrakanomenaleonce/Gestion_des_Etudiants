<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List, java.util.Locale, model.ReleveAnnuel, model.LigneReleve" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Mon Relevé de Notes Universitaire</title>
    
  <style>
      body { font-family: Arial, sans-serif; margin: 40px; background: #f4f7f9; }
     .container { max-width: 850px; margin: auto; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.1); }
     .top-bar { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #0066cc; padding-bottom: 15px; margin-bottom: 20px; }
     .logout { color: #c0392b; font-weight: bold; text-decoration: none; margin-left: 15px; }
     .btn-print { padding: 8px 14px; background: #27ae60; color: white; border: none; border-radius: 4px; cursor: pointer; font-weight: bold; }
     .info-etu { background: #eef2f7; padding: 15px; border-radius: 6px; margin-bottom: 25px;line-height: 1.6; }
      h3 { color: #0066cc; margin-top: 25px; }
      table { width: 100%; border-collapse: collapse; margin-top: 10px; }
      th, td { border: 1px solid #ddd; padding: 10px; text-align: left; }
      th { background: #0066cc; color: white; }
      .moy-row { background: #f0f4f8; font-weight: bold; }
      .bilan { margin-top: 30px; padding: 20px; border: 2px solid #0066cc; border-radius: 6px;background: #f9fbfd; }
      .admis { color: #27ae60; font-weight: bold; font-size: 18px; }
      .ajourne { color: #c0392b; font-weight: bold; font-size: 18px; }
       @media print { .no-print { display: none; } body { background: white; margin:0; } 
       .container { box-shadow: none; } }
</style>

   <script>
          window.addEventListener("pageshow", function (event) {
                if (event.persisted || (window.performance && window.performance.navigation.type ===2)) {
                   window.location.reload();
                                     }
                           });
   </script>
   
</head>
<body>
   <div class="container">
     <div class="top-bar">
      <h2>Relevé de Notes Universitaire</h2>
      <div class="no-print">
      <button class="btn-print" onclick="window.print()">Imprimer / PDF</button>
      <a class="logout" href="logout">Se déconnecter</a>
     </div>
   </div>
   
   <%
      ReleveAnnuel releve = (ReleveAnnuel) request.getAttribute("releve");
      if (releve != null) {
   %>

    <div class="info-etu">
       <strong>Étudiant :</strong> <%= releve.getEtudiant().getNom().toUpperCase() %> 
       <%=releve.getEtudiant().getPrenom() %><br>
       <strong>Matricule :</strong> ETU-<%= releve.getEtudiant().getId() %><br>
        <strong>Parcours :</strong> <%= releve.getLibelleParcours() %>
    </div>
    
    <!-- SEMESTRE 1 -->
   <h3>Semestre 1</h3>
     <table>
       <thead>
          <tr>
            <th>Matière</th>
            <th>Coefficient</th>
            <th>Note (/20)</th>
            <th>Points (Note × Coef)</th>
           </tr> 
        </thead>
          
           <tbody>
            <% for (LigneReleve l : releve.getNotesS1()) { %>
              <tr>
                 <td><%= l.getMatiere() %></td>
                  <td><%= l.getCoefficient() %></td>
                  <td><%= l.getNote() != null ? String.format(Locale.US, "%.2f", l.getNote()) : "En attente" %></td>
                 <td><%= l.getPoints() != null ? String.format(Locale.US, "%.2f", l.getPoints()) :"-" %></td>
              </tr>
           <% } %>
               <tr class="moy-row">
                <td colspan="3">Moyenne Semestre 1</td>
                <td><%= releve.getMoyenneS1()!= null ? String.format(Locale.US, "%.2f / 20",releve.getMoyenneS1()) : "En attente" %></td>
             </tr>
       </tbody>
    </table>
    
     <!-- SEMESTRE 2 -->
   <h3>Semestre 2</h3>
     <table>
       <thead>
          <tr>
            <th>Matière</th>
            <th>Coefficient</th>
            <th>Note (/20)</th>
            <th>Points (Note × Coef)</th>
           </tr> 
        </thead>
          
           <tbody>
            <% for (LigneReleve l : releve.getNotesS2()) { %>
              <tr>
                 <td><%= l.getMatiere() %></td>
                  <td><%= l.getCoefficient() %></td>
                  <td><%= l.getNote() != null ? String.format(Locale.US, "%.2f", l.getNote()) : "En attente" %></td>
                 <td><%= l.getPoints() != null ? String.format(Locale.US, "%.2f", l.getPoints()) :"-" %></td>
              </tr>
           <% } %>
               <tr class="moy-row">
                <td colspan="3">Moyenne Semestre 2</td>
                <td><%= releve.getMoyenneS2()!= null ? String.format(Locale.US, "%.2f / 20",releve.getMoyenneS2()) : "En attente" %></td>
             </tr>
       </tbody>
    </table>
    
    
    <!-- RÉSULTAT DE L'ANNÉE -->
   <div class="bilan">
     <h3 style="margin-top:0;">Résultat Annuel</h3>
     <p>
       <strong>Moyenne Générale Annuelle :</strong>
       <%= releve.getMoyenneAnnuelle() != null ? String.format(Locale.US, "%.2f / 20",releve.getMoyenneAnnuelle()) : "Calculable une fois les 2 semestres notés" %>
     </p>
     
    <p>
     <strong>Mention :</strong> <%= releve.getMention() %>
    </p>
    
    <p>
       <strong>Décision du Jury :</strong>
       <span class="<%= (releve.getMoyenneAnnuelle() != null && releve.getMoyenneAnnuelle()>= 10.0) ? "admis" : "ajourne" %>">
                    <%= releve.getDecision() %>
       </span>
    </p>   
   </div>
   
   <% } else { %>
        <p>Impossible de charger votre relevé de notes.</p>
         <% } %>
   </div> 

<%@include file="/WEB-INF/fichiercommun/toutfooter.jsp"%>

</body>
</html>