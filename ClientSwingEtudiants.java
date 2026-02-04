import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ClientSwingEtudiants extends JFrame {
    
    private final DefaultTableModel model;
    private final JTable table;
    
    private final JTextField txtPrenom = new JTextField(12);
    private final JTextField txtNom = new JTextField(12);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtDate = new JTextField(10);
    private final JTextField txtRecherche = new JTextField(14);
    
    public ClientSwingEtudiants() {
        super("Gestion des étudiants - Client Swing");
        setBounds(100, 100, 800, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Initialisation du modèle de table
        String[] cols = {"ID", "Prénom", "Nom", "Email", "Date inscription"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Lecture seule
            }
        };
        
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Panel Nord (boutons et recherche)
        JPanel panelNord = new JPanel(new FlowLayout());
        
        JButton btnImporter = new JButton("Importer");
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnRechercher = new JButton("Rechercher");
        
        panelNord.add(btnImporter);
        panelNord.add(btnAjouter);
        panelNord.add(new JLabel("Recherche:"));
        panelNord.add(txtRecherche);
        panelNord.add(btnRechercher);
        
        add(panelNord, BorderLayout.NORTH);
        
        // Panel Sud (formulaire d'ajout)
        JPanel panelSud = new JPanel(new GridLayout(2, 4, 5, 5));
        panelSud.setBorder(BorderFactory.createTitledBorder("Ajouter un étudiant"));
        
        panelSud.add(new JLabel("Prénom:"));
        panelSud.add(txtPrenom);
        panelSud.add(new JLabel("Nom:"));
        panelSud.add(txtNom);
        panelSud.add(new JLabel("Email:"));
        panelSud.add(txtEmail);
        panelSud.add(new JLabel("Date (yyyy-mm-dd):"));
        panelSud.add(txtDate);
        
        add(panelSud, BorderLayout.SOUTH);
        
        // Gestion des événements
        btnImporter.addActionListener(e -> importerListe());
        btnAjouter.addActionListener(e -> ajouterEtudiant());
        btnRechercher.addActionListener(e -> rechercherEtudiant());
        
        // Recherche sur Entrée
        txtRecherche.addActionListener(e -> rechercherEtudiant());
        
        setVisible(true);
    }
    
    private List<String[]> envoyerCommande(String commande) {
        try (java.net.Socket s = new java.net.Socket("localhost", 5000);
             java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(s.getInputStream()));
             java.io.PrintWriter out = new java.io.PrintWriter(s.getOutputStream(), true)) {
            
            out.println(commande);
            java.util.List<String[]> lignes = new java.util.ArrayList<>();
            String line;
            
            while ((line = in.readLine()) != null) {
                if (line.equals("END")) break;
                if (line.startsWith("ERREUR|")) {
                    JOptionPane.showMessageDialog(this, 
                        line.substring(7), 
                        "Erreur", 
                        JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                if (line.equals("OK")) {
                    JOptionPane.showMessageDialog(this, 
                        "Opération réussie", 
                        "Succès", 
                        JOptionPane.INFORMATION_MESSAGE);
                    return null;
                }
                lignes.add(line.split("\\|"));
            }
            return lignes;
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur de connexion au serveur: " + ex.getMessage(), 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    private void importerListe() {
        List<String[]> result = envoyerCommande("LIST");
        if (result != null) {
            // Vider le modèle
            model.setRowCount(0);
            
            // Ajouter les nouvelles lignes
            for (String[] row : result) {
                model.addRow(row);
            }
            
            JOptionPane.showMessageDialog(this, 
                result.size() + " étudiants importés", 
                "Import", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void ajouterEtudiant() {
        // Validation des champs
        if (txtPrenom.getText().trim().isEmpty() ||
            txtNom.getText().trim().isEmpty() ||
            txtEmail.getText().trim().isEmpty() ||
            txtDate.getText().trim().isEmpty()) {
            
            JOptionPane.showMessageDialog(this, 
                "Tous les champs sont obligatoires", 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validation du format de date
        try {
            LocalDate.parse(txtDate.getText(), DateTimeFormatter.ISO_DATE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, 
                "Format de date incorrect. Utilisez: yyyy-mm-dd", 
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Envoi de la commande
        String commande = String.format("ADD|%s|%s|%s|%s",
            txtPrenom.getText().trim(),
            txtNom.getText().trim(),
            txtEmail.getText().trim(),
            txtDate.getText().trim());
        
        envoyerCommande(commande);
        
        // Réinitialiser les champs
        txtPrenom.setText("");
        txtNom.setText("");
        txtEmail.setText("");
        txtDate.setText("");
        
        // Recharger la liste
        importerListe();
    }
    
    private void rechercherEtudiant() {
        String motCle = txtRecherche.getText().trim();
        if (motCle.isEmpty()) {
            importerListe(); // Afficher tout si recherche vide
            return;
        }
        
        List<String[]> result = envoyerCommande("SEARCH|" + motCle);
        if (result != null) {
            model.setRowCount(0);
            for (String[] row : result) {
                model.addRow(row);
            }
            
            JOptionPane.showMessageDialog(this, 
                result.size() + " résultats trouvés", 
                "Recherche", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClientSwingEtudiants());
    }
}