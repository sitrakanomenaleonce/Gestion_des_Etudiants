package controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dao.MatiereDAO;
import dao.ParcoursDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Matiere;
import model.MatiereException;
import model.Parcours;
import model.Utilisateur;

@WebServlet(urlPatterns = {"/ParcoursServlet", "/parcours"})
public class ParcoursServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ParcoursDAO parcoursDAO = new ParcoursDAO();
    private final MatiereDAO matiereDAO = new MatiereDAO();
    
    // Vérifie si l'utilisateur connecté est ADMIN
    private boolean estAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Utilisateur user = (Utilisateur) session.getAttribute("utilisateur");
        return (user != null && "ADMIN".equalsIgnoreCase(user.getRole()));
    }
    

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        // Accepte ?id=... ou ?idParcours=...
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            idParam = request.getParameter("idParcours");
        }

        try {
            // 1. ACTION : DELETE (Suppression d'un parcours)
            if ("delete".equals(action) && idParam != null && !idParam.trim().isEmpty()) {
            	//controle de session role si non admin
            	if (!estAdmin(request)) {
                    request.setAttribute("erreur", "Accès refusé : droits administrateur requis pour supprimer.");
                } 
            	  else {
                         int id = Integer.parseInt(idParam.trim());
                         parcoursDAO.supprimerParcours(id);
                         String msg = URLEncoder.encode("Parcours supprimé avec succès.", StandardCharsets.UTF_8);
                         response.sendRedirect(request.getContextPath() + "/parcours?succes=" + msg);
                return;
                }
            }

            // 2. ACTION : EDIT (Pré-remplissage du formulaire de modification)
            if ("edit".equals(action) && idParam != null && !idParam.trim().isEmpty()) {
            	if (!estAdmin(request)) {
                    request.setAttribute("erreur", "Accès refusé : droits administrateur requis pour modifier.");
                }
            	   else {
                int id = Integer.parseInt(idParam.trim());
                Parcours parcoursEdit = parcoursDAO.trouverParId(id);
                request.setAttribute("parcoursEdit", parcoursEdit);
            	   }
            }

            // 3. Toujours charger la liste de tous les parcours
            List<Parcours> listeParcours = parcoursDAO.listerTousLesParcours();
            request.setAttribute("listeParcours", listeParcours);

            // 4. ACTION : DETAILS ou sélection par défaut (M1-INT en priorité)
            Parcours parcoursSelectionne = null;

            if (idParam != null && !idParam.trim().isEmpty() && ("details".equals(action) || action == null)) {
                int id = Integer.parseInt(idParam.trim());
                parcoursSelectionne = parcoursDAO.trouverParId(id);
            }

            // Si aucun parcours n'est ciblé, sélectionner M1-INT par défaut (sinon le 1er de la liste)
            if (parcoursSelectionne == null && !listeParcours.isEmpty()) {
                for (Parcours p : listeParcours) {
                    if ("M1-INT".equalsIgnoreCase(p.getCode())) {
                        parcoursSelectionne = p;
                        break;
                    }
                }
                if (parcoursSelectionne == null) {
                    parcoursSelectionne = listeParcours.get(0);
                }
            }

            // 5. Charger et regrouper les matières du parcours sélectionné (S7, S8, autres)
            if (parcoursSelectionne != null) {
                List<Matiere> matieresParcours = matiereDAO.listerParParcours(parcoursSelectionne.getId());
                List<Matiere> matieresS7 = new ArrayList<>();
                List<Matiere> matieresS8 = new ArrayList<>();
                List<Matiere> autresMatieres = new ArrayList<>();

                for (Matiere m : matieresParcours) {
                    if (m.getSemestre() == 7) {
                        matieresS7.add(m);
                    } else if (m.getSemestre() == 8) {
                        matieresS8.add(m);
                    } else {
                        autresMatieres.add(m);
                    }
                }

                // Double nommage des attributs pour compatibilité totale avec la JSP
                request.setAttribute("parcoursDetails", parcoursSelectionne);
                request.setAttribute("parcoursSelectionne", parcoursSelectionne);
                request.setAttribute("matieresParcours", matieresParcours);
                request.setAttribute("matieresS7", matieresS7);
                request.setAttribute("matieresS8", matieresS8);
                request.setAttribute("autresMatieres", autresMatieres);
            }

        } catch (NumberFormatException e) {
            request.setAttribute("erreur", "Identifiant de parcours invalide.");
        } catch (MatiereException | SQLException e) {
            request.setAttribute("erreur", e.getMessage());
        }

        // Toujours renvoyer vers /parcours.jsp
        request.getRequestDispatcher("/parcours.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Bloque tout ajout ou modification si non-admin
    	 if (!estAdmin(request)) {
             request.setAttribute("erreur", "Action non autorisée : droits administrateur requis.");
             doGet(request, response);
             return;
         }

        request.setCharacterEncoding("UTF-8");

        String idParam = request.getParameter("id");
        String code = request.getParameter("code");
        String libelle = request.getParameter("libelle");

        try {
            if (idParam == null || idParam.trim().isEmpty()) {
                // AJOUT : id est vide -> on passe 0 au constructeur Parcours
                Parcours nouveauParcours = new Parcours(0, code, libelle);
                parcoursDAO.ajouterParcours(nouveauParcours);

                String msg = URLEncoder.encode("Parcours ajouté avec succès.", StandardCharsets.UTF_8);
                response.sendRedirect(request.getContextPath() + "/parcours?succes=" + msg);
            } else {
                // MODIFICATION : id est présent
                int id = Integer.parseInt(idParam.trim());
                Parcours parcoursModifie = new Parcours(id, code, libelle);
                parcoursDAO.modifierParcours(parcoursModifie);

                String msg = URLEncoder.encode("Parcours modifié avec succès.", StandardCharsets.UTF_8);
                response.sendRedirect(request.getContextPath() + "/parcours?succes=" + msg);
            }

        } catch (NumberFormatException e) {
            request.setAttribute("erreur", "Identifiant invalide lors de la soumission du formulaire.");
            doGet(request, response);
        } catch (MatiereException e) {
            // En cas d'erreur de validation, réafficher la page avec le message d'erreur
            request.setAttribute("erreur", e.getMessage());
            doGet(request, response);
        }
    }
}
