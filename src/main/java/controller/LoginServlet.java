package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import dao.UtilisateurDAO;
import model.Utilisateur;

@WebServlet(urlPatterns = {"/login", "/logout"})
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Détruire la session dès qu'on arrive sur /login ou /logout
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        // Interdire le cache de la page de login
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

  
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String motDePasse = request.getParameter("motDePasse");

        try {
            Utilisateur user = utilisateurDAO.authentifier(email, motDePasse);
            if (user != null) {
                HttpSession session = request.getSession();
                session.setAttribute("utilisateur", user);
                session.setAttribute("role", user.getRole());

                // Redirection selon le rôle
                switch (user.getRole()) {
                    case "ADMIN":
                        response.sendRedirect("etudiants");
                        break;
                    case "PROF":
                        response.sendRedirect("prof-notes");
                        break;
                    case "ETUDIANT":
                        response.sendRedirect("mon-releve");
                        break;
                }
            } else {
                request.setAttribute("erreur", "Email ou mot de passe incorrect !");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Erreur lors de la connexion", e);
        }
    }
}




///*   
/*Un petit détail important pour que le bouton « Suivant (→) » soit aussi bloqué à 100 % : */

/*Dans LoginServlet.java, lorsqu'un utilisateur déjà connecté retourne sur /login (avec la flèche Précédent) puis clique sur Suivant (→), il est normal qu'il accède à son espace tant qu'il ne s'est pas déconnecté.*/
/*En revanche, si vous voulez que le simple fait de revenir sur login.jsp déconnecte automatiquement l'utilisateur (obligeant à retaper login + mot de passe pour avancer à nouveau), ajoutez ces 3 lignes au début de doGet dans LoginServlet.java :*/
//*
//*
//*
//*
//*
//*  protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
 //       String path = request.getServletPath();
 //       if ("/logout".equals(path)) {
 //           HttpSession session = request.getSession(false);
 //           if (session != null) {
 //               session.invalidate();
 //           }
 //           response.sendRedirect("login");
 //           return;
 //       }
 //       request.getRequestDispatcher("login.jsp").forward(request, response);
 //   }
//
