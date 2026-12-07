package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;


@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getServletPath();

        // Interdire au navigateur de garder les pages en cache
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // Si l'utilisateur va sur la page de connexion (/, /login, /login.jsp), on détruit la session
        if ("/".equals(path) || "".equals(path) || "/login".equals(path) || "/login.jsp".equals(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            chain.doFilter(req, res);
            return;
        }

        // Pour toutes les autres pages : vérifier si l'utilisateur est connecté
        HttpSession session = request.getSession(false);
        boolean estConnecte = (session != null && session.getAttribute("utilisateur") != null);

        if (!estConnecte) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        chain.doFilter(req, res);
    }
}


/*
@WebFilter(urlPatterns = {"/etudiants", "/prof-notes", "/mon-releve", "/index.jsp"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // 1. Interdire au navigateur de garder la page en cache (bloque le bouton Précédent)
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate"); // HTTP 1.1
        response.setHeader("Pragma", "no-cache"); // HTTP 1.0
        response.setDateHeader("Expires", 0); // Proxies

        // 2. Vérifier si l'utilisateur est vraiment connecté en session
        HttpSession session = request.getSession(false);
        boolean estConnecte = (session != null && session.getAttribute("utilisateur") != null);

        if (!estConnecte) {
            // S'il n'est pas connecté, renvoi obligatoire vers le vrai login
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Sinon, on le laisse accéder à la page
        chain.doFilter(req, res);
    }
}
*/