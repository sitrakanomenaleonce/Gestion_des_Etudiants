package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import dao.NoteDAO;
import model.Matiere;
import model.NoteEtudiant;
import model.Utilisateur;
import model.EtudiantExeption;
import model.MatiereException;

@WebServlet("/prof-notes")
public class ProfNoteServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	private NoteDAO noteDAO = new NoteDAO();
	
	@Override
	protected void doGet(HttpServletRequest request ,HttpServletResponse response) throws ServletException,IOException {
		Utilisateur user = (Utilisateur) request.getSession().getAttribute("utilisateur");
		
		if (user == null || !"PROF".equals(user.getRole()) || user.getIdProf() == null) {
			response.sendRedirect("login");
			return;
		}
		
		try {
			List<Matiere> matieres = noteDAO.listerMatieresParProf(user.getIdProf());
			request.setAttribute("matieres",matieres);                                         //maka anlay lay matieres :matiere 
			String idMatiereStr = request.getParameter("idMatiere");
			String session = request.getParameter("session");
			
			if (session == null || session.isEmpty()) {
				session = "Normale";
		     }
			
			Integer idMatiere = null ;
			if (idMatiereStr != null && !idMatiereStr.isEmpty()) {
				idMatiere = Integer.parseInt(idMatiereStr);
			} else if (!matieres.isEmpty()) {
				idMatiere = matieres.get(0).getId();
			}
			
			  if (idMatiere != null) {
				  List<NoteEtudiant> etudiantsNotes = noteDAO.listerEtudiantsPourMatiere(idMatiere , session);
				  request.setAttribute("idMatiereSelectionnee", idMatiere);
				  request.setAttribute("sessionSelectionnee", session);
				  request.setAttribute("etudiantsNotes", etudiantsNotes);
			  }
			
			  request.getRequestDispatcher("prof-notes.jsp").forward(request, response);
	     } 
		
		catch (MatiereException e) {
			 request.setAttribute("erreur", e.getMessage());
			 request.getRequestDispatcher("prof-notes.jsp").forward(request, response);throw new ServletException("Erreur de chargement matiere ", e);
		}
		
		catch (EtudiantExeption e) {

		    request.setAttribute("erreur", e.getMessage());
		    request.getRequestDispatcher("prof-notes.jsp").forward(request, response);
		}
		
		catch (SQLException e) {
			throw new ServletException("Erreur chargement notes professeur (sql sur noteDAO)", e);
			}
   }
	
	@Override 
	protected void doPost(HttpServletRequest request , HttpServletResponse response) throws ServletException ,IOException {
		Utilisateur user = (Utilisateur) request.getSession().getAttribute("utilisateur");
		
		if(user == null || !"PROF".equals(user.getRole())) {
			response.sendRedirect("login");
			return ;
		}
		
		int idMatiere = Integer.parseInt(request.getParameter("idMatiere"));
		String session = request.getParameter("session");
		String[] idsEtudiants = request.getParameterValues("idEtudiant");
		
		try {
			if(idsEtudiants != null) {
				for(String idStr : idsEtudiants) {
					int idEtudiant = Integer.parseInt(idStr);
					String noteStr = request.getParameter(("note_" + idEtudiant));
					
					if (noteStr != null && !noteStr.trim().isEmpty()) {
						double valeur = Double.parseDouble(noteStr.trim().replace(",", "."));
						if (valeur >= 0 && valeur <= 20) {
							noteDAO.enregistrerNote(idEtudiant, idMatiere, valeur , session);
						}
					}
				}
			}
			
			response.sendRedirect("prof-notes?idMatiere=" + idMatiere+ " &session=" +session+ " &succes=1");
		}
		catch (SQLException e) {
			throw new ServletException ("Erreur d'enregistrements des notes" , e);
		}
		
		
	}
}	