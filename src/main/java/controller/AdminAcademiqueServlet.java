package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.sql.SQLException;
import dao.AcademiqueDAO;
import model.MatiereException;
import model.Utilisateur;


@WebServlet("/admin-academique")
public class AdminAcademiqueServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private AcademiqueDAO dao = new AcademiqueDAO();
      
	
	
    
    public AdminAcademiqueServlet() {
        super();
    }
    
    
    @Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	Utilisateur user = (Utilisateur) request.getSession().getAttribute("utilisateur");
    	if (user == null || !"ADMIN".equals(user.getRole())) {
    		response.sendRedirect("login"); 
    		return;
    	}
    	
    	String action = request.getParameter("action");
    	
    	try {
    		if ("delParcours".equals(action)){
    			dao.supprimerParcours(Integer.parseInt(request.getParameter("id"))); 
    			response.sendRedirect("admin-academique?msg=Parcours+supprime"); 
    			return; 
    			}
    		
    		if ("delProf".equals(action)){
    			dao.supprimerProfesseur(Integer.parseInt(request.getParameter("id"))); 
    			response.sendRedirect("admin-academique?msg=Professeur+supprime"); 
    			return; 
    			}
    		
    		if ("delMatiere".equals(action)) {
    			dao.supprimerMatiere(Integer.parseInt(request.getParameter("id")));
    			response.sendRedirect("admin-academique?msg=Matiere+supprimee"); 
    			return;
    			}
    		chargerDonneesEtAfficher(request, response);
    		//request.setAttribute("parcours", dao.listerParcours());
    		//request.setAttribute("professeurs", dao.listerProfesseurs());
    		//request.setAttribute("matieres", dao.listerToutesMatieres());
    		//request.getRequestDispatcher("admin-academique.jsp").forward(request, response);
    		
    	}
    	catch (MatiereException e) {
   		 request.setAttribute("erreur", e.getMessage());
    	// request.getRequestDispatcher("admin-academique.jsp").forward(request, response);
   		 try {
   			chargerDonneesEtAfficher(request, response);
   		 }catch (SQLException | MatiereException  ex) {
   			throw new ServletException("Erreur lors du rechargement des donnees", ex);
   		 }
   	    }catch (NumberFormatException e) { 
   	    	response.sendRedirect("admin-academique?err=Identifiant+invalide");
   	    }
    	catch (SQLException e) { 
    		throw new ServletException("Erreur gestion academique", e); 
    	}
	
    }

    
    
    
    
    
    
	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    
    @Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	request.setCharacterEncoding("UTF-8");
    	Utilisateur user = (Utilisateur) request.getSession().getAttribute("utilisateur");
    	
    	if (user == null || !"ADMIN".equals(user.getRole())) {
    		  response.sendRedirect("login"); 
    	      return; 
    	    }
    	
    	String type = request.getParameter("type");
    	try {
    		if ("parcours".equals(type)) {
    			String code = request.getParameter("code"); //recuperation avant trim()
    			String libelle = request.getParameter("libelle");
    			if (code == null || code.trim().isEmpty() || libelle == null || libelle.trim().isEmpty()) { 
    				response.sendRedirect("admin-academique?err=Veuillez+remplir+tous+les+champs+du+parcours");
    				return;
    			}
    			
    			   dao.ajouterParcours(code.trim(), libelle.trim());
    					   //request.getParameter("code").trim(),request.getParameter("libelle").trim());
    			}
    		    else if ("prof".equals(type)) {
    		    	String nom = request.getParameter("nom");
    		    	String prenom = request.getParameter("prenom"); 
    		    	String specialite = request.getParameter("specialite");
    		    	String email = request.getParameter("email");
    		    	String motDePasse = request.getParameter("motDePasse");
    		    	if (nom == null || nom.trim().isEmpty() || email == null || email.trim().isEmpty() || motDePasse == null || motDePasse.trim().isEmpty()) {
    		    		response.sendRedirect("admin-academique?err=Champs+obligatoires+manquants+pour+le+professeur");
    		    		return;
    		    	}
    		    	
    		    	
    				        dao.ajouterProfesseurAvecCompte(nom.trim(),prenom != null ? prenom.trim() : "",specialite != null ? specialite.trim() : "",email.trim(),motDePasse.trim());
    				           //request.getParameter("nom").trim(),
    				           //request.getParameter("prenom").trim(),
    						  // request.getParameter("specialite").trim(),
    						   //request.getParameter("email").trim(),
    						   //request.getParameter("motDePasse").trim());
    						} 
    			 else if ("matiere".equals(type)) {
    				 String nom = request.getParameter("nom");
    				 if (nom == null || nom.trim().isEmpty()) {
    					 response.sendRedirect("admin-academique?err=Le+nom+de+la+matiere+est+obligatoire");
    					 return;
    				 }
    				 
    				 String descParam = request.getParameter("description");
    	             String description = (descParam != null) ? descParam.trim() : "";
    				 
    				 dao.ajouterMatiere(
    						            nom.trim(),//request.getParameter("nom").trim(),
    									Integer.parseInt(request.getParameter("coefficient")),
    									Integer.parseInt(request.getParameter("semestre")),
    									Integer.parseInt(request.getParameter("idParcours")), 
    									Integer.parseInt(request.getParameter("idProf")),
    									description	
    											);
    			             }
    		response.sendRedirect("admin-academique?msg=Enregistrement+reussi");
    	      }
    	 catch (NumberFormatException e) {
    		 response.sendRedirect("admin-academique?err=Valeurs+numeriques+invalides+(coefficient,+semestre+ou+selection)"); 
    	 }
    	catch (SQLException e) {
    		String msgErreur = URLEncoder.encode("Erreur SQL : code ou email deja existant", StandardCharsets.UTF_8);
    		response.sendRedirect("admin-academique?err=" + msgErreur);
    		//response.sendRedirect("admin-academique?err=Erreur+SQL+(code+ou+email+deja+existant)");
	     }
    
        }
    
    
    private void chargerDonneesEtAfficher(HttpServletRequest request, HttpServletResponse response) throws SQLException,  MatiereException,ServletException, IOException {
    	request.setAttribute("parcours", dao.listerParcours()); 
    	request.setAttribute("professeurs", dao.listerProfesseurs());
    	request.setAttribute("matieres", dao.listerToutesMatieres()); 
    	request.getRequestDispatcher("admin-academique.jsp").forward(request, response);
    }
}
