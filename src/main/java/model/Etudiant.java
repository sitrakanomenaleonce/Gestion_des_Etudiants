
package model;

public class Etudiant {
    private int id;
    private String nom;
    private String prenom;
    private String filiere;
    private int age;
    private int idParcours;

    // Constructeur vide (pas de validation, donc pas de throws)
    public Etudiant() {
    }

    // Constructeur sans id (INSERT)
    public Etudiant(String nom, String prenom, String filiere, int age,int idParcours) throws EtudiantExeption {
        setNom(nom);                             
        setPrenom(prenom);                         
        setFiliere(filiere);                                       
        setAge(age);       
        setIdParcours(idParcours);
    }

    // Constructeur complet (SELECT / UPDATE)       //qui touche sur constructeur sans id touche le constructeur avec id avec this()
    public Etudiant(int id, String nom, String prenom, String filiere, int age,int idParcours) throws EtudiantExeption {
        this(nom,prenom,filiere,age,idParcours);
        //en utilisant this() au lieu de 4 setteurs
        // setNom(nom)//this.nom = nom;
        //setPrenom(prenom)//this.prenom = prenom;
        //setFiliere(nom)//this.filiere = filiere;
    	//setAge(age);   // validation via le setter
        //puis ajout id
        this.id = id;
        
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) throws EtudiantExeption 
    { this.nom = verifierTexte(nom,"Le nom"); }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) throws EtudiantExeption
    { this.prenom = verifierTexte(prenom,"Le Prénom"); }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) throws EtudiantExeption
    { this.filiere = verifierTexte(filiere,"La filière"); }

    public int getAge() { return age; }

    public void setAge(int age) throws EtudiantExeption {
        if (age < 12 || age > 50 ) {
            throw new EtudiantExeption("L'âge doit être compris entre 12ans et 50ans inserer nouveau s'il vous plait !");
        } else if (age < 0) {
            throw new EtudiantExeption("L'âge ne peut pas être négatif inserer nouveau s'il vous plait ");
        }
        this.age = age;
    }
    
    public int getIdParcours() {return idParcours;}
    public void setIdParcours(int idParcours) throws EtudiantExeption {
    	if( idParcours <= 0) {
    		throw new EtudiantExeption("IdParcours manquante");
    	}
    	this.idParcours = idParcours; 
    	}
    
    
    // Vérifie qu'un texte n'est ni null ni vide, et le nettoie
    private static String verifierTexte(String valeur, String champ) throws EtudiantExeption {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new EtudiantExeption(champ + " est obligatoire !");
        }
        return valeur.trim();
    }
    
    @Override
    public String toString() {
        return "Etudiant [id=" + id + ", nom=" + nom + ", prenom=" + prenom
                + ", filiere=" + filiere + ", age=" + age + ",idParcours=" + idParcours +"]";
    }
}


/*package model;

public class Etudiant {
    // 1. Attributs privés (miroir des 4 colonnes de la table 'etudiants')
    private int id;
    private String nom;
    private String prenom;
    private String filiere;
    private int age;

    // 2. Constructeur vide (OBLIGATOIRE pour Java EE / JSTL)
    public Etudiant() {
    }

    // 3. Constructeur sans id (utile pour l'ajout / INSERT, car l'id est auto_increment)
    public Etudiant(String nom, String prenom, String filiere,int age) {
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.age = age;
    }

    // 4. Constructeur complet (utile pour la lecture / SELECT et la modification / UPDATE)
    public Etudiant(int id, String nom, String prenom, String filiere,int age) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.age = age;
    }

    // 5. Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
    
    public int getAge() {
    	return age;
    }
    
    public void setAge(int age) throws EtudiantExeption {
    	if (age > 50) {
    		throw new EtudiantExeption ("L age n est pas defini pour un etudiant!");
    	}else if (age < 0) {
            throw new EtudiantExeption("L'âge ne peut pas être négatif !");
        }
    	
    	this.age = age ;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }
    
    
    
    //classe EtudiantException pour etudiants
    
    
    
}

*/


/* mila class user manokana sad atao ao le exception amle authentification*/


/*package model;

public class Etudiant {
	private int id;
    private String nom;
    private String prenom;
    private String filiere;
    
    Placez votre curseur juste en dessous de private String filiere; (à l'intérieur des accolades de la classe) :
1. Le constructeur vide :
	• Faites un clic droit > Source > Generate Constructors from Superclass... > Generate.
2. Les deux constructeurs avec paramètres :
	• Faites un clic droit > Source > Generate Constructor using Fields...
	• Pour le constructeur complet : laissez tout coché > Generate.
	• Répétez l'opération en décochant id > Generate (pour le constructeur sans id).
3. Tous les Getters et Setters :
	• Faites un clic droit > Source > Generate Getters and Setters...
	• Cliquez sur Select All à droite > Generate.
    
    
    
	public Etudiant() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Etudiant(int id, String nom, String prenom, String filiere) {
		super();
		this.id = id;
		this.nom = nom;
		this.prenom = prenom;
		this.filiere = filiere;
	}
	public Etudiant(String nom, String prenom, String filiere) {
		super();
		this.nom = nom;
		this.prenom = prenom;
		this.filiere = filiere;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getNom() {
		return nom;
	}
	public void setNom(String nom) {
		this.nom = nom;
	}
	public String getPrenom() {
		return prenom;
	}
	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}
	public String getFiliere() {
		return filiere;
	}
	public void setFiliere(String filiere) {
		this.filiere = filiere;
	}
}

*/




