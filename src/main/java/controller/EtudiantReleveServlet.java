package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import dao.ReleveDAO;
import model.ReleveAnnuel;
import model.EtudiantExeption;
import model.MatiereException;
import model.Utilisateur;


@WebServlet("/mon-releve")
public class EtudiantReleveServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private ReleveDAO releveDAO = new ReleveDAO();
       
   
    public EtudiantReleveServlet() {
        super();
        // TODO Auto-generated constructor stub
    }


    @Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	Utilisateur user = (Utilisateur) request.getSession().getAttribute("utilisateur");
    	if (user == null || !"ETUDIANT".equals(user.getRole()) || user.getIdEtudiant() == null) {
    	                    response.sendRedirect("login");
                         	return;
    	}
    	try {
    		ReleveAnnuel releve = releveDAO.genererReleve(user.getIdEtudiant());
    		request.setAttribute("releve", releve);
    		request.getRequestDispatcher("mon-releve.jsp").forward(request, response);
    		}
    	 catch (MatiereException e) {
    		 request.setAttribute("erreur", e.getMessage());
     		 request.getRequestDispatcher("mon-releve.jsp").forward(request, response);
    	 }
    	
    	catch (EtudiantExeption e) {
    		request.setAttribute("erreur", e.getMessage());
    		request.getRequestDispatcher("mon-releve.jsp").forward(request, response);
    	}
    	catch (SQLException e) {
    		throw new ServletException("Erreur lors de la génération du relevé de notes", e);
    		}
	}

}
