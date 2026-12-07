<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Connexion - Portail Universitaire</title>
    <style>
        body { font-family: Arial, sans-serif; background: #004c99;  display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
        .login-box { background: white; padding: 30px; border-radius: 8px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); width: 350px; }
        h2 { text-align: center; color: #0066cc; margin-bottom: 20px; }
        input { width: 100%; padding: 10px; margin: 8px 0 15px 0; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box; }
        button { width: 100%; padding: 10px; background: #0066cc; color: white; border: none; border-radius: 4px; font-size: 16px; cursor: pointer; }
        button:hover { background: #004c99; }
        .login-box:hover { transform: scale(1.2);} 
        .erreur { background: #f8d7da; color: #721c24; padding: 10px; border-radius: 4px; margin-bottom: 15px; text-align: center; }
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
<div class="login-box">
    <h2>Portail Universitaire</h2>
    <% String erreur = (String) request.getAttribute("erreur"); %>
    <% if (erreur != null) { %>
        <div class="erreur"><%= erreur %></div>
    <% } %>
    <form action="login" method="post">
        <label>Email :</label>
        <input type="email" name="email" placeholder="ex: rakoto@gmail.com" required>
        <label>Mot de passe :</label>
        <input type="password" name="motDePasse" placeholder="••••••••" required>
        <button type="submit">Se connecter</button>
    </form>
</div>
</body>
</html>
