/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package hospitalmanagement;

/**
 *
 * @author HP
 */
public class RegisterPatient extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RegisterPatient.class.getName());

    /**
     * Creates new form RegisterPatient
     */
    private Integer patientEnModification = null;
    public RegisterPatient() {

        initComponents();
        java.awt.Container formulaire = getContentPane();

javax.swing.JTabbedPane onglets = new javax.swing.JTabbedPane();
setContentPane(onglets);

javax.swing.JPanel panneauPatients =
        new javax.swing.JPanel(new java.awt.BorderLayout());
javax.swing.JTable tableau = new javax.swing.JTable();
tableau.setPreferredScrollableViewportSize(new java.awt.Dimension(850, 360));
panneauPatients.add(new javax.swing.JScrollPane(tableau), java.awt.BorderLayout.CENTER);

javax.swing.JButton boutonCharger = new javax.swing.JButton("Load Patients");
javax.swing.JPanel barre = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
barre.add(boutonCharger);

javax.swing.JButton boutonModifier = new javax.swing.JButton("Edit");
barre.add(boutonModifier);

boutonModifier.addActionListener(e -> {
    int ligne = tableau.getSelectedRow();

    if (ligne == -1) {
        javax.swing.JOptionPane.showMessageDialog(
                this, "Select a patient in the table.");
        return;
    }

    int ligneModele = tableau.convertRowIndexToModel(ligne);
    javax.swing.table.TableModel modele = tableau.getModel();

    patientEnModification = (Integer) modele.getValueAt(ligneModele, 0);
    txtFullName.setText(java.util.Objects.toString(modele.getValueAt(ligneModele, 1), ""));
    txtPatientAgeInput.setText(java.util.Objects.toString(modele.getValueAt(ligneModele, 2), ""));
    cmbGender.setSelectedItem(modele.getValueAt(ligneModele, 3));
    txtAddress.setText(java.util.Objects.toString(modele.getValueAt(ligneModele, 4), ""));
    txtPhone.setText(java.util.Objects.toString(modele.getValueAt(ligneModele, 5), ""));
    cmbBloodGroup.setSelectedIndex(0);

    Object groupe = modele.getValueAt(ligneModele, 6);
    if (groupe != null) {
        cmbBloodGroup.setSelectedItem(groupe);
    }

    jTextArea1.setText(java.util.Objects.toString(modele.getValueAt(ligneModele, 7), ""));
    btnRegister.setText("Save changes");
    onglets.setSelectedComponent(formulaire);
});

javax.swing.JButton boutonSortie = new javax.swing.JButton("Discharge");
javax.swing.JButton boutonSupprimer = new javax.swing.JButton("Delete");

barre.add(boutonSortie);
barre.add(boutonSupprimer);

boutonSortie.addActionListener(e -> traiterSortieOuSuppression(tableau, false));
boutonSupprimer.addActionListener(e -> traiterSortieOuSuppression(tableau, true));

javax.swing.JTextField champRecherche = new javax.swing.JTextField(16);
javax.swing.JButton boutonRecherche = new javax.swing.JButton("Search");

javax.swing.table.TableRowSorter<javax.swing.table.TableModel> tri =
        new javax.swing.table.TableRowSorter<>(tableau.getModel());
tableau.setRowSorter(tri);

tableau.addPropertyChangeListener("model", e ->
        tri.setModel(tableau.getModel()));

java.awt.event.ActionListener rechercher = e -> {
    String texte = champRecherche.getText().trim();

    if (texte.isEmpty()) {
        tri.setRowFilter(null);
        return;
    }

    
    String filtre = texte.matches("[0-9]+")
            ? "^" + texte + "$"
            : "(?iu)" + java.util.regex.Pattern.quote(texte);

    int colonne = texte.matches("[0-9]+") ? 0 : 1;
    tri.setRowFilter(javax.swing.RowFilter.regexFilter(filtre, colonne));
};

boutonRecherche.addActionListener(rechercher);
champRecherche.addActionListener(rechercher);

barre.add(new javax.swing.JLabel("Name or ID"));
barre.add(champRecherche);
barre.add(boutonRecherche);
javax.swing.JButton boutonRendezVous = new javax.swing.JButton("Appointments");
javax.swing.JButton boutonGenderStats =
    new javax.swing.JButton("Gender Statistics");

boutonGenderStats.addActionListener(e -> afficherStatistiquesGenre());

barre.add(boutonGenderStats);
barre.add(boutonRendezVous);
boutonRendezVous.addActionListener(e -> ouvrirRendezVous(tableau));
javax.swing.JButton boutonMedicaments = new javax.swing.JButton("Medications");

boutonMedicaments.addActionListener(e -> ouvrirMedicaments(tableau));

javax.swing.JButton boutonHistorique = new javax.swing.JButton("View History");

boutonHistorique.addActionListener(e -> ouvrirHistorique(tableau));

javax.swing.JButton boutonBeds = new javax.swing.JButton("Beds");

boutonBeds.addActionListener(e -> ouvrirBeds(tableau));

javax.swing.JButton boutonLibererLit = new javax.swing.JButton("Release Bed");


boutonLibererLit.addActionListener(e -> {
    int ligne = tableau.getSelectedRow();

    if (ligne < 0) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a patient first.");
        return;
    }

    int ligneModele = tableau.convertRowIndexToModel(ligne);
    int patientId = ((Number) tableau.getModel().getValueAt(ligneModele, 0)).intValue();

    int confirmation = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Release the bed for patient #" + patientId + "?\nThe patient will remain admitted.",
            "Confirm bed release",
            javax.swing.JOptionPane.YES_NO_OPTION);

    if (confirmation != javax.swing.JOptionPane.YES_OPTION) {
        return;
    }

    javax.swing.JPasswordField champ = new javax.swing.JPasswordField(20);
    int choix = javax.swing.JOptionPane.showConfirmDialog(
            this, champ, "Enter your MySQL password",
            javax.swing.JOptionPane.OK_CANCEL_OPTION,
            javax.swing.JOptionPane.PLAIN_MESSAGE);

    if (choix != javax.swing.JOptionPane.OK_OPTION) {
        champ.setText("");
        return;
    }

    char[] motDePasse = champ.getPassword();
    champ.setText("");

    String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";
    String sql = "UPDATE beds SET patient_id = NULL WHERE patient_id = ?";

    try (java.sql.Connection connexion = java.sql.DriverManager.getConnection(
                url, "root", new String(motDePasse));
         java.sql.PreparedStatement requete = connexion.prepareStatement(sql)) {

        requete.setInt(1, patientId);
        int resultat = requete.executeUpdate();

        javax.swing.JOptionPane.showMessageDialog(this, resultat == 1
                ? "Bed released. Patient #" + patientId + " remains admitted."
                : "This patient has no assigned bed.");

    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
    } finally {
        java.util.Arrays.fill(motDePasse, '\0');
    }
});

javax.swing.JButton boutonDoctors = new javax.swing.JButton("Doctors");


boutonDoctors.addActionListener(e -> {
    javax.swing.JPasswordField champ = new javax.swing.JPasswordField(20);
    int choix = javax.swing.JOptionPane.showConfirmDialog(
            this, champ, "Enter your MySQL password",
            javax.swing.JOptionPane.OK_CANCEL_OPTION,
            javax.swing.JOptionPane.PLAIN_MESSAGE);

    char[] motDePasse = champ.getPassword();
    champ.setText("");

    try {
        if (choix != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";
        String selectSql = "SELECT doctor_id, full_name, specialty, phone "
                + "FROM doctors ORDER BY full_name, doctor_id";
        String insertSql = "INSERT INTO doctors (full_name, specialty, phone) "
                + "VALUES (?, ?, ?)";

        javax.swing.table.DefaultTableModel modele =
                new javax.swing.table.DefaultTableModel(
                        new String[]{"ID", "Full name", "Specialty", "Phone"}, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        javax.swing.JTable listeDoctors = new javax.swing.JTable(modele);
        listeDoctors.setPreferredScrollableViewportSize(new java.awt.Dimension(550, 200));
        javax.swing.JScrollPane cadreDoctors = new javax.swing.JScrollPane(listeDoctors);
        Object[] boutons = {"Add Doctor", "Close"};

        try (java.sql.Connection connexion = java.sql.DriverManager.getConnection(
                url, "root", new String(motDePasse))) {

            while (true) {
                modele.setRowCount(0);

                try (java.sql.PreparedStatement requete = connexion.prepareStatement(selectSql);
                     java.sql.ResultSet lignes = requete.executeQuery()) {
                    while (lignes.next()) {
                        modele.addRow(new Object[]{
                            lignes.getInt("doctor_id"),
                            lignes.getString("full_name"),
                            lignes.getString("specialty"),
                            lignes.getString("phone")
                        });
                    }
                }

                int action = javax.swing.JOptionPane.showOptionDialog(
                        this, cadreDoctors, "Doctors",
                        javax.swing.JOptionPane.DEFAULT_OPTION,
                        javax.swing.JOptionPane.PLAIN_MESSAGE, null, boutons, boutons[1]);

                if (action != 0) {
                    return;
                }

                javax.swing.JTextField nom = new javax.swing.JTextField(20);
                javax.swing.JTextField specialite = new javax.swing.JTextField(20);
                javax.swing.JTextField telephone = new javax.swing.JTextField(20);
                Object[] champs = {
                    "Full name", nom, "Specialty", specialite, "Phone (optional)", telephone
                };

                while (javax.swing.JOptionPane.showConfirmDialog(
                        this, champs, "Add Doctor",
                        javax.swing.JOptionPane.OK_CANCEL_OPTION,
                        javax.swing.JOptionPane.PLAIN_MESSAGE) == javax.swing.JOptionPane.OK_OPTION) {

                    String nomSaisi = nom.getText().trim();
                    String specialiteSaisie = specialite.getText().trim();
                    String telephoneSaisi = telephone.getText().trim();

                    if (nomSaisi.isEmpty() || specialiteSaisie.isEmpty()
                            || nomSaisi.length() > 150 || specialiteSaisie.length() > 100
                            || telephoneSaisi.length() > 30) {
                        javax.swing.JOptionPane.showMessageDialog(this,
                                "Enter a name and specialty. Maximum lengths: "
                                + "name 150, specialty 100, phone 30.");
                        continue;
                    }

                    try (java.sql.PreparedStatement requete =
                                 connexion.prepareStatement(insertSql)) {
                        requete.setString(1, nomSaisi);
                        requete.setString(2, specialiteSaisie);
                        requete.setString(3, telephoneSaisi.isEmpty() ? null : telephoneSaisi);
                        requete.executeUpdate();
                    }
                    break;
                }
            }
        }
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
    } finally {
        java.util.Arrays.fill(motDePasse, '\0');
    }
});

javax.swing.JButton boutonAssignerDoctor = new javax.swing.JButton("Assign Doctor");


boutonAssignerDoctor.addActionListener(e -> {
    int selectedRow = tableau.getSelectedRow();

    if (selectedRow < 0) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a patient first.");
        return;
    }

    int modelRow = tableau.convertRowIndexToModel(selectedRow);
    int patientId = ((Number) tableau.getModel().getValueAt(modelRow, 0)).intValue();

    javax.swing.JPasswordField passwordField = new javax.swing.JPasswordField(20);
    int login = javax.swing.JOptionPane.showConfirmDialog(
            this, passwordField, "Enter your MySQL password",
            javax.swing.JOptionPane.OK_CANCEL_OPTION,
            javax.swing.JOptionPane.PLAIN_MESSAGE);

    char[] password = passwordField.getPassword();
    passwordField.setText("");

    try {
        if (login != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";

        try (java.sql.Connection connection = java.sql.DriverManager.getConnection(
                url, "root", new String(password))) {

            Integer currentDoctorId;
            try (java.sql.PreparedStatement query = connection.prepareStatement(
                    "SELECT doctor_id FROM patients WHERE patient_id = ?")) {
                query.setInt(1, patientId);

                try (java.sql.ResultSet rows = query.executeQuery()) {
                    if (!rows.next()) {
                        javax.swing.JOptionPane.showMessageDialog(this, "Patient record not found.");
                        return;
                    }
                    currentDoctorId = rows.getObject("doctor_id", Integer.class);
                }
            }

            javax.swing.JComboBox<String> doctorList = new javax.swing.JComboBox<>();
            java.util.List<Integer> doctorIds = new java.util.ArrayList<>();
            doctorList.addItem("Select doctor");

            String doctorSql = "SELECT doctor_id, full_name, specialty "
                    + "FROM doctors ORDER BY full_name, doctor_id";

            try (java.sql.PreparedStatement query = connection.prepareStatement(doctorSql);
                 java.sql.ResultSet rows = query.executeQuery()) {
                while (rows.next()) {
                    int doctorId = rows.getInt("doctor_id");
                    doctorIds.add(doctorId);
                    doctorList.addItem("#" + doctorId + " - " + rows.getString("full_name")
                            + " (" + rows.getString("specialty") + ")");
                }
            }

            if (doctorIds.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Add a doctor using the Doctors button first.");
                return;
            }

            doctorList.setSelectedIndex(doctorIds.indexOf(currentDoctorId) + 1);

            Object[] fields = {"Primary doctor for patient #" + patientId, doctorList};
            while (javax.swing.JOptionPane.showConfirmDialog(
                    this, fields, "Assign Doctor",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION,
                    javax.swing.JOptionPane.PLAIN_MESSAGE) == javax.swing.JOptionPane.OK_OPTION) {

                int doctorIndex = doctorList.getSelectedIndex();
                if (doctorIndex <= 0) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Select a doctor.");
                    continue;
                }

                int doctorId = doctorIds.get(doctorIndex - 1);
                if (java.util.Objects.equals(currentDoctorId, doctorId)) {
                    javax.swing.JOptionPane.showMessageDialog(
                            this, "This doctor is already assigned to the patient.");
                    return;
                }

                String updateSql = "UPDATE patients SET doctor_id = ? WHERE patient_id = ?";
                try (java.sql.PreparedStatement update = connection.prepareStatement(updateSql)) {
                    update.setInt(1, doctorId);
                    update.setInt(2, patientId);
                    int changed = update.executeUpdate();

                    javax.swing.JOptionPane.showMessageDialog(this, changed == 1
                            ? "Doctor assigned to patient #" + patientId + "."
                            : "No change was saved. Reopen Assign Doctor to check.");
                }
                return;
            }
        }
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
    } finally {
        java.util.Arrays.fill(password, '\0');
    }
});



javax.swing.JPanel entetePatients = new javax.swing.JPanel(new java.awt.BorderLayout());
entetePatients.add(barre, java.awt.BorderLayout.CENTER);
panneauPatients.add(entetePatients, java.awt.BorderLayout.NORTH);

boutonCharger.addActionListener(e -> chargerPatients(tableau));

onglets.addTab("Patients", panneauPatients);
onglets.addTab("Register Patient", formulaire);

javax.swing.JPanel panneauDashboard =
        new javax.swing.JPanel(new java.awt.BorderLayout(0, 16));
panneauDashboard.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));

javax.swing.JPanel compteurs =
        new javax.swing.JPanel(new java.awt.GridLayout(1, 3, 12, 0));

javax.swing.JLabel totalPatients = new javax.swing.JLabel(
        "—", javax.swing.SwingConstants.CENTER);
javax.swing.JLabel patientsAdmis = new javax.swing.JLabel(
        "—", javax.swing.SwingConstants.CENTER);
javax.swing.JLabel patientsSortis = new javax.swing.JLabel(
        "—", javax.swing.SwingConstants.CENTER);

String[] titres = {"Total Patients", "Admitted Patients", "Discharged Patients"};
javax.swing.JLabel[] valeurs = {totalPatients, patientsAdmis, patientsSortis};

for (int i = 0; i < titres.length; i++) {
    javax.swing.JPanel carte = new javax.swing.JPanel(
            new java.awt.BorderLayout());
    carte.setBorder(javax.swing.BorderFactory.createTitledBorder(titres[i]));
    carte.setPreferredSize(new java.awt.Dimension(170, 100));
    valeurs[i].setFont(valeurs[i].getFont().deriveFont(java.awt.Font.BOLD, 30f));
    carte.add(valeurs[i], java.awt.BorderLayout.CENTER);
    compteurs.add(carte);
}

javax.swing.JButton boutonStatistiques =
        new javax.swing.JButton("Refresh Statistics");
javax.swing.JPanel actionsDashboard =
        new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
actionsDashboard.add(boutonStatistiques);

panneauDashboard.add(compteurs, java.awt.BorderLayout.NORTH);
panneauDashboard.add(actionsDashboard, java.awt.BorderLayout.CENTER);
onglets.addTab("Dashboard", panneauDashboard);

boutonStatistiques.addActionListener(e -> {
    String sql = "SELECT COUNT(*) AS total, "
            + "COUNT(*) - COUNT(discharge_date) AS admitted, "
            + "COUNT(discharge_date) AS discharged "
            + "FROM patients";

    try (java.sql.Connection connexion = ouvrirConnexion();
         java.sql.PreparedStatement requete = connexion.prepareStatement(sql);
         java.sql.ResultSet resultat = requete.executeQuery()) {

        if (resultat.next()) {
            totalPatients.setText(Long.toString(resultat.getLong("total")));
            patientsAdmis.setText(Long.toString(resultat.getLong("admitted")));
            patientsSortis.setText(Long.toString(resultat.getLong("discharged")));
        }
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(
                this, "MySQL error: " + ex.getMessage(),
                "Dashboard error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
});
onglets.setSelectedIndex(1);
pack();
    }
    
    private void afficherStatistiquesGenre() {

    String sql = "SELECT gender, COUNT(*) AS total "
               + "FROM patients GROUP BY gender";

    int female = 0;
    int male = 0;
    int notSpecified = 0;
    int others = 0;

    try (java.sql.Connection connexion = ouvrirConnexion();
         java.sql.PreparedStatement ps = connexion.prepareStatement(sql);
         java.sql.ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            String genre = rs.getString("gender");

            if (genre == null || genre.isBlank()
                    || genre.equalsIgnoreCase("Not Specified")) {
                notSpecified += rs.getInt("total");
            } else if (genre.equalsIgnoreCase("Female")) {
                female += rs.getInt("total");
            } else if (genre.equalsIgnoreCase("Male")) {
                male += rs.getInt("total");
            } else {
                others += rs.getInt("total");
            }
        }

        javax.swing.JOptionPane.showMessageDialog(
            this,
            "PATIENT GENDER STATISTICS\n\n"
            + "Female: " + female + "\n"
            + "Male: " + male + "\n"
            + "Not Specified: " + notSpecified + "\n"
            + "Others: " + others,
            "Gender Statistics",
            javax.swing.JOptionPane.INFORMATION_MESSAGE
        );

    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(
            this, "Database error: " + ex.getMessage()
        );
    }
}
    
private void traiterSortieOuSuppression(javax.swing.JTable tableau, boolean supprimer) {

    int ligne = tableau.getSelectedRow();

    if (ligne < 0) {
        javax.swing.JOptionPane.showMessageDialog(
                this, "Select a patient in the table.");
        return;
    }

    int ligneModele = tableau.convertRowIndexToModel(ligne);

    int patientId = ((Number) tableau.getModel()
            .getValueAt(ligneModele, 0)).intValue();

    String message = supprimer
            ? "Permanently delete patient #" + patientId
              + ", including their history and appointments?"
            : "Discharge patient #" + patientId + "?";

    int confirmation = javax.swing.JOptionPane.showConfirmDialog(
            this,
            message,
            supprimer ? "Confirm deletion" : "Confirm discharge",
            javax.swing.JOptionPane.YES_NO_OPTION);

    if (confirmation != javax.swing.JOptionPane.YES_OPTION) {
        return;
    }

    String sql = supprimer
            ? "DELETE FROM patients WHERE patient_id = ? AND discharge_date IS NOT NULL"
            : "UPDATE patients SET discharge_date = CURRENT_TIMESTAMP "
              + "WHERE patient_id = ? AND discharge_date IS NULL";

    try (java.sql.Connection connexion = ouvrirConnexion()) {

        connexion.setAutoCommit(false);

        try {

            int lignesModifiees;

            try (java.sql.PreparedStatement requete =
                    connexion.prepareStatement(sql)) {

                requete.setInt(1, patientId);
                lignesModifiees = requete.executeUpdate();
            }

            if (lignesModifiees == 0) {
                connexion.rollback();

                javax.swing.JOptionPane.showMessageDialog(
                        this,
                        supprimer
                        ? "Discharge the patient first. The record may also have been deleted already."
                        : "This patient is already discharged or the record no longer exists.");

                return;
            }

            if (!supprimer) {

                String historique = "INSERT INTO patient_history "
                        + "(patient_id, action_name, diagnosis_notes) "
                        + "SELECT patient_id, 'Discharged', diagnosis_notes "
                        + "FROM patients WHERE patient_id = ?";

                try (java.sql.PreparedStatement requete =
                        connexion.prepareStatement(historique)) {

                    requete.setInt(1, patientId);
                    requete.executeUpdate();
                }

                String libererLit =
                        "UPDATE beds SET patient_id = NULL WHERE patient_id = ?";

                try (java.sql.PreparedStatement requete =
                        connexion.prepareStatement(libererLit)) {

                    requete.setInt(1, patientId);
                    requete.executeUpdate();
                }
            }

            connexion.commit();

        } catch (java.sql.SQLException ex) {

            connexion.rollback();
            throw ex;
        }

    } catch (java.sql.SQLException ex) {

        javax.swing.JOptionPane.showMessageDialog(
                this, "MySQL error: " + ex.getMessage());
        return;
    }

    if (supprimer) {
        ((javax.swing.table.DefaultTableModel)
                tableau.getModel()).removeRow(ligneModele);
    }

    javax.swing.JOptionPane.showMessageDialog(
            this,
            "Patient #" + patientId
            + (supprimer ? " deleted." : " discharged."));
    
    
}

private void ouvrirRendezVous(javax.swing.JTable patients) {
    int ligne = patients.getSelectedRow();

    if (ligne < 0) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a patient first.");
        return;
    }

    int ligneModele = patients.convertRowIndexToModel(ligne);
    int patientId = ((Number) patients.getModel()
            .getValueAt(ligneModele, 0)).intValue();

    String selectSql = "SELECT appointment_id, appointment_at, reason, status "
            + "FROM appointments WHERE patient_id = ? ORDER BY appointment_at";

    try (java.sql.Connection connexion = ouvrirConnexion()) {
    javax.swing.table.DefaultTableModel modele =
            new javax.swing.table.DefaultTableModel(
                    new String[]{"ID", "Date and time", "Reason", "Status"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    javax.swing.JTable rendezVous = new javax.swing.JTable(modele);
    rendezVous.setSelectionMode(
            javax.swing.ListSelectionModel.SINGLE_SELECTION);
    rendezVous.setPreferredScrollableViewportSize(
            new java.awt.Dimension(600, 200));

    Object[] actions = {
        "Schedule", "Complete", "Cancel appointment", "Close"
    };

    while (true) {
        modele.setRowCount(0);

        try (java.sql.PreparedStatement requete =
                     connexion.prepareStatement(selectSql)) {
            requete.setInt(1, patientId);

            try (java.sql.ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    modele.addRow(new Object[]{
                        resultat.getInt("appointment_id"),
                        resultat.getString("appointment_at"),
                        resultat.getString("reason"),
                        resultat.getString("status")
                    });
                }
            }
        }

        int action = javax.swing.JOptionPane.showOptionDialog(
                this, new javax.swing.JScrollPane(rendezVous),
                "Appointments for patient #" + patientId,
                javax.swing.JOptionPane.DEFAULT_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE,
                null, actions, actions[3]);

        if (action < 0 || action == 3) {
            return;
        }

        if (action == 0) {
            javax.swing.JTextField date = new javax.swing.JTextField(20);
            javax.swing.JTextField motif = new javax.swing.JTextField(20);

            Object[] champs = {
                "Date and time (yyyy-MM-dd HH:mm)", date,
                "Reason", motif
            };

            int ok = javax.swing.JOptionPane.showConfirmDialog(
                    this, champs, "Schedule appointment",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION);

            if (ok != javax.swing.JOptionPane.OK_OPTION) {
                continue;
            }

            java.time.LocalDateTime dateRendezVous;

            try {
                dateRendezVous = java.time.LocalDateTime.parse(
                        date.getText().trim().replace(' ', 'T'));
            } catch (java.time.format.DateTimeParseException ex) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Use this format: 2026-12-01 09:30");
                continue;
            }

            String raison = motif.getText().trim();

            if (raison.isEmpty() || raison.length() > 255) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Enter a reason of 1 to 255 characters.");
                continue;
            }

            String insertSql = "INSERT INTO appointments "
                    + "(patient_id, appointment_at, reason) VALUES (?, ?, ?)";

            try (java.sql.PreparedStatement requete =
                         connexion.prepareStatement(insertSql)) {
                requete.setInt(1, patientId);
                requete.setObject(2, dateRendezVous);
                requete.setString(3, raison);
                requete.executeUpdate();
            }

            continue;
        }

        int selection = rendezVous.getSelectedRow();

        if (selection < 0) {
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Select an appointment first.");
            continue;
        }

        int idRendezVous =
                ((Number) modele.getValueAt(selection, 0)).intValue();

        String statut = action == 1 ? "Completed" : "Cancelled";

        String updateSql = "UPDATE appointments SET status = ? "
                + "WHERE appointment_id = ? AND patient_id = ? "
                + "AND status = 'Scheduled'";

        try (java.sql.PreparedStatement requete =
                     connexion.prepareStatement(updateSql)) {
            requete.setString(1, statut);
            requete.setInt(2, idRendezVous);
            requete.setInt(3, patientId);

            if (requete.executeUpdate() == 0) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Only scheduled appointments can be changed.");
            }
        }
    }

} catch (java.sql.SQLException ex) {
    javax.swing.JOptionPane.showMessageDialog(
            this, "MySQL error: " + ex.getMessage());
}
}
     private void ouvrirMedicaments(javax.swing.JTable patients) {
    int ligne = patients.getSelectedRow();
    if (ligne < 0) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a patient first.");
        return;
    }

    int ligneModele = patients.convertRowIndexToModel(ligne);
    int patientId = ((Number) patients.getModel()
            .getValueAt(ligneModele, 0)).intValue();

    javax.swing.JPasswordField champ = new javax.swing.JPasswordField(20);
    int choix = javax.swing.JOptionPane.showConfirmDialog(
            this, champ, "Enter your MySQL password",
            javax.swing.JOptionPane.OK_CANCEL_OPTION,
            javax.swing.JOptionPane.PLAIN_MESSAGE);
    if (choix != javax.swing.JOptionPane.OK_OPTION) {
        return;
    }

    char[] motDePasse = champ.getPassword();
    champ.setText("");

    String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";
    String selectSql = "SELECT medication_name, dosage, duration, recorded_at "
            + "FROM prescriptions WHERE patient_id = ? "
            + "ORDER BY prescription_id DESC";

    try (java.sql.Connection connexion = java.sql.DriverManager.getConnection(
            url, "root", new String(motDePasse))) {

        javax.swing.table.DefaultTableModel modele =
                new javax.swing.table.DefaultTableModel(
                        new String[]{"Medication", "Dosage", "Duration", "Recorded at"}, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        javax.swing.JTable medicaments = new javax.swing.JTable(modele);
        medicaments.setPreferredScrollableViewportSize(new java.awt.Dimension(600, 200));
        javax.swing.JScrollPane liste = new javax.swing.JScrollPane(medicaments);
        Object[] boutons = {"Add medication", "Close"};

        while (true) {
            modele.setRowCount(0);

            try (java.sql.PreparedStatement requete = connexion.prepareStatement(selectSql)) {
                requete.setInt(1, patientId);
                try (java.sql.ResultSet lignes = requete.executeQuery()) {
                    while (lignes.next()) {
                        modele.addRow(new Object[]{
                            lignes.getString("medication_name"),
                            lignes.getString("dosage"),
                            lignes.getString("duration"),
                            lignes.getString("recorded_at")
                        });
                    }
                }
            }

            int action = javax.swing.JOptionPane.showOptionDialog(
                    this, liste, "Medications for patient #" + patientId,
                    javax.swing.JOptionPane.DEFAULT_OPTION,
                    javax.swing.JOptionPane.PLAIN_MESSAGE, null, boutons, boutons[1]);

            if (action != 0) {
                return;
            }

            javax.swing.JTextField nom = new javax.swing.JTextField(20);
            javax.swing.JTextField posologie = new javax.swing.JTextField(20);
            javax.swing.JTextField duree = new javax.swing.JTextField(20);
            Object[] champs = {"Medication name", nom, "Dosage", posologie, "Duration", duree};

            while (javax.swing.JOptionPane.showConfirmDialog(
                    this, champs, "Add medication",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION,
                    javax.swing.JOptionPane.PLAIN_MESSAGE) == javax.swing.JOptionPane.OK_OPTION) {

                String nomSaisi = nom.getText().trim();
                String doseSaisie = posologie.getText().trim();
                String dureeSaisie = duree.getText().trim();

                if (nomSaisi.isEmpty() || doseSaisie.isEmpty() || dureeSaisie.isEmpty()
                        || nomSaisi.length() > 150 || doseSaisie.length() > 120
                        || dureeSaisie.length() > 80) {
                    javax.swing.JOptionPane.showMessageDialog(this,
                            "Fill in all fields. Maximum lengths: 150, 120 and 80 characters.");
                    continue;
                }

                String insertSql = "INSERT INTO prescriptions "
                        + "(patient_id, medication_name, dosage, duration) VALUES (?, ?, ?, ?)";
                try (java.sql.PreparedStatement requete = connexion.prepareStatement(insertSql)) {
                    requete.setInt(1, patientId);
                    requete.setString(2, nomSaisi);
                    requete.setString(3, doseSaisie);
                    requete.setString(4, dureeSaisie);
                    requete.executeUpdate();
                }
                break;
            }
        }

    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
    } finally {
        java.util.Arrays.fill(motDePasse, '\0');
    }
}
     private void ouvrirHistorique(javax.swing.JTable patients) {
    int ligne = patients.getSelectedRow();
    if (ligne < 0) {
        javax.swing.JOptionPane.showMessageDialog(this, "Select a patient first.");
        return;
    }

    // Récupère le bon dossier même si Search filtre le tableau.
    int ligneModele = patients.convertRowIndexToModel(ligne);
    int patientId = ((Number) patients.getModel()
            .getValueAt(ligneModele, 0)).intValue();

    javax.swing.JPasswordField champ = new javax.swing.JPasswordField(20);
    int choix = javax.swing.JOptionPane.showConfirmDialog(
            this, champ, "Enter your MySQL password",
            javax.swing.JOptionPane.OK_CANCEL_OPTION,
            javax.swing.JOptionPane.PLAIN_MESSAGE);

    if (choix != javax.swing.JOptionPane.OK_OPTION) {
        return;
    }

    char[] motDePasse = champ.getPassword();
    champ.setText("");

    String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";
    String sql = "SELECT event_date, action_name, diagnosis_notes "
            + "FROM patient_history WHERE patient_id = ? "
            + "ORDER BY history_id DESC";

    StringBuilder historique = new StringBuilder();

    try (java.sql.Connection connexion = java.sql.DriverManager.getConnection(
                 url, "root", new String(motDePasse));
         java.sql.PreparedStatement requete = connexion.prepareStatement(sql)) {

        requete.setInt(1, patientId);

        try (java.sql.ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                historique.append(lignes.getString("event_date"))
                        .append("  |  ")
                        .append(lignes.getString("action_name"))
                        .append("\n");

                String notes = lignes.getString("diagnosis_notes");
                if (notes != null && !notes.isBlank()) {
                    historique.append(notes).append("\n");
                }
                historique.append("\n");
            }
        }
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
        return;
    } finally {
        java.util.Arrays.fill(motDePasse, '\0');
    }

    String contenu = historique.length() == 0
            ? "No history recorded for this patient."
            : historique.toString();

    javax.swing.JTextArea zone = new javax.swing.JTextArea(contenu, 14, 50);
    zone.setEditable(false);
    zone.setLineWrap(true);
    zone.setWrapStyleWord(true);
    zone.setCaretPosition(0);

    javax.swing.JOptionPane.showMessageDialog(
            this, new javax.swing.JScrollPane(zone),
            "History for patient #" + patientId,
            javax.swing.JOptionPane.INFORMATION_MESSAGE);
}
     private void ouvrirBeds(javax.swing.JTable patients) {
    int ligne = patients.getSelectedRow();
    Integer patientId = ligne < 0 ? null : ((Number) patients.getModel()
            .getValueAt(patients.convertRowIndexToModel(ligne), 0)).intValue();

    javax.swing.JPasswordField champ = new javax.swing.JPasswordField(20);
    int choix = javax.swing.JOptionPane.showConfirmDialog(
            this, champ, "Enter your MySQL password",
            javax.swing.JOptionPane.OK_CANCEL_OPTION,
            javax.swing.JOptionPane.PLAIN_MESSAGE);
    if (choix != javax.swing.JOptionPane.OK_OPTION) {
        return;
    }

    char[] motDePasse = champ.getPassword();
    champ.setText("");
    String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";

    try (java.sql.Connection connexion = java.sql.DriverManager.getConnection(
            url, "root", new String(motDePasse))) {

        javax.swing.table.DefaultTableModel modele =
                new javax.swing.table.DefaultTableModel(
                        new String[]{"Bed", "Status", "Patient"}, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        javax.swing.JTable lits = new javax.swing.JTable(modele);
        lits.setPreferredScrollableViewportSize(new java.awt.Dimension(480, 150));
        javax.swing.JScrollPane liste = new javax.swing.JScrollPane(lits);
        Object[] boutons = {"Assign selected bed", "Close"};

        String selectSql = "SELECT b.bed_id, b.bed_number, b.patient_id, p.full_name "
                + "FROM beds b LEFT JOIN patients p ON p.patient_id = b.patient_id "
                + "ORDER BY b.bed_number";

        while (true) {
            modele.setRowCount(0);
            java.util.List<Integer> idsLits = new java.util.ArrayList<>();
            java.util.List<Boolean> disponibles = new java.util.ArrayList<>();

            try (java.sql.PreparedStatement requete = connexion.prepareStatement(selectSql);
                 java.sql.ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    boolean libre = resultat.getObject("patient_id") == null;
                    idsLits.add(resultat.getInt("bed_id"));
                    disponibles.add(libre);
                    modele.addRow(new Object[]{
                        resultat.getString("bed_number"),
                        libre ? "Available" : "Occupied",
                        resultat.getString("full_name")
                    });
                }
            }

            String titre = patientId == null ? "Beds" : "Beds for patient #" + patientId;
            int action = javax.swing.JOptionPane.showOptionDialog(
                    this, liste, titre, javax.swing.JOptionPane.DEFAULT_OPTION,
                    javax.swing.JOptionPane.PLAIN_MESSAGE, null, boutons, boutons[1]);

            if (action != 0) {
                return;
            }

            int selection = lits.getSelectedRow();
            if (patientId == null || selection < 0) {
                javax.swing.JOptionPane.showMessageDialog(
                        this, "Select a patient in Patients and an available bed here.");
                continue;
            }

            if (!disponibles.get(selection)) {
                javax.swing.JOptionPane.showMessageDialog(this, "This bed is occupied.");
                continue;
            }

            String verifierPatient = "SELECT patient_id FROM patients "
                    + "WHERE patient_id = ? AND discharge_date IS NULL FOR UPDATE";
            String assignerLit = "UPDATE beds SET patient_id = ? "
                    + "WHERE bed_id = ? AND patient_id IS NULL";

            connexion.setAutoCommit(false);
            try {
                try (java.sql.PreparedStatement requete =
                             connexion.prepareStatement(verifierPatient)) {
                    requete.setInt(1, patientId);
                    try (java.sql.ResultSet resultat = requete.executeQuery()) {
                        if (!resultat.next()) {
                            connexion.rollback();
                            javax.swing.JOptionPane.showMessageDialog(
                                    this, "The patient must be admitted to receive a bed.");
                            continue;
                        }
                    }
                }

                try (java.sql.PreparedStatement requete = connexion.prepareStatement(assignerLit)) {
                    requete.setInt(1, patientId);
                    requete.setInt(2, idsLits.get(selection));
                    if (requete.executeUpdate() == 0) {
                        connexion.rollback();
                        javax.swing.JOptionPane.showMessageDialog(
                                this, "The bed is no longer available.");
                        continue;
                    }
                }

                connexion.commit();
            } catch (java.sql.SQLException ex) {
                connexion.rollback();
                if (ex.getErrorCode() == 1062) {
                    javax.swing.JOptionPane.showMessageDialog(
                            this, "This patient already has a bed.");
                } else {
                    throw ex;
                }
            } finally {
                connexion.setAutoCommit(true);
            }
        }

    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
    } finally {
        java.util.Arrays.fill(motDePasse, '\0');
    }
}
     
     private java.sql.Connection ouvrirConnexion() throws java.sql.SQLException {
    String user = System.getenv("HOSPITAL_DB_USER");
    String password = System.getenv("HOSPITAL_DB_PASSWORD");

    if (user == null || user.isBlank() || password == null) {
        throw new java.sql.SQLException(
                "Set HOSPITAL_DB_USER and HOSPITAL_DB_PASSWORD in Windows, "
                + "then restart NetBeans.");
    }

    return java.sql.DriverManager.getConnection(
            "jdbc:mysql://127.0.0.1:3306/hospital_patient_db",
            user,
            password
    );
}

    private void chargerPatients(javax.swing.JTable tableau) {
    String sql = "SELECT patient_id, full_name, age, gender, address, phone, "
            + "blood_group, diagnosis_notes FROM patients ORDER BY patient_id DESC";

    String[] colonnes = {
        "ID", "Full name", "Age", "Gender", "Address",
        "Phone", "Blood group", "Diagnosis notes"
    };

    javax.swing.table.DefaultTableModel modele =
            new javax.swing.table.DefaultTableModel(colonnes, 0) {
                @Override
                public boolean isCellEditable(int ligne, int colonne) {
                    return false;
                }
            };

    try (java.sql.Connection connexion = ouvrirConnexion();
         java.sql.PreparedStatement requete = connexion.prepareStatement(sql);
         java.sql.ResultSet resultat = requete.executeQuery()) {

        while (resultat.next()) {
            modele.addRow(new Object[]{
                resultat.getInt("patient_id"),
                resultat.getString("full_name"),
                resultat.getInt("age"),
                resultat.getString("gender"),
                resultat.getString("address"),
                resultat.getString("phone"),
                resultat.getString("blood_group"),
                resultat.getString("diagnosis_notes")
            });
        }

        tableau.setModel(modele);

    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblFullName = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        lblAge = new javax.swing.JLabel();
        txtPatientAgeInput = new javax.swing.JTextField();
        lblGender = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cmbGender = new javax.swing.JComboBox<>();
        lblAddress = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        lblPhone = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        lblBloodGroup = new javax.swing.JLabel();
        cmbBloodGroup = new javax.swing.JComboBox<>();
        lblDiagnosisNotes = new javax.swing.JLabel();
        txtDiagnosisNotes = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        btnRegister = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblFullName.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFullName.setText("full name");

        lblAge.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAge.setText("Age");

        txtPatientAgeInput.addActionListener(this::txtPatientAgeInputActionPerformed);

        lblGender.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblGender.setText("Gender");

        cmbGender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Gender", "Female", "Male", "Other", "Not specified" }));
        cmbGender.addActionListener(this::cmbGenderActionPerformed);

        lblAddress.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAddress.setText("Address");

        txtAddress.addActionListener(this::txtAddressActionPerformed);

        lblPhone.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPhone.setText("Phone");

        lblBloodGroup.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBloodGroup.setText("Blood Group");

        cmbBloodGroup.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "0+", "0-" }));

        lblDiagnosisNotes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDiagnosisNotes.setText("Diagnostic notes");

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        txtDiagnosisNotes.setViewportView(jTextArea1);

        btnRegister.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnRegister.setText("Register");
        btnRegister.addActionListener(this::btnRegisterActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblDiagnosisNotes)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtDiagnosisNotes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(lblBloodGroup)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cmbBloodGroup, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(lblPhone)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtPhone))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel4)
                                        .addComponent(lblAddress))
                                    .addGap(18, 18, 18)
                                    .addComponent(txtAddress))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(lblGender)
                                    .addGap(18, 18, 18)
                                    .addComponent(cmbGender, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                            .addComponent(lblFullName)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(lblAge)
                                            .addGap(36, 36, 36)))
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtPatientAgeInput))))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(147, 147, 147)
                        .addComponent(btnRegister)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFullName)
                    .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPatientAgeInput, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAge))
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblGender)
                    .addComponent(cmbGender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAddress)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPhone))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBloodGroup)
                    .addComponent(cmbBloodGroup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDiagnosisNotes)
                    .addComponent(txtDiagnosisNotes, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnRegister)
                .addContainerGap(36, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtPatientAgeInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPatientAgeInputActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPatientAgeInputActionPerformed

    private void cmbGenderActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbGenderActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbGenderActionPerformed

    private void txtAddressActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAddressActionPerformed

    
        // Pressing Enter in Address does not save the patient.
    }

    private void savePatient() {
        String fullName = txtFullName.getText().trim();
        if (fullName.isEmpty() || cmbGender.getSelectedIndex() <= 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Enter the full name and select a gender.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(txtPatientAgeInput.getText().trim());
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Enter a whole-number age from 0 to 130.");
            return;
        }
        if (age < 0 || age > 130) {
            javax.swing.JOptionPane.showMessageDialog(this, "Enter a whole-number age from 0 to 130.");
            return;
        }

        String gender = (String) cmbGender.getSelectedItem();
        String address = txtAddress.getText().trim();
        String phone = txtPhone.getText().trim();
        String notes = jTextArea1.getText().trim();
        String bloodGroup = cmbBloodGroup.getSelectedIndex() > 0
                ? (String) cmbBloodGroup.getSelectedItem() : null;

       

        Integer editingId = patientEnModification;
        boolean editing = editingId != null;
        String url = "jdbc:mysql://127.0.0.1:3306/hospital_patient_db";
        String patientSql = editing
                ? "UPDATE patients SET full_name=?, age=?, gender=?, address=?, "
                    + "phone=?, blood_group=?, diagnosis_notes=? WHERE patient_id=?"
                : "INSERT INTO patients (full_name, age, gender, address, phone, "
                    + "blood_group, diagnosis_notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String historySql = "INSERT INTO patient_history "
                + "(patient_id, action_name, diagnosis_notes) VALUES (?, ?, ?)";

        long patientId;try (java.sql.Connection connection = ouvrirConnexion()) {
            connection.setAutoCommit(false);

            try {
                try (java.sql.PreparedStatement patient = connection.prepareStatement(
                            patientSql, editing ? java.sql.Statement.NO_GENERATED_KEYS
                                                : java.sql.Statement.RETURN_GENERATED_KEYS);
                     java.sql.PreparedStatement history = connection.prepareStatement(historySql)) {
                    patient.setString(1, fullName);
                    patient.setInt(2, age);
                    patient.setString(3, gender);
                    patient.setString(4, address);
                    patient.setString(5, phone);
                    patient.setString(6, bloodGroup);
                    patient.setString(7, notes);

                    if (editing) {
                        patientId = editingId;
                        patient.setLong(8, patientId);
                        if (patient.executeUpdate() == 0) {
                            throw new java.sql.SQLException("No patient was updated.");
                        }
                    } else {
                        patient.executeUpdate();
                        try (java.sql.ResultSet keys = patient.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new java.sql.SQLException("No patient ID was generated.");
                            }
                            patientId = keys.getLong(1);
                        }
                    }

                    history.setLong(1, patientId);
                    history.setString(2, editing ? "Updated" : "Registered");
                    history.setString(3, notes);
                    history.executeUpdate();
                }
                connection.commit();
            } catch (java.sql.SQLException ex) {
                try {
                    connection.rollback();
                } catch (java.sql.SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        } catch (java.sql.SQLException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "MySQL error: " + ex.getMessage());
            return;
        }

        txtFullName.setText("");
        txtPatientAgeInput.setText("");
        cmbGender.setSelectedIndex(0);
        txtAddress.setText("");
        txtPhone.setText("");
        cmbBloodGroup.setSelectedIndex(0);
        jTextArea1.setText("");
        patientEnModification = null;
        btnRegister.setText("Register");

        javax.swing.JOptionPane.showMessageDialog(this,
                (editing ? "Patient updated. ID: " : "Patient registered. ID: ") + patientId);


    }//GEN-LAST:event_txtAddressActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
                   savePatient();
    }//GEN-LAST:event_btnRegisterActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new RegisterPatient().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnRegister;
    private javax.swing.JComboBox<String> cmbBloodGroup;
    private javax.swing.JComboBox<String> cmbGender;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JLabel lblAddress;
    private javax.swing.JLabel lblAge;
    private javax.swing.JLabel lblBloodGroup;
    private javax.swing.JLabel lblDiagnosisNotes;
    private javax.swing.JLabel lblFullName;
    private javax.swing.JLabel lblGender;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JScrollPane txtDiagnosisNotes;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtPatientAgeInput;
    private javax.swing.JTextField txtPhone;
    // End of variables declaration//GEN-END:variables

}



