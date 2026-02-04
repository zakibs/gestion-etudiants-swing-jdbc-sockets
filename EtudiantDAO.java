import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {
    
    public List<Etudiant> findAll() throws SQLException {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM etudiant ORDER BY id";
        
        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Etudiant e = new Etudiant();
                e.setId(rs.getInt("id"));
                e.setPrenom(rs.getString("prenom"));
                e.setNom(rs.getString("nom"));
                e.setEmail(rs.getString("email"));
                e.setDateInscription(rs.getDate("dateinscription").toLocalDate());
                etudiants.add(e);
            }
        }
        return etudiants;
    }
    
    public String insert(Etudiant etudiant) {
        String sql = "INSERT INTO etudiant (prenom, nom, email, dateinscription) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, etudiant.getPrenom());
            pstmt.setString(2, etudiant.getNom());
            pstmt.setString(3, etudiant.getEmail());
            pstmt.setDate(4, Date.valueOf(etudiant.getDateInscription()));
            
            int rows = pstmt.executeUpdate();
            return "OK";
        } catch (SQLException e) {
            return "ERREUR|" + e.getMessage();
        }
    }
    
    public List<Etudiant> search(String keyword) throws SQLException {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM etudiant WHERE prenom LIKE ? OR nom LIKE ? OR email LIKE ?";
        
        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String likeKeyword = "%" + keyword + "%";
            pstmt.setString(1, likeKeyword);
            pstmt.setString(2, likeKeyword);
            pstmt.setString(3, likeKeyword);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Etudiant e = new Etudiant();
                e.setId(rs.getInt("id"));
                e.setPrenom(rs.getString("prenom"));
                e.setNom(rs.getString("nom"));
                e.setEmail(rs.getString("email"));
                e.setDateInscription(rs.getDate("dateinscription").toLocalDate());
                etudiants.add(e);
            }
        }
        return etudiants;
    }
}