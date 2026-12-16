package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import dao.AcademiqueDAO;
import model.MatiereException;
import model.Utilisateur;

/**
 * Servlet implementation class AdminAcademiqueServlet
 */
@WebServlet("/AdminAcademiqueServlet")
public class AdminAcademiqueServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private AcademiqueDAO dao = new AcademiqueDAO();
      
	
	
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AdminAcademiqueServlet() {
        super();
        // TODO Auto-generated constructor stub
    }
    
    

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
    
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
    		
    		request.setAttribute("parcours", dao.listerParcours());
    		request.setAttribute("professeurs", dao.listerProfesseurs());
    		request.setAttribute("matieres", dao.listerToutesMatieres());
    		request.getRequestDispatcher("admin-academique.jsp").forward(request, response);
    		
    	}
    	catch (MatiereException e) {
   		 request.setAttribute("erreur", e.getMessage());
    	 request.getRequestDispatcher("admin-academique.jsp").forward(request, response);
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
    			   dao.ajouterParcours(request.getParameter("code").trim(),request.getParameter("libelle").trim());
    			}
    		       else if ("prof".equals(type)) {
    				        dao.ajouterProfesseurAvecCompte(request.getParameter("nom").trim(),
    				           request.getParameter("prenom").trim(),
    						   request.getParameter("specialite").trim(), request.getParameter("email").trim(),
    						   request.getParameter("motDePasse").trim());
    						} 
    			             else if ("matiere".equals(type)) {
    							dao.ajouterMatiere(request.getParameter("nom").trim(),
    									Integer.parseInt(request.getParameter("coefficient")),
    									Integer.parseInt(request.getParameter("semestre")),
    									Integer.parseInt(request.getParameter("idParcours")), Integer.parseInt(request.getParameter("idProf")));
    			             }
    		response.sendRedirect("admin-academique?msg=Enregistrement+reussi");
    	      }
    	catch (SQLException e) {
    		response.sendRedirect("admin-academique?err=Erreur+SQL+(code+ou+email+deja+existant)");
	     }
    
        }
}
