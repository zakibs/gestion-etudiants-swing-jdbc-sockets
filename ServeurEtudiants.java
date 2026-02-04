import java.io.*;
import java.net.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ServeurEtudiants {
    public static final int PORT = 5000;
    
    public static void main(String[] args) {
        System.out.println("Serveur en démarrage sur le port " + PORT + "...");
        try (ServerSocket server = new ServerSocket(PORT)) {
            while (true) {
                Socket client = server.accept();
                System.out.println("Client connecté: " + client.getInetAddress());
                // Traiter le client dans un thread séparé
                new Thread(() -> traiterClient(client)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private static void traiterClient(Socket client) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {
            
            EtudiantDAO dao = new EtudiantDAO();
            String line;
            
            while ((line = in.readLine()) != null) {
                if (line.equalsIgnoreCase("QUIT")) {
                    break;
                }
                
                // Traitement des commandes
                if (line.equalsIgnoreCase("LIST")) {
                    try {
                        List<Etudiant> etudiants = dao.findAll();
                        for (Etudiant e : etudiants) {
                            out.println(e.toString());
                        }
                        out.println("END");
                    } catch (SQLException e) {
                        out.println("ERREUR|Erreur base de données: " + e.getMessage());
                    }
                    
                } else if (line.startsWith("ADD|")) {
                    String[] parts = line.split("\\|");
                    if (parts.length != 5) {
                        out.println("ERREUR|Format incorrect. Utilisez: ADD|prenom|nom|email|yyyy-mm-dd");
                        continue;
                    }
                    
                    try {
                        LocalDate date = LocalDate.parse(parts[4], DateTimeFormatter.ISO_DATE);
                        Etudiant etudiant = new Etudiant(parts[1], parts[2], parts[3], date);
                        String result = dao.insert(etudiant);
                        out.println(result);
                    } catch (DateTimeParseException e) {
                        out.println("ERREUR|Format de date incorrect. Utilisez: yyyy-mm-dd");
                    }
                    
                } else if (line.startsWith("SEARCH|")) {
                    String[] parts = line.split("\\|");
                    if (parts.length != 2) {
                        out.println("ERREUR|Format incorrect. Utilisez: SEARCH|motCle");
                        continue;
                    }
                    
                    try {
                        List<Etudiant> etudiants = dao.search(parts[1]);
                        for (Etudiant e : etudiants) {
                            out.println(e.toString());
                        }
                        out.println("END");
                    } catch (SQLException e) {
                        out.println("ERREUR|Erreur base de données: " + e.getMessage());
                    }
                    
                } else {
                    out.println("ERREUR|Commande non reconnue");
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                client.close();
            } catch (IOException ignored) {}
        }
    }
}