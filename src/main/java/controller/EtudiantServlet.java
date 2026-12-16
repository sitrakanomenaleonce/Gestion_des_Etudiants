package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import dao.AcademiqueDAO;
import dao.EtudiantDAO;
import model.Etudiant;
import model.EtudiantExeption;
import model.MatiereException;

@WebServlet("/etudiants")
public class EtudiantServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private EtudiantDAO etudiantDAO = new EtudiantDAO();
	private AcademiqueDAO academiqueDAO = new AcademiqueDAO();   //pour les parcours

	public EtudiantServlet() {
		super();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String action = request.getParameter("action");
		if (action == null) {
			action = "list";
		}

		try {
			switch (action) {
			case "delete":
				int idSuppr = Integer.parseInt(request.getParameter("id"));
				etudiantDAO.supprimer(idSuppr);
				response.sendRedirect("etudiants");
				break;

			case "edit":
				int idEdit = Integer.parseInt(request.getParameter("id"));
				Etudiant etudiantExistant = etudiantDAO.trouverParId(idEdit);
				request.setAttribute("etudiantEdit", etudiantExistant);
				List<Etudiant> listeEdit = etudiantDAO.listerTout();
				request.setAttribute("listeEtudiants", listeEdit);
				request.setAttribute("listeParcours", academiqueDAO.listerParcours());   // Charge les parcours pour le <select>
				request.getRequestDispatcher("index.jsp").forward(request, response);
				break;
           

			default: // "list" ou recherche
			    String motCle = request.getParameter("recherche");
			    List<Etudiant> liste;
			    if (motCle != null && !motCle.trim().isEmpty()) {
			        liste = etudiantDAO.rechercher(motCle.trim());
			        request.setAttribute("recherche", motCle.trim());
			    } else {
			        liste = etudiantDAO.listerTout();
			    }
			    request.setAttribute("listeEtudiants", liste);
			    request.setAttribute("listeParcours", academiqueDAO.listerParcours()); //Charge les parcours pour le formulaire d'ajout
			    request.getRequestDispatcher("index.jsp").forward(request, response);
			    break;
	
	
			}
		}
		catch (MatiereException e) {
   		 request.setAttribute("erreur", e.getMessage());
   		  try {
		     	request.setAttribute("listeEtudiants", etudiantDAO.listerTout());
		     } catch (SQLException ignored) {}
		      request.getRequestDispatcher("index.jsp").forward(request, response);
		  }
		catch (SQLException e) {
			throw new ServletException("Erreur base de données dans doGet", e);
		}

		
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String idStr = request.getParameter("id");
		String nom = request.getParameter("nom");
		String prenom = request.getParameter("prenom");
		String idParcoursStr = request.getParameter("idParcours");
		String ageStr = request.getParameter("age");
		String email = request.getParameter("email"); 
		String motDePasse = request.getParameter("motDePasse");

		Etudiant etudiant = null;   // déclaré AVANT le try

		try {
			int age = Integer.parseInt(ageStr != null ? ageStr.trim() : "");   // NumberFormatException si vide ou "abc"
			int idParcours = Integer.parseInt(idParcoursStr != null ? idParcoursStr.trim() : "");  //Conversion de idParcours en entier
			if (idParcours <= 0) {                                   // Validation stricte du parcours
				throw new EtudiantExeption("Veuillez sélectionner un parcours valide !");
			}
			
			
			if (idStr == null || idStr.isEmpty()) {
				//Verification des champs de compte obligatoires a la creation
				if (email == null || email.trim().isEmpty() || motDePasse == null || motDePasse.trim().isEmpty()) {
					throw new EtudiantExeption("L'email et le mot de passe sont obligatoires pour créer le compte !");
				}
				// 5 arguments et filiere="Auto" car le DAO copie le libelle depuis parcours
				etudiant = new Etudiant(nom, prenom,"Auto", age,idParcours);
				etudiantDAO.ajouterAvecCompte(etudiant, email.trim(), motDePasse.trim());
			} else {
				int id = Integer.parseInt(idStr);
				etudiant = new Etudiant(id, nom, prenom,"Auto", age,idParcours);
				etudiantDAO.modifier(etudiant);
			}
			// Post-Redirect-Get pour éviter la double insertion au F5
			response.sendRedirect("etudiants");

		} catch (EtudiantExeption e) {
			afficherErreur(request, response, etudiant, e.getMessage());

		} catch (NumberFormatException e) {
			afficherErreur(request, response, etudiant, "L'âge et idParcours doivent être des nombres valides !");

		} 
		
		catch (SQLException e) { //Gestion propre du doublon d'adresse email (code erreur MySQL 1062)
			if (e.getErrorCode() == 1062) {
				afficherErreur(request, response, etudiant, "Erreur : cet email est déjà utilisé par un autre compte !");
			} else { 
				throw new ServletException("Erreur base de données dans doPost", e);
			}
		}
	}

	// Réaffiche le formulaire avec le message d'erreur
	private void afficherErreur(HttpServletRequest request, HttpServletResponse response,
			Etudiant etudiant, String message) throws ServletException, IOException {
		try {
			request.setAttribute("erreur", message);
			request.setAttribute("etudiantEdit", etudiant);   // peut être null
			request.setAttribute("listeEtudiants", etudiantDAO.listerTout());
			request.getRequestDispatcher("index.jsp").forward(request, response);
		} catch (SQLException e) {
			throw new ServletException("Erreur base de données", e);
		}
	}
}



/*package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import dao.EtudiantDAO;
import model.Etudiant;
import model.EtudiantExeption; */
/*
@WebServlet("/etudiants")*/

/*
public class EtudiantServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private EtudiantDAO etudiantDAO = new EtudiantDAO();

	public EtudiantServlet() {
		super();
	}
	*/

//	@Override
//	/*protected void doGet(HttpServletRequest request, HttpServletResponse response)*/
//			throws ServletException, IOException {
//		String action = request.getParameter("action");
//		if (action == null) {
//			action = "list";
//		}

	/*	try {
			switch (action) {
			case "delete":
				int idSuppr = Integer.parseInt(request.getParameter("id"));
				etudiantDAO.supprimer(idSuppr);
				response.sendRedirect("etudiants");
				break;

			case "edit":
//				int idEdit = Integer.parseInt(request.getParameter("id"));                     /* methode ray fa param atao maro */
//				Etudiant etudiantExistant = etudiantDAO.trouverParId(idEdit);
	//			request.setAttribute("etudiantEdit", etudiantExistant);
				 // On recharge aussi la liste pour l'afficher sous le formulaire
//				List<Etudiant> listeEdit = etudiantDAO.listerTout();
//				request.setAttribute("listeEtudiants", listeEdit);
//				request.getRequestDispatcher("index.jsp").forward(request, response);
	//			break;
//		*/		

		/*	default: // "list"
				List<Etudiant> liste = etudiantDAO.listerTout();
				request.setAttribute("listeEtudiants", liste);
				request.getRequestDispatcher("index.jsp").forward(request, response);
				break;
			}
		} catch (SQLException e) {
			throw new ServletException("Erreur base de données dans doGet", e);
		}
		
		 
/*	} */

/*	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String idStr = request.getParameter("id");
		String nom = request.getParameter("nom");
		String prenom = request.getParameter("prenom");
		String filiere = request.getParameter("filiere");
		String ageStr = request.getParameter("age");                 //new

		
		
		
		try {
			if (idStr == null || idStr.isEmpty()) {
				Etudiant nouvelEtudiant = new Etudiant( nom, prenom, filiere, ageStr);
				etudiantDAO.ajouter(nouvelEtudiant);
			} else {
				int id = Integer.parseInt(idStr);
				Etudiant etudiantModifie = new Etudiant();
				etudiantDAO.modifier(etudiantModifie);
			}
			 // Redirection (Pattern Post-Redirect-Get pour éviter la double insertion au F5)
			response.sendRedirect("etudiants");
		}catch (EtudiantExeption e) {                         // NOUVEAU : erreur métier
            afficherErreur(request, response, etudiant, e.getMessage());

        } catch (NumberFormatException e) {                    // NOUVEAU : âge vide ou "abc"
            afficherErreur(request, response, etudiant, "L'âge doit être un nombre entier !");

        } 
		
		catch (SQLException e) {
			throw new ServletException("Erreur base de données dans doPost", e);
		}
	}
}
*/
/* miantso anlay methode anlay dao */



//vraii do post

/*   ----------------------------------------------------------------------------------------------------- 
 * @Override
protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");

    String idStr = request.getParameter("id");
    String nom = request.getParameter("nom");
    String prenom = request.getParameter("prenom");
    String filiere = request.getParameter("filiere");
    String ageStr = request.getParameter("age");

    Etudiant etudiant = null;   // déclarée AVANT le try

    try {
        int age = Integer.parseInt(ageStr.trim());   // NumberFormatException si vide ou "abc"

        if (idStr == null || idStr.isEmpty()) {
            etudiant = new Etudiant(nom, prenom, filiere, age);
            etudiantDAO.ajouter(etudiant);
        } else {
            int id = Integer.parseInt(idStr);
            etudiant = new Etudiant(id, nom, prenom, filiere, age);
            etudiantDAO.modifier(etudiant);
        }
        response.sendRedirect("etudiants");

    } catch (EtudiantExeption e) {
        afficherErreur(request, response, etudiant, e.getMessage());

    } catch (NumberFormatException e) {
        afficherErreur(request, response, etudiant, "L'âge doit être un nombre entier !");

    } catch (SQLException e) {
        throw new ServletException("Erreur base de données dans doPost", e);
    }
}

private void afficherErreur(HttpServletRequest request, HttpServletResponse response,
                            Etudiant etudiant, String message)
        throws ServletException, IOException {
    try {
        request.setAttribute("erreur", message);
        request.setAttribute("etudiantEdit", etudiant);   // pour re-remplir le formulaire (peut être null)
        request.setAttribute("listeEtudiants", etudiantDAO.listerTout());
        request.getRequestDispatcher("index.jsp").forward(request, response);
    } catch (SQLException e) {
        throw new ServletException("Erreur base de données", e);
    }
}
 * 
 * ------------------------------------------------------------------------------------------------------------
 * 
 * 
 * 
 */



/* dopost  @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String idStr    = request.getParameter("id");
        String nom      = request.getParameter("nom");
        String prenom   = request.getParameter("prenom");
        String ageStr   = request.getParameter("age");        // NOUVEAU
        String filiere  = request.getParameter("filiere");

        Etudiant etudiant = new Etudiant();                    // constructeur vide + setters

        try {
            if (idStr != null && !idStr.isEmpty()) {
                etudiant.setId(Integer.parseInt(idStr));             //seulement pour une modification et lance EtudiantExeption si invalide
            }
            etudiant.setNom(nom);
            etudiant.setPrenom(prenom);
            etudiant.setFiliere(filiere);
            etudiant.setAge(Integer.parseInt(ageStr));         // NOUVEAU : peut lancer EtudiantExeption dans try etudian.setAge() evaluer le setterAge

            if (idStr == null || idStr.isEmpty()) {
                etudiantDAO.ajouter(etudiant);
            } else {
                etudiantDAO.modifier(etudiant);
            }
            response.sendRedirect("etudiants");                // Post-Redirect-Get

        } catch (EtudiantExeption e) {                         // NOUVEAU : erreur métier
            afficherErreur(request, response, etudiant, e.getMessage());

        } catch (NumberFormatException e) {                    // NOUVEAU : âge vide ou "abc"
            afficherErreur(request, response, etudiant, "L'âge doit être un nombre entier !");

        } catch (SQLException e) {
            throw new ServletException("Erreur base de données dans doPost", e);
        }
    }

    // NOUVEAU : renvoie vers le formulaire avec le message d'erreur
    private void afficherErreur(HttpServletRequest request, HttpServletResponse response,
                                Etudiant etudiant, String message)
            throws ServletException, IOException {
        try {
            request.setAttribute("erreur", message);
            request.setAttribute("etudiantEdit", etudiant);    // garde nom/prénom/filière saisis
            request.setAttribute("listeEtudiants", etudiantDAO.listerTout());
            request.getRequestDispatcher("index.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Erreur base de données", e);
        }
    }
}



*/




/*
 * annotation @WebServlet("/etudiants") définit l'adresse URL dans le navigateur,
 * 
 * L'adresse web (@WebServlet("/etudiants")) : C'est un surnom (une route HTTP)
 * que vous choisissez librement pour le navigateur. Quand un visiteur tape
 * .../etudiants dans son navigateur, Tomcat lit
 * l'annotation @WebServlet("/etudiants") et exécute automatiquement votre
 * classe EtudiantServlet (avec sa majuscule).
 * 
 * 
 * 
 * 
 * // doGet : Gère l'affichage de la liste, la suppression et le pré-remplissage pour modification
 * 
 *   // doPost : Gère la soumission du formulaire (Ajout ou Modification)
    @Override
 */
