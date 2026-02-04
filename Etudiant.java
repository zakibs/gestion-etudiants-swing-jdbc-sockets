import java.time.LocalDate;

public class Etudiant {
    private int id;
    private String prenom;
    private String nom;
    private String email;
    private LocalDate dateInscription;

    public Etudiant() {}

    public Etudiant(String prenom, String nom, String email, LocalDate dateInscription) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.dateInscription = dateInscription;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }

    @Override
    public String toString() {
        return id + "|" + prenom + "|" + nom + "|" + email + "|" + dateInscription;
    }
}