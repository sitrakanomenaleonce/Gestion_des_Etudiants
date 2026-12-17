package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Utilisateur;

@WebServlet("/contact")
public class ContactServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private void preparerContexteRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Utilisateur user = (session != null) ? (Utilisateur) session.getAttribute("utilisateur") : null;
        String role = (user != null) ? user.getRole() : "";

        String lienAccueil = request.getContextPath() + "/index.jsp";
        if ("ETUDIANT".equalsIgnoreCase(role)) {
            lienAccueil = request.getContextPath() + "/mon-releve";
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            lienAccueil = request.getContextPath() + "/etudiants";
        } else if ("PROF".equalsIgnoreCase(role)) {
            lienAccueil = request.getContextPath() + "/prof-notes";
        }

        request.setAttribute("lienAccueil", lienAccueil);
        request.setAttribute("utilisateurConnecte", user);
        request.setAttribute("isAdmin", "ADMIN".equalsIgnoreCase(role));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        preparerContexteRole(request);
        request.getRequestDispatcher("/contact.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        preparerContexteRole(request);

        String nom = request.getParameter("nom");
        String sujet = request.getParameter("sujet");
        String message = request.getParameter("message");

        if (nom != null && !nom.trim().isEmpty() && message != null && !message.trim().isEmpty()) {
            request.setAttribute("succes", "Merci " + nom + ", votre demande (« " + sujet + " ») a bien été transmise à la scolarité MIT.");
        } else {
            request.setAttribute("erreur", "Veuillez remplir tous les champs obligatoires.");
        }
        request.getRequestDispatcher("/contact.jsp").forward(request, response);
    }
}
