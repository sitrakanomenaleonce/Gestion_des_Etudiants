package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;

@WebServlet("/calendrier")
public class CalendrierServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Utilisateur user = (session != null) ? (Utilisateur) session.getAttribute("utilisateur") : null;
        String role = (user != null) ? user.getRole() : "";

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
        boolean isProf = "PROF".equalsIgnoreCase(role);

        String lienAccueil = request.getContextPath() + "/index.jsp";
        if ("ETUDIANT".equalsIgnoreCase(role)) {
            lienAccueil = request.getContextPath() + "/mon-releve";
        } else if (isAdmin) {
            lienAccueil = request.getContextPath() + "/etudiants";
        } else if (isProf) {
            lienAccueil = request.getContextPath() + "/prof-notes";
        }

        request.setAttribute("lienAccueil", lienAccueil);
        request.setAttribute("isAdmin", isAdmin);
        request.setAttribute("isProf", isProf);

        request.getRequestDispatcher("/calendrier.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        Utilisateur user = (session != null) ? (Utilisateur) session.getAttribute("utilisateur") : null;
        String role = (user != null) ? user.getRole() : "";

        boolean isAdmin = "ADMIN".equalsIgnoreCase(role);
        boolean isProf = "PROF".equalsIgnoreCase(role);

        // Récupérer le type d'événement envoyé par le formulaire ("EXAMEN", "RATTRAPAGE", "ENSEIGNEMENT", etc.)
        String typeEvenement = request.getParameter("type"); 
        String action = request.getParameter("action"); // "add", "edit", "delete"

        // 1. Personne d'autre qu'ADMIN ou PROF ne peut modifier
        if (!isAdmin && !isProf) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé.");
            return;
        }

        // 2. Restrictions spécifiques au PROF
        if (isProf) {
            // Interdit de supprimer
            if ("delete".equalsIgnoreCase(action)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Un professeur ne peut pas supprimer un événement.");
                return;
            }
            // Autorisé uniquement sur EXAMEN et RATTRAPAGE
            if (!"EXAMEN".equalsIgnoreCase(typeEvenement) && !"RATTRAPAGE".equalsIgnoreCase(typeEvenement)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Un professeur ne peut gérer que les examens et rattrapages.");
                return;
            }
        }

        // Suite du traitement en base de données (ajout / modification)...
        response.sendRedirect(request.getContextPath() + "/calendrier");
    }
}
