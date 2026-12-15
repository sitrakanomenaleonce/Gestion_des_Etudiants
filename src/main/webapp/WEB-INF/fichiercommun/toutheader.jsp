
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<style type="text/css">
    .site-header {
        width: 100%;
        height: 82px;
        background-color: #ffffff;
        border-bottom: 1px solid #e2e8f0;
        box-shadow: 0 2px 10px rgba(15, 23, 42, 0.04);
        position: sticky;
        top: 0;
        z-index: 1000;
        font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
    }

    .site-nav {
        max-width: 1200px;
        height: 100%;
        margin: 0 auto;
        padding: 0 28px;
        display: flex;
        justify-content: space-between;
        align-items: center;
    }

    /* Bloc Logo façon Study advisor */
    .site-logo {
        display: flex;
        align-items: center;
        gap: 12px;
        text-decoration: none;
    }

    .logo-icon {
        width: 44px;
        height: 44px;
        background: linear-gradient(135deg, #0f172a 0%, #1e3a8a 100%);
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #ffffff;
        font-size: 1.35rem;
        box-shadow: 0 3px 6px rgba(30, 58, 138, 0.2);
    }

    .logo-text-group {
        display: flex;
        flex-direction: column;
        line-height: 1.15;
    }

    .logo-title {
        font-size: 1.25rem;
        font-weight: 800;
        color: #0f172a;
        letter-spacing: -0.02em;
    }

    .logo-title span {
        color: #f59e0b; /* Accent doré/orange inspiré du logo de l'image */
    }

    .logo-subtitle {
        font-size: 0.72rem;
        font-weight: 600;
        color: #64748b;
        text-transform: uppercase;
        letter-spacing: 0.06em;
    }

    /* Liens de navigation à droite */
    .site-nav-bar {
        list-style: none;
        display: flex;
        align-items: center;
        gap: 28px;
        margin: 0;
        padding: 0;
    }

    .site-nav-link {
        text-decoration: none;
        font-size: 0.94rem;
        font-weight: 500;
        color: #475569;
        transition: color 0.2s ease;
        display: flex;
        align-items: center;
        gap: 6px;
    }

    .site-nav-link:hover {
        color: #1e3a8a;
    }

    /* Lien de connexion / déconnexion discret à droite */
    .site-nav-auth {
        padding: 8px 16px;
        border-radius: 8px;
        font-weight: 600;
        font-size: 0.9rem;
        text-decoration: none;
        transition: all 0.2s ease;
    }

    .auth-login {
        color: #1e3a8a;
        background-color: #eff6ff;
        border: 1px solid #bfdbfe;
    }

    .auth-login:hover {
        background-color: #1e3a8a;
        color: #ffffff;
    }

    .auth-logout {
        color: #dc2626;
        background-color: #fef2f2;
        border: 1px solid #fecaca;
    }

    .auth-logout:hover {
        background-color: #dc2626;
        color: #ffffff;
    }
</style>

<header class="site-header">
    <nav class="site-nav">
        <!-- Logo académique -->
        <a href="<%= request.getContextPath() %>/" class="site-logo">
            <div class="logo-icon">🎓</div>
            <div class="logo-text-group">
                <span class="logo-title">Uni<span>Portail</span></span>
                <span class="logo-subtitle">Université Malagasy</span>
            </div>
        </a>

        <!-- Menu de navigation adapté à l'application étudiante -->
        <ul class="site-nav-bar">
            <li><a href="<%= request.getContextPath() %>/parcours" class="site-nav-link">Filières &amp; Parcours ▾</a></li>
            <li><a href="<%= request.getContextPath() %>/calendrier.jsp" class="site-nav-link">Calendrier universitaire</a></li>
            <li><a href="<%= request.getContextPath() %>/contact.jsp" class="site-nav-link">Scolarité &amp; Contact</a></li>
           
        </ul>
    </nav>
</header>


<%--
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>   --%> 
    
    <%--
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Title</title>
<style type="text/css">
      header {width: 100%;height: 100px; background:blue; border: 2px solid blue ;}
      nav {width: 100%;height: 100px; display:flex; justify-content: space-between; align-items:center;}
      nav .logo {width: 20%;height: auto; text-align:center ; transition: .5s; }
      nav .logo>h2:hover {color:white ;transition: .5s;}
      nav .nav-bar {width:30% ;list-style:none;display:flex; justify-content: space-between;gap:2rem; padding:0 1.5rem;}
      nav .nav-link {text-decoration:none;font-size: 20px;font-weight: 700;color:white;transition: .5s;}
      nav .nav-link:hover{ color: black;transition: .5s;} 
</style>

</head>
<body>
  <header>
   <nav>
        <nav>
            <div class="logo">
                <h2>UNIVERSITE</h2>
            </div>
            <ul class="nav-bar">
                <li><a href="" class="nav-link">Calendrier</a></li>
                <li><a href="" class="nav-link">About</a></li>
                <li><a href="" class="nav-link">Contact</a></li>
            </ul>
        </nav>  
   </nav>  
  </header>

</body>
</html>  --%>