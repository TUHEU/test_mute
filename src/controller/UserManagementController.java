package controller;

import dao.DoctorDAO;
import dao.PatientDAO;
import dao.UserDAO;
import model.Doctor;
import model.Patient;
import model.User;
import util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class UserManagementController {

    private final UserDAO    userDAO    = new UserDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO  doctorDAO  = new DoctorDAO();

    private TableView<User> table;
    private TextField searchField;
    private BorderPane view;

    public UserManagementController() { buildUI(); }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color: #F0F4FF;");

        // ── Toolbar ──────────────────────────────────────────────────────────
        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        searchField = new TextField();
        searchField.setPromptText("🔍  Search users...");
        searchField.setStyle(
                "-fx-font-size: 13px; -fx-padding: 9 14; -fx-background-radius: 9px;" +
                        "-fx-border-color: #E0E3F0; -fx-border-radius: 9px; -fx-background-color: white;" +
                        "-fx-pref-width: 220px;"
        );
        searchField.textProperty().addListener((o, ov, nv) -> refreshTable());

        HBox stats = new HBox(8);
        stats.setAlignment(Pos.CENTER_LEFT);
        stats.getChildren().addAll(
                badge("Patients", userDAO.countByRole("PATIENT"), "#10B981"),
                badge("Doctors",  userDAO.countByRole("DOCTOR"),  "#3B82F6"),
                badge("Admins",   userDAO.countByRole("ADMIN"),   "#8B5CF6")
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ── Three add buttons ─────────────────────────────────────────────────
        Button addPatientBtn = addButton("➕  Add Patient", "#10B981");
        Button addDoctorBtn  = addButton("➕  Add Doctor",  "#3B82F6");
        Button addAdminBtn   = addButton("➕  Add Admin",   "#8B5CF6");

        addPatientBtn.setOnAction(e -> showAddPatientDialog());
        addDoctorBtn.setOnAction(e  -> showAddDoctorDialog());
        addAdminBtn.setOnAction(e   -> showAddAdminDialog());

        toolbar.getChildren().addAll(searchField, spacer, stats, addPatientBtn, addDoctorBtn, addAdminBtn);

        // ── Table card ────────────────────────────────────────────────────────
        table = buildTable();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox content = new VBox(0);
        content.setStyle(
                "-fx-background-color: white; -fx-background-radius: 14px;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 12, 0, 0, 3);"
        );
        Label header = new Label("All System Users");
        header.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1A1A2E;" +
                        "-fx-padding: 16 18 12 18; -fx-border-color: #F0F2FA; -fx-border-width: 0 0 1 0;"
        );
        content.getChildren().addAll(header, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(content);
        refreshTable();
    }

    // ════════════════════════════════════════════════════════════════════════
    // ADD PATIENT DIALOG
    // ════════════════════════════════════════════════════════════════════════
    private void showAddPatientDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Patient");
        dialog.getDialogPane().setPrefWidth(480);

        ButtonType saveType = new ButtonType("Add Patient", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        styleDialogButton(dialog, saveType, "#10B981");

        // Account fields
        TextField usernameF  = field("Username *");
        PasswordField passF  = new PasswordField(); passF.setPromptText("Password *"); passF.setStyle(fieldStyle());
        PasswordField confirmF = new PasswordField(); confirmF.setPromptText("Confirm Password *"); confirmF.setStyle(fieldStyle());
        TextField emailF     = field("Email *");
        TextField phoneF     = field("Phone");

        // Patient profile fields
        TextField firstNameF = field("First Name *");
        TextField lastNameF  = field("Last Name *");
        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth");
        dobPicker.setStyle(fieldStyle());
        dobPicker.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> genderCB = new ComboBox<>();
        genderCB.getItems().addAll("MALE", "FEMALE", "OTHER");
        genderCB.setPromptText("Gender");
        genderCB.setStyle(fieldStyle()); genderCB.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> bloodCB = new ComboBox<>();
        bloodCB.getItems().addAll("A+","A-","B+","B-","AB+","AB-","O+","O-");
        bloodCB.setPromptText("Blood Type");
        bloodCB.setStyle(fieldStyle()); bloodCB.setMaxWidth(Double.MAX_VALUE);

        TextField addressF      = field("Address");
        TextField emergencyNameF = field("Emergency Contact Name");
        TextField emergencyPhF  = field("Emergency Contact Phone");
        TextField insuranceF    = field("Insurance Number");

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        box.getChildren().addAll(
                sectionLabel("LOGIN ACCOUNT"),
                row(labeled("USERNAME", usernameF), labeled("EMAIL", emailF)),
                row(labeled("PASSWORD", passF),     labeled("CONFIRM PASSWORD", confirmF)),
                labeled("PHONE", phoneF),
                sectionLabel("PATIENT PROFILE"),
                row(labeled("FIRST NAME", firstNameF), labeled("LAST NAME", lastNameF)),
                row(labeled("DATE OF BIRTH", dobPicker), labeled("GENDER", genderCB)),
                row(labeled("BLOOD TYPE", bloodCB),    labeled("ADDRESS", addressF)),
                row(labeled("EMERGENCY CONTACT", emergencyNameF), labeled("EMERGENCY PHONE", emergencyPhF)),
                labeled("INSURANCE NUMBER", insuranceF)
        );

        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(460);
        dialog.getDialogPane().setContent(scroll);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;

            // Validate
            if (usernameF.getText().isBlank())  { AlertUtil.showError("Validation", "Username is required.");        return null; }
            if (passF.getText().isBlank())       { AlertUtil.showError("Validation", "Password is required.");        return null; }
            if (!passF.getText().equals(confirmF.getText())) { AlertUtil.showError("Validation", "Passwords do not match."); return null; }
            if (emailF.getText().isBlank())      { AlertUtil.showError("Validation", "Email is required.");           return null; }
            if (firstNameF.getText().isBlank())  { AlertUtil.showError("Validation", "First name is required.");      return null; }
            if (lastNameF.getText().isBlank())   { AlertUtil.showError("Validation", "Last name is required.");       return null; }
            if (userDAO.findByUsername(usernameF.getText().trim()) != null) {
                AlertUtil.showError("Validation", "Username already exists."); return null;
            }

            // Create user account
            User user = new User();
            user.setUsername(usernameF.getText().trim());
            user.setPassword(passF.getText());
            user.setRole("PATIENT");
            user.setEmail(emailF.getText().trim());
            user.setPhone(phoneF.getText().trim());
            user.setActive(true);
            int userId = userDAO.insert(user);

            if (userId < 0) { AlertUtil.showError("Error", "Could not create user account."); return null; }

            // Create patient profile
            Patient patient = new Patient();
            patient.setUserId(userId);
            patient.setFirstName(firstNameF.getText().trim());
            patient.setLastName(lastNameF.getText().trim());
            patient.setDateOfBirth(dobPicker.getValue());
            patient.setGender(genderCB.getValue());
            patient.setBloodType(bloodCB.getValue());
            patient.setAddress(addressF.getText().trim());
            patient.setEmergencyContact(emergencyNameF.getText().trim());
            patient.setEmergencyPhone(emergencyPhF.getText().trim());
            patient.setInsuranceNumber(insuranceF.getText().trim());

            int patientId = patientDAO.insert(patient);
            if (patientId > 0) {
                AlertUtil.showInfo("Success", "Patient '" + firstNameF.getText().trim() + " " + lastNameF.getText().trim() + "' added successfully.");
                refreshTable();
            } else {
                AlertUtil.showError("Error", "Could not create patient profile.");
            }
            return null;
        });

        dialog.showAndWait();
    }

    // ════════════════════════════════════════════════════════════════════════
    // ADD DOCTOR DIALOG
    // ════════════════════════════════════════════════════════════════════════
    private void showAddDoctorDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Doctor");
        dialog.getDialogPane().setPrefWidth(480);

        ButtonType saveType = new ButtonType("Add Doctor", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        styleDialogButton(dialog, saveType, "#3B82F6");

        // Account fields
        TextField usernameF  = field("Username *");
        PasswordField passF  = new PasswordField(); passF.setPromptText("Password *"); passF.setStyle(fieldStyle());
        PasswordField confirmF = new PasswordField(); confirmF.setPromptText("Confirm Password *"); confirmF.setStyle(fieldStyle());
        TextField emailF     = field("Email *");
        TextField phoneF     = field("Phone");

        // Doctor profile fields
        TextField firstNameF  = field("First Name *");
        TextField lastNameF   = field("Last Name *");
        TextField licenseF    = field("License Number *");
        TextField yearsExpF   = field("Years Experience");
        TextField feeF        = field("Consultation Fee");
        TextArea  bioF        = new TextArea(); bioF.setPromptText("Bio / Description"); bioF.setPrefRowCount(3); bioF.setStyle(fieldStyle());

        // Specialization dropdown
        ComboBox<String> specCB = new ComboBox<>();
        List<String[]> specs = doctorDAO.getSpecializations();
        for (String[] s : specs) specCB.getItems().add(s[0] + " - " + s[1]);
        specCB.setPromptText("Select Specialization *");
        specCB.setStyle(fieldStyle()); specCB.setMaxWidth(Double.MAX_VALUE);

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        box.getChildren().addAll(
                sectionLabel("LOGIN ACCOUNT"),
                row(labeled("USERNAME", usernameF), labeled("EMAIL", emailF)),
                row(labeled("PASSWORD", passF),     labeled("CONFIRM PASSWORD", confirmF)),
                labeled("PHONE", phoneF),
                sectionLabel("DOCTOR PROFILE"),
                row(labeled("FIRST NAME", firstNameF), labeled("LAST NAME", lastNameF)),
                labeled("SPECIALIZATION", specCB),
                row(labeled("LICENSE NUMBER", licenseF), labeled("YEARS EXPERIENCE", yearsExpF)),
                labeled("CONSULTATION FEE ($)", feeF),
                labeled("BIO", bioF)
        );

        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(460);
        dialog.getDialogPane().setContent(scroll);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;

            // Validate
            if (usernameF.getText().isBlank())  { AlertUtil.showError("Validation", "Username is required.");        return null; }
            if (passF.getText().isBlank())       { AlertUtil.showError("Validation", "Password is required.");        return null; }
            if (!passF.getText().equals(confirmF.getText())) { AlertUtil.showError("Validation", "Passwords do not match."); return null; }
            if (emailF.getText().isBlank())      { AlertUtil.showError("Validation", "Email is required.");           return null; }
            if (firstNameF.getText().isBlank())  { AlertUtil.showError("Validation", "First name is required.");      return null; }
            if (lastNameF.getText().isBlank())   { AlertUtil.showError("Validation", "Last name is required.");       return null; }
            if (licenseF.getText().isBlank())    { AlertUtil.showError("Validation", "License number is required.");  return null; }
            if (specCB.getValue() == null)       { AlertUtil.showError("Validation", "Please select a specialization."); return null; }
            if (userDAO.findByUsername(usernameF.getText().trim()) != null) {
                AlertUtil.showError("Validation", "Username already exists."); return null;
            }

            // Create user account
            User user = new User();
            user.setUsername(usernameF.getText().trim());
            user.setPassword(passF.getText());
            user.setRole("DOCTOR");
            user.setEmail(emailF.getText().trim());
            user.setPhone(phoneF.getText().trim());
            user.setActive(true);
            int userId = userDAO.insert(user);

            if (userId < 0) { AlertUtil.showError("Error", "Could not create user account."); return null; }

            // Parse specialization id from "1 - Cardiology"
            int specId = Integer.parseInt(specCB.getValue().split(" - ")[0].trim());

            // Parse optional numbers
            int yearsExp = 0;
            double fee   = 0.0;
            try { yearsExp = Integer.parseInt(yearsExpF.getText().trim()); } catch (Exception ignored) {}
            try { fee      = Double.parseDouble(feeF.getText().trim()); }    catch (Exception ignored) {}

            // Create doctor profile
            Doctor doctor = new Doctor();
            doctor.setUserId(userId);
            doctor.setFirstName(firstNameF.getText().trim());
            doctor.setLastName(lastNameF.getText().trim());
            doctor.setSpecializationId(specId);
            doctor.setLicenseNumber(licenseF.getText().trim());
            doctor.setYearsExperience(yearsExp);
            doctor.setConsultationFee(fee);
            doctor.setBio(bioF.getText().trim());

            int doctorId = doctorDAO.insert(doctor);
            if (doctorId > 0) {
                AlertUtil.showInfo("Success", "Dr. " + firstNameF.getText().trim() + " " + lastNameF.getText().trim() + " added successfully.");
                refreshTable();
            } else {
                AlertUtil.showError("Error", "Could not create doctor profile.");
            }
            return null;
        });

        dialog.showAndWait();
    }

    // ════════════════════════════════════════════════════════════════════════
    // ADD ADMIN DIALOG
    // ════════════════════════════════════════════════════════════════════════
    private void showAddAdminDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Admin");
        dialog.getDialogPane().setPrefWidth(420);

        ButtonType saveType = new ButtonType("Add Admin", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        styleDialogButton(dialog, saveType, "#8B5CF6");

        TextField usernameF    = field("Username *");
        PasswordField passF    = new PasswordField(); passF.setPromptText("Password *"); passF.setStyle(fieldStyle());
        PasswordField confirmF = new PasswordField(); confirmF.setPromptText("Confirm Password *"); confirmF.setStyle(fieldStyle());
        TextField emailF       = field("Email *");
        TextField phoneF       = field("Phone");

        VBox box = new VBox(12);
        box.setPadding(new Insets(24));
        Label info = new Label("Create a new Admin account with full system access.");
        info.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B7280; -fx-wrap-text: true;");
        info.setWrapText(true);

        box.getChildren().addAll(
                info,
                labeled("USERNAME", usernameF),
                labeled("EMAIL", emailF),
                labeled("PASSWORD", passF),
                labeled("CONFIRM PASSWORD", confirmF),
                labeled("PHONE", phoneF)
        );
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;

            if (usernameF.getText().isBlank())   { AlertUtil.showError("Validation", "Username is required.");   return null; }
            if (passF.getText().isBlank())        { AlertUtil.showError("Validation", "Password is required.");   return null; }
            if (!passF.getText().equals(confirmF.getText())) { AlertUtil.showError("Validation", "Passwords do not match."); return null; }
            if (emailF.getText().isBlank())       { AlertUtil.showError("Validation", "Email is required.");      return null; }
            if (userDAO.findByUsername(usernameF.getText().trim()) != null) {
                AlertUtil.showError("Validation", "Username already exists."); return null;
            }

            User admin = new User();
            admin.setUsername(usernameF.getText().trim());
            admin.setPassword(passF.getText());
            admin.setRole("ADMIN");
            admin.setEmail(emailF.getText().trim());
            admin.setPhone(phoneF.getText().trim());
            admin.setActive(true);

            int newId = userDAO.insert(admin);
            if (newId > 0) {
                AlertUtil.showInfo("Success", "Admin '" + usernameF.getText().trim() + "' created successfully.");
                refreshTable();
            } else {
                AlertUtil.showError("Error", "Could not create admin account.");
            }
            return null;
        });

        dialog.showAndWait();
    }

    // ════════════════════════════════════════════════════════════════════════
    // TABLE
    // ════════════════════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private TableView<User> buildTable() {
        TableView<User> t = new TableView<>();

        TableColumn<User, String> idCol = new TableColumn<>("#");
        idCol.setCellValueFactory(cd -> new SimpleStringProperty(String.valueOf(cd.getValue().getId())));
        idCol.setMaxWidth(50);

        TableColumn<User, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getUsername()));

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getRole()));
        roleCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) { setText(null); setStyle(""); return; }
                setText(r);
                setStyle(switch (r) {
                    case "ADMIN"   -> "-fx-text-fill: #8B5CF6; -fx-font-weight: bold;";
                    case "DOCTOR"  -> "-fx-text-fill: #3B82F6; -fx-font-weight: bold;";
                    case "PATIENT" -> "-fx-text-fill: #10B981; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });
        roleCol.setMaxWidth(100);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmail()));

        TableColumn<User, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPhone()));

        TableColumn<User, String> activeCol = new TableColumn<>("Status");
        activeCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().isActive() ? "✅ Active" : "❌ Inactive"));
        activeCol.setMaxWidth(90);

        TableColumn<User, String> createdCol = new TableColumn<>("Created At");
        createdCol.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getCreatedAt() != null
                        ? cd.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                        : ""));

        TableColumn<User, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(200);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button toggleBtn = new Button();
            private final Button resetBtn  = new Button("🔑 Reset Pwd");
            private final HBox box = new HBox(6, toggleBtn, resetBtn);
            {
                resetBtn.setStyle(
                        "-fx-background-color: transparent; -fx-border-color: #CBD5E0;" +
                                "-fx-border-radius: 7px; -fx-background-radius: 7px; -fx-font-size: 11px;" +
                                "-fx-cursor: hand; -fx-padding: 4 10;"
                );
                box.setAlignment(Pos.CENTER);
                toggleBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    u.setActive(!u.isActive());
                    userDAO.update(u);
                    refreshTable();
                });
                resetBtn.setOnAction(e -> showResetPasswordDialog(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                User u = getTableView().getItems().get(getIndex());
                if (u.isActive()) {
                    toggleBtn.setText("🔒 Deactivate");
                    toggleBtn.setStyle(dangerStyle());
                } else {
                    toggleBtn.setText("🔓 Activate");
                    toggleBtn.setStyle(successStyle());
                }
                setGraphic(box);
            }
        });

        t.getColumns().addAll(idCol, userCol, roleCol, emailCol, phoneCol, activeCol, createdCol, actionsCol);
        return t;
    }

    private void showResetPasswordDialog(User user) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Reset Password — " + user.getUsername());
        dialog.getDialogPane().setPrefWidth(380);
        ButtonType saveType = new ButtonType("Reset", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        Label info = new Label("Set a new password for " + user.getUsername());
        info.setStyle("-fx-font-size: 13px; -fx-text-fill: #4A5568;");
        PasswordField p1 = new PasswordField(); p1.setPromptText("New password");    p1.setStyle(fieldStyle());
        PasswordField p2 = new PasswordField(); p2.setPromptText("Confirm password"); p2.setStyle(fieldStyle());
        box.getChildren().addAll(info, labeled("NEW PASSWORD", p1), labeled("CONFIRM", p2));
        dialog.getDialogPane().setContent(box);
        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;
            if (p1.getText().isBlank()) { AlertUtil.showError("Validation", "Password cannot be empty."); return null; }
            if (!p1.getText().equals(p2.getText())) { AlertUtil.showError("Validation", "Passwords do not match."); return null; }
            boolean ok = userDAO.updatePassword(user.getId(), p1.getText());
            if (ok) AlertUtil.showInfo("Success", "Password reset successfully.");
            else    AlertUtil.showError("Error",   "Could not reset password.");
            return p1.getText();
        });
        dialog.showAndWait();
    }

    private void refreshTable() {
        table.getItems().clear();
        String q = searchField.getText().trim().toLowerCase();
        List<User> users = userDAO.findAll();
        if (!q.isBlank()) {
            users.removeIf(u -> !u.getUsername().toLowerCase().contains(q) &&
                    !u.getEmail().toLowerCase().contains(q) &&
                    !u.getRole().toLowerCase().contains(q));
        }
        table.getItems().addAll(users);
    }

    // ════════════════════════════════════════════════════════════════════════
    // HELPERS
    // ════════════════════════════════════════════════════════════════════════
    private Button addButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: " + color + "; -fx-text-fill: white;" +
                        "-fx-font-size: 13px; -fx-font-weight: bold;" +
                        "-fx-background-radius: 9px; -fx-padding: 9 16; -fx-cursor: hand;"
        );
        return btn;
    }

    private Label badge(String role, int count, String color) {
        Label l = new Label(role + ": " + count);
        l.setStyle(
                "-fx-background-color: " + color + "18; -fx-border-color: " + color + "55;" +
                        "-fx-border-radius: 12px; -fx-background-radius: 12px;" +
                        "-fx-padding: 5 12; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + color + ";"
        );
        return l;
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(fieldStyle());
        return tf;
    }

    private String fieldStyle() {
        return "-fx-font-size: 13px; -fx-padding: 10 14; -fx-background-radius: 9px;" +
                "-fx-border-color: #E0E3F0; -fx-border-radius: 9px; -fx-background-color: #FAFBFF;";
    }

    private VBox labeled(String labelText, Control field) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #9CA3AF;");
        VBox vb = new VBox(4, lbl, field);
        HBox.setHgrow(vb, Priority.ALWAYS);
        return vb;
    }

    private HBox row(VBox left, VBox right) {
        HBox h = new HBox(10, left, right);
        HBox.setHgrow(left,  Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        return h;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #6C3DE8;" +
                        "-fx-padding: 8 0 2 0; -fx-border-color: #E0E3F0; -fx-border-width: 0 0 1 0;"
        );
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }

    private void styleDialogButton(Dialog<?> dialog, ButtonType type, String color) {
        dialog.getDialogPane().lookupButton(type).setStyle(
                "-fx-background-color: " + color + "; -fx-text-fill: white;" +
                        "-fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 8 18; -fx-cursor: hand;"
        );
    }

    private String dangerStyle() {
        return "-fx-background-color: #FFF1F2; -fx-text-fill: #E11D48; -fx-border-color: #FECDD3;" +
                "-fx-border-radius: 7px; -fx-background-radius: 7px; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 10;";
    }
    private String successStyle() {
        return "-fx-background-color: #F0FDF4; -fx-text-fill: #16A34A; -fx-border-color: #BBF7D0;" +
                "-fx-border-radius: 7px; -fx-background-radius: 7px; -fx-font-size: 11px; -fx-cursor: hand; -fx-padding: 4 10;";
    }

    public BorderPane getView() { return view; }
}