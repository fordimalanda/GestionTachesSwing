import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class main {
    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Tache> taches;
    private JTextField titreField, descriptionField;
    private JComboBox<String> prioriteCombo;

    public main() {
        taches = new ArrayList<>();
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Gestionnaire de Tâches - Java Swing");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLayout(new BorderLayout());

        JPanel topPanel = createTopPanel();
        frame.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = createCenterPanel();
        frame.add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = createBottomPanel();
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("➕ Ajouter une nouvelle tâche"));
        panel.setBackground(new Color(240, 240, 240));

        panel.add(new JLabel("Titre:"));
        titreField = new JTextField();
        panel.add(titreField);

        panel.add(new JLabel("Description:"));
        descriptionField = new JTextField();
        panel.add(descriptionField);

        panel.add(new JLabel("Priorité:"));
        String[] priorities = {"Basse", "Normale", "Haute", "Urgente"};
        prioriteCombo = new JComboBox<>(priorities);
        prioriteCombo.setSelectedIndex(1);
        panel.add(prioriteCombo);

        JButton addButton = new JButton("➕ Ajouter la tâche");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(new AddButtonListener());
        panel.add(new JLabel());
        panel.add(addButton);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columnNames = {"ID", "Titre", "Description", "Priorité", "Statut"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        table.setRowHeight(25);
        table.getColumnModel().getColumn(0).setPreferredWidth(50); 
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(250);
        table.getColumnModel().getColumn(3).setPreferredWidth(80); 
        table.getColumnModel().getColumn(4).setPreferredWidth(80); 

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📋 Liste des tâches"));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(new Color(240, 240, 240));

        JButton completeButton = new JButton("✅ Terminer");
        completeButton.setBackground(new Color(33, 150, 243));
        completeButton.setForeground(Color.WHITE);
        completeButton.addActionListener(new CompleteButtonListener());
        panel.add(completeButton);

        JButton deleteButton = new JButton("🗑️ Supprimer");
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(new DeleteButtonListener());
        panel.add(deleteButton);

        JButton refreshButton = new JButton("🔄 Actualiser");
        refreshButton.addActionListener(e -> refreshTable());
        panel.add(refreshButton);

        return panel;
    }

    private class AddButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String titre = titreField.getText().trim();
            String description = descriptionField.getText().trim();
            String priorite = (String) prioriteCombo.getSelectedItem();

            if (titre.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Le titre est obligatoire !", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Tache nouvelleTache = new Tache(titre, description, priorite);
            taches.add(nouvelleTache);

            tableModel.addRow(new Object[]{
                nouvelleTache.getId(),
                nouvelleTache.getTitre(),
                nouvelleTache.getDescription(),
                nouvelleTache.getPriorite(),
                nouvelleTache.getStatut()
            });

            titreField.setText("");
            descriptionField.setText("");
            prioriteCombo.setSelectedIndex(1);

            JOptionPane.showMessageDialog(frame, "Tâche ajoutée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private class CompleteButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Veuillez sélectionner une tâche !", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int taskId = (int) tableModel.getValueAt(selectedRow, 0);
            Tache tache = trouverTacheParId(taskId);
            
            if (tache != null) {
                tache.setStatut("Terminée");
                refreshTable();
                JOptionPane.showMessageDialog(frame, "Tâche marquée comme terminée !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private class DeleteButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(frame, "Veuillez sélectionner une tâche !", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                frame, 
                "Êtes-vous sûr de vouloir supprimer cette tâche ?", 
                "Confirmation", 
                JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {
                int taskId = (int) tableModel.getValueAt(selectedRow, 0);
                supprimerTacheParId(taskId);
                refreshTable();
                JOptionPane.showMessageDialog(frame, "Tâche supprimée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private Tache trouverTacheParId(int id) {
        for (Tache tache : taches) {
            if (tache.getId() == id) {
                return tache;
            }
        }
        return null;
    }

    private void supprimerTacheParId(int id) {
        taches.removeIf(tache -> tache.getId() == id);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Tache tache : taches) {
            tableModel.addRow(new Object[]{
                tache.getId(),
                tache.getTitre(),
                tache.getDescription(),
                tache.getPriorite(),
                tache.getStatut()
            });
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getLookAndFeel());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new main();
            }
        });
    }
}

class Tache {
    private static int compteurId = 1;
    private int id;
    private String titre;
    private String description;
    private String priorite;
    private String statut;

    public Tache(String titre, String description, String priorite) {
        this.id = compteurId++;
        this.titre = titre;
        this.description = description;
        this.priorite = priorite;
        this.statut = "En cours";
    }

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getPriorite() { return priorite; }
    public String getStatut() { return statut; }

    public void setTitre(String titre) { this.titre = titre; }
    public void setDescription(String description) { this.description = description; }
    public void setPriorite(String priorite) { this.priorite = priorite; }
    public void setStatut(String statut) { this.statut = statut; }
}