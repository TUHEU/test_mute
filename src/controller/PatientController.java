package controller;

import dao.HealthRecordDAO;
import dao.PatientDAO;
import dao.UserDAO;
import model.HealthRecord;
import model.Patient;
import model.User;
import util.AlertUtil;
import util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientController {

    private final PatientDAO      patientDAO = new PatientDAO();
    private final UserDAO         userDAO    = new UserDAO();
    private final HealthRecordDAO recordDAO  = new HealthRecordDAO();
    private final SessionManager  session    = SessionManager.getInstance();

    private TableView<Patient> table;
    private TextField searchField;
    private BorderPane view;

    // ── Palette ────────────────────────────────────────────────────────────
    private static final String PAGE_BG = "#0D1424";
    private static final String CARD_BG = "#0A1628";
    private static final String TEAL    = "#00D4AA";
    private static final String BLUE    = "#1A6EFA";
    private static final String TEXT_W  = "#EEF2FF";
    private static final String TEXT_DIM = "#6B7A99";

    public PatientController() { buildUI(); }

    private void buildUI() {
        view = new BorderPane();
        view.setPadding(new Insets(24));
        view.setStyle("-fx-background-color:" + PAGE_BG + ";");

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(0, 0, 16, 0));

        searchField = new TextField();
        searchField.setPromptText("🔍  Search patients...");
        searchField.setStyle(darkInput());
        searchField.textProperty().addListener((o, ov, nv) -> refreshTable(nv));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        User user = session.getCurrentUser();

        // Admin and Doctor can register patients
        if (user.isAdmin() || user.isDoctor()) {
            Button addBtn = new Button("➕  Register Patient");
            addBtn.setStyle(accentBtn(TEAL, BLUE));
            addBtn.setOnMouseEntered(e -> addBtn.setStyle(accentBtnHov(TEAL)));
            addBtn.setOnMouseExited(e  -> addBtn.setStyle(accentBtn(TEAL, BLUE)));
            addBtn.setOnAction(e -> showPatientForm(null));
            toolbar.getChildren().addAll(searchField, spacer, addBtn);
        } else {
            toolbar.getChildren().addAll(searchField, spacer);
        }

        table = buildTable();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        VBox content = new VBox(0);
        content.setStyle(
            "-fx-background-color:" + CARD_BG + ";-fx-background-radius:16px;" +
            "-fx-border-color:rgba(255,255,255,0.06);-fx-border-radius:16px;-fx-border-width:1;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),18,0,0,4);");

        HBox contentHeader = new HBox(12);
        contentHeader.setAlignment(Pos.CENTER_LEFT);
        contentHeader.setStyle("-fx-padding:16 18 12 18;-fx-border-color:rgba(255,255,255,0.05);-fx-border-width:0 0 1 0;");
        Label header = new Label("All Registered Patients");
        header.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_W + ";");
        contentHeader.getChildren().add(header);

        content.getChildren().addAll(contentHeader, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        view.setTop(toolbar);
        view.setCenter(content);
        refreshTable("");
    }

    @SuppressWarnings("unchecked")
    private TableView<Patient> buildTable() {
        TableView<Patient> t = new TableView<>();
        t.setStyle("-fx-background-color:transparent;-fx-background:transparent;" +
            "-fx-table-cell-border-color:rgba(255,255,255,0.04);");
        t.setPlaceholder(new Label("No patients found"));

        User user = session.getCurrentUser();

        TableColumn<Patient,String> idCol = new TableColumn<>("#");
        idCol.setCellValueFactory(cd -> new SimpleStringProperty(String.valueOf(cd.getValue().getId())));
        idCol.setMaxWidth(50);

        TableColumn<Patient,String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getFullName()));

        TableColumn<Patient,String> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(cd -> new SimpleStringProperty(String.valueOf(cd.getValue().getAge())));
        ageCol.setMaxWidth(60);

        TableColumn<Patient,String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getGender()));
        genderCol.setMaxWidth(80);

        TableColumn<Patient,String> bloodCol = new TableColumn<>("Blood");
        bloodCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getBloodType()));
        bloodCol.setMaxWidth(65);
        bloodCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty); if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle("-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;");
            }
        });

        TableColumn<Patient,String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getEmail()));

        TableColumn<Patient,String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPhone()));

        // Actions column — includes Medical History button for Admin and Doctor
        TableColumn<Patient,Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button histBtn   = new Button("📋 History");
            private final Button editBtn   = new Button("✏ Edit");
            private final Button deleteBtn = new Button("🗑");
            private final HBox box;

            {
                histBtn.setStyle(tealOutlineBtn());
                histBtn.setOnMouseEntered(e -> histBtn.setStyle(tealOutlineBtnHov()));
                histBtn.setOnMouseExited(e  -> histBtn.setStyle(tealOutlineBtn()));
                histBtn.setOnAction(e -> showMedicalHistory(getTableView().getItems().get(getIndex())));

                editBtn.setStyle(blueOutlineBtn());
                editBtn.setOnAction(e -> showPatientForm(getTableView().getItems().get(getIndex())));

                deleteBtn.setStyle(dangerBtn());
                deleteBtn.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    if (AlertUtil.showConfirm("Delete Patient", "Delete " + p.getFullName() + "?")) {
                        patientDAO.delete(p.getId());
                        userDAO.delete(p.getUserId());
                        refreshTable(searchField.getText());
                    }
                });

                // Admin sees all 3; Doctor sees history + edit; otherwise just history
                if (user.isAdmin()) {
                    box = new HBox(6, histBtn, editBtn, deleteBtn);
                } else if (user.isDoctor()) {
                    box = new HBox(6, histBtn, editBtn);
                } else {
                    box = new HBox(6, histBtn);
                }
                box.setAlignment(Pos.CENTER_LEFT);
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
        actionsCol.setMinWidth(user.isAdmin() ? 210 : user.isDoctor() ? 160 : 110);

        t.getColumns().addAll(idCol, nameCol, ageCol, genderCol, bloodCol, emailCol, phoneCol, actionsCol);
        return t;
    }

    // ── MEDICAL HISTORY VIEWER (Admin + Doctor) ───────────────────────────
    private void showMedicalHistory(Patient patient) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Medical History — " + patient.getFullName());
        dialog.getDialogPane().setPrefWidth(820);
        dialog.getDialogPane().setPrefHeight(620);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setStyle(
            "-fx-background-color:#0A1628;" +
            "-fx-border-color:rgba(0,212,170,0.2);-fx-border-width:1;");

        VBox container = new VBox(0);
        container.setStyle("-fx-background-color:#0A1628;");

        // ── Header banner ───────────────────────────────────────────────
        HBox headerBanner = new HBox(16);
        headerBanner.setAlignment(Pos.CENTER_LEFT);
        headerBanner.setStyle(
            "-fx-background-color:linear-gradient(to right,rgba(0,212,170,0.12),transparent);" +
            "-fx-padding:20 24;-fx-border-color:rgba(0,212,170,0.15);-fx-border-width:0 0 1 0;");

        StackPane avatarBox = new StackPane();
        avatarBox.setStyle(
            "-fx-background-color:linear-gradient(to bottom right," + TEAL + "," + BLUE + ");" +
            "-fx-background-radius:28px;-fx-min-width:56px;-fx-min-height:56px;" +
            "-fx-max-width:56px;-fx-max-height:56px;" +
            "-fx-effect:dropshadow(gaussian," + TEAL + ",18,0.3,0,0);");
        String initials = (patient.getFirstName().substring(0,1) + patient.getLastName().substring(0,1)).toUpperCase();
        Text avatarTxt = new Text(initials);
        avatarTxt.setStyle("-fx-fill:white;-fx-font-size:20px;-fx-font-weight:bold;");
        avatarBox.getChildren().add(avatarTxt);

        VBox patInfo = new VBox(4);
        HBox.setHgrow(patInfo, Priority.ALWAYS);
        Label patName = new Label(patient.getFullName());
        patName.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_W + ";");
        HBox patMeta = new HBox(16);
        patMeta.setAlignment(Pos.CENTER_LEFT);
        String[] metas = {
            "🩸 " + (patient.getBloodType() != null ? patient.getBloodType() : "—"),
            "👤 " + (patient.getGender() != null ? patient.getGender() : "—"),
            "🎂 Age " + patient.getAge(),
            "📞 " + (patient.getPhone() != null ? patient.getPhone() : "—")
        };
        for (String m : metas) {
            Label ml = new Label(m);
            ml.setStyle(
                "-fx-font-size:11px;-fx-text-fill:" + TEAL + ";-fx-font-weight:bold;" +
                "-fx-background-color:rgba(0,212,170,0.1);-fx-background-radius:6px;" +
                "-fx-padding:3 8;-fx-border-color:rgba(0,212,170,0.2);-fx-border-radius:6px;");
            patMeta.getChildren().add(ml);
        }
        patInfo.getChildren().addAll(patName, patMeta);

        // Record count badge
        List<HealthRecord> records = recordDAO.findByPatient(patient.getId());
        Label countBadge = new Label(records.size() + "\nRecords");
        countBadge.setStyle(
            "-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:" + TEAL + ";" +
            "-fx-background-color:rgba(0,212,170,0.1);-fx-background-radius:10px;" +
            "-fx-padding:8 14;-fx-border-color:rgba(0,212,170,0.25);-fx-border-radius:10px;" +
            "-fx-alignment:center;");

        headerBanner.getChildren().addAll(avatarBox, patInfo, countBadge);

        // ── Records list ─────────────────────────────────────────────────
        if (records.isEmpty()) {
            VBox emptyState = new VBox(12);
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setPadding(new Insets(60));
            Text emptyIcon = new Text("📋");
            emptyIcon.setStyle("-fx-font-size:48px;");
            Label emptyLbl = new Label("No health records found for this patient.");
            emptyLbl.setStyle("-fx-font-size:14px;-fx-text-fill:" + TEXT_DIM + ";");
            emptyState.getChildren().addAll(emptyIcon, emptyLbl);
            container.getChildren().addAll(headerBanner, emptyState);
        } else {
            VBox recordsList = new VBox(12);
            recordsList.setPadding(new Insets(20, 20, 20, 20));
            recordsList.setStyle("-fx-background-color:" + PAGE_BG + ";");

            for (HealthRecord r : records) {
                recordsList.getChildren().add(buildRecordCard(r));
            }

            ScrollPane recordsScroll = new ScrollPane(recordsList);
            recordsScroll.setFitToWidth(true);
            recordsScroll.setStyle("-fx-background-color:transparent;-fx-background:transparent;");
            VBox.setVgrow(recordsScroll, Priority.ALWAYS);
            container.getChildren().addAll(headerBanner, recordsScroll);
        }

        ScrollPane outer = new ScrollPane(container);
        outer.setFitToWidth(true);
        outer.setStyle("-fx-background-color:#0A1628;-fx-background:transparent;");
        dialog.getDialogPane().setContent(outer);
        dialog.showAndWait();
    }

    private VBox buildRecordCard(HealthRecord r) {
        VBox card = new VBox(0);
        card.setStyle(
            "-fx-background-color:" + CARD_BG + ";-fx-background-radius:14px;" +
            "-fx-border-color:rgba(0,212,170,0.12);-fx-border-radius:14px;-fx-border-width:1;");

        // Card header row
        HBox cardHead = new HBox(12);
        cardHead.setAlignment(Pos.CENTER_LEFT);
        cardHead.setStyle(
            "-fx-padding:14 18;-fx-border-color:rgba(255,255,255,0.05);-fx-border-width:0 0 1 0;");

        // Date pill
        Label dateLbl = new Label(r.getRecordDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        dateLbl.setStyle(
            "-fx-font-size:11px;-fx-font-weight:bold;-fx-text-fill:" + TEAL + ";" +
            "-fx-background-color:rgba(0,212,170,0.1);-fx-background-radius:6px;" +
            "-fx-padding:4 10;-fx-border-color:rgba(0,212,170,0.2);-fx-border-radius:6px;");

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label docLbl = new Label("🩺 " + r.getDoctorName());
        docLbl.setStyle("-fx-font-size:12px;-fx-text-fill:#8896B0;");
        cardHead.getChildren().addAll(dateLbl, sp, docLbl);

        // Card body grid
        GridPane grid = new GridPane();
        grid.setHgap(28); grid.setVgap(10);
        grid.setPadding(new Insets(16, 18, 18, 18));

        int col = 0, row = 0;
        String[][] fields = {
            {"Diagnosis",      r.getDiagnosis()},
            {"Symptoms",       r.getSymptoms()},
            {"Treatment",      r.getTreatment()},
            {"Prescription",   r.getPrescription()},
            {"Blood Pressure", r.getBloodPressure()},
            {"Heart Rate",     r.getHeartRate()     != null ? r.getHeartRate() + " bpm" : null},
            {"Temperature",    r.getTemperature()   != null ? r.getTemperature() + " °C" : null},
            {"Weight",         r.getWeight()        != null ? r.getWeight() + " kg"     : null},
            {"Height",         r.getHeight()        != null ? r.getHeight() + " cm"     : null},
            {"Notes",          r.getNotes()},
        };

        for (String[] f : fields) {
            String val = f[1];
            if (val == null || val.isBlank()) continue;

            VBox cell = new VBox(3);
            Label key = new Label(f[0]);
            key.setStyle("-fx-font-size:10px;-fx-font-weight:bold;-fx-text-fill:" + TEXT_DIM + ";-fx-letter-spacing:0.8px;");
            Label value = new Label(val);
            value.setStyle("-fx-font-size:13px;-fx-text-fill:" + TEXT_W + ";");
            value.setWrapText(true);
            cell.getChildren().addAll(key, value);
            grid.add(cell, col, row);

            col++;
            if (col >= 3) { col = 0; row++; }
        }

        card.getChildren().addAll(cardHead, grid);
        return card;
    }

    private void refreshTable(String query) {
        table.getItems().clear();
        List<Patient> patients = query == null || query.isBlank()
            ? patientDAO.findAll()
            : patientDAO.search(query);
        table.getItems().addAll(patients);
    }

    private void showPatientForm(Patient existing) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Register New Patient" : "Edit Patient");
        dialog.getDialogPane().setPrefWidth(520);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);
        dialog.getDialogPane().lookupButton(saveType).setStyle(
            "-fx-background-color:linear-gradient(to right," + TEAL + "," + BLUE + ");" +
            "-fx-text-fill:#050D1A;-fx-font-weight:bold;" +
            "-fx-background-radius:8px;-fx-padding:8 18;-fx-cursor:hand;");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12); grid.setPadding(new Insets(20));

        TextField fnField    = field("First Name");
        TextField lnField    = field("Last Name");
        TextField emailField = field("Email");
        TextField phoneField = field("Phone");
        TextField addrField  = field("Address");
        TextField bloodField = field("Blood Type (A+, B-, ...)");
        TextField ecField    = field("Emergency Contact Name");
        TextField epField    = field("Emergency Phone");
        TextField insField   = field("Insurance Number");
        DatePicker dobPicker = new DatePicker();
        dobPicker.setPromptText("Date of Birth"); dobPicker.setPrefWidth(240);
        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("MALE", "FEMALE", "OTHER");
        genderBox.setPromptText("Gender"); genderBox.setPrefWidth(240);

        TextField userField   = field("Username");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password"); passField.setPrefWidth(240);

        if (existing != null) {
            fnField.setText(existing.getFirstName());
            lnField.setText(existing.getLastName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
            addrField.setText(existing.getAddress() != null ? existing.getAddress() : "");
            bloodField.setText(existing.getBloodType() != null ? existing.getBloodType() : "");
            ecField.setText(existing.getEmergencyContact() != null ? existing.getEmergencyContact() : "");
            epField.setText(existing.getEmergencyPhone() != null ? existing.getEmergencyPhone() : "");
            insField.setText(existing.getInsuranceNumber() != null ? existing.getInsuranceNumber() : "");
            if (existing.getDateOfBirth() != null) dobPicker.setValue(existing.getDateOfBirth());
            genderBox.setValue(existing.getGender());
            userField.setDisable(true); passField.setDisable(true);
        }

        int row = 0;
        grid.add(lbl("First Name*"),       0, row); grid.add(fnField,    1, row++);
        grid.add(lbl("Last Name*"),        0, row); grid.add(lnField,    1, row++);
        grid.add(lbl("Email*"),            0, row); grid.add(emailField, 1, row++);
        grid.add(lbl("Phone"),             0, row); grid.add(phoneField, 1, row++);
        grid.add(lbl("Gender"),            0, row); grid.add(genderBox,  1, row++);
        grid.add(lbl("Date of Birth"),     0, row); grid.add(dobPicker,  1, row++);
        grid.add(lbl("Blood Type"),        0, row); grid.add(bloodField, 1, row++);
        grid.add(lbl("Address"),           0, row); grid.add(addrField,  1, row++);
        grid.add(lbl("Emergency Contact"), 0, row); grid.add(ecField,    1, row++);
        grid.add(lbl("Emergency Phone"),   0, row); grid.add(epField,    1, row++);
        grid.add(lbl("Insurance No."),     0, row); grid.add(insField,   1, row++);
        if (existing == null) {
            grid.add(new Separator(), 0, row++, 2, 1);
            grid.add(lbl("Username*"), 0, row); grid.add(userField, 1, row++);
            grid.add(lbl("Password*"), 0, row); grid.add(passField, 1, row++);
        }

        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true); sp.setStyle("-fx-background-color:transparent;");
        dialog.getDialogPane().setContent(sp);

        dialog.setResultConverter(btn -> {
            if (btn != saveType) return null;
            if (fnField.getText().isBlank() || lnField.getText().isBlank() || emailField.getText().isBlank()) {
                AlertUtil.showError("Validation", "First name, last name and email are required."); return null;
            }
            Patient p = existing != null ? existing : new Patient();
            p.setFirstName(fnField.getText().trim()); p.setLastName(lnField.getText().trim());
            p.setEmail(emailField.getText().trim()); p.setPhone(phoneField.getText().trim());
            p.setAddress(addrField.getText().trim()); p.setBloodType(bloodField.getText().trim());
            p.setGender(genderBox.getValue()); p.setDateOfBirth(dobPicker.getValue());
            p.setEmergencyContact(ecField.getText().trim()); p.setEmergencyPhone(epField.getText().trim());
            p.setInsuranceNumber(insField.getText().trim());
            if (existing == null) {
                if (userField.getText().isBlank() || passField.getText().isBlank()) {
                    AlertUtil.showError("Validation", "Username and password are required."); return null;
                }
                if (userDAO.findByUsername(userField.getText().trim()) != null) {
                    AlertUtil.showError("Validation", "Username already taken."); return null;
                }
                User u = new User();
                u.setUsername(userField.getText().trim()); u.setPassword(passField.getText().trim());
                u.setRole("PATIENT"); u.setEmail(emailField.getText().trim()); u.setPhone(phoneField.getText().trim());
                int uid = userDAO.insert(u); p.setUserId(uid);
                patientDAO.insert(p);
                util.VoiceAnnouncer.speakAppointment("New patient " + p.getFullName() + " has been registered successfully.");
                AlertUtil.showInfo("Success", "Patient registered successfully.");
            } else {
                patientDAO.update(p);
                User u = userDAO.findById(p.getUserId());
                if (u != null) { u.setEmail(p.getEmail()); u.setPhone(p.getPhone()); userDAO.update(u); }
                AlertUtil.showInfo("Success", "Patient updated successfully.");
            }
            return p;
        });

        dialog.showAndWait();
        refreshTable(searchField.getText());
    }

    // ── Style helpers ──────────────────────────────────────────────────────
    private TextField field(String p) { TextField tf = new TextField(); tf.setPromptText(p); tf.setPrefWidth(240); return tf; }
    private Label lbl(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:#94A3B8;");
        l.setMinWidth(140); return l;
    }
    private String darkInput() {
        return "-fx-font-size:13px;-fx-padding:9 14;-fx-background-radius:9px;" +
            "-fx-border-color:rgba(255,255,255,0.1);-fx-border-radius:9px;" +
            "-fx-background-color:rgba(255,255,255,0.05);" +
            "-fx-text-fill:" + TEXT_W + ";-fx-prompt-text-fill:" + TEXT_DIM + ";" +
            "-fx-pref-width:240px;";
    }
    private String tealOutlineBtn() {
        return "-fx-background-color:rgba(0,212,170,0.08);-fx-text-fill:" + TEAL + ";" +
            "-fx-border-color:rgba(0,212,170,0.3);-fx-border-radius:7px;" +
            "-fx-background-radius:7px;-fx-font-size:11px;-fx-cursor:hand;-fx-padding:4 10;";
    }
    private String tealOutlineBtnHov() {
        return "-fx-background-color:rgba(0,212,170,0.18);-fx-text-fill:" + TEAL + ";" +
            "-fx-border-color:rgba(0,212,170,0.6);-fx-border-radius:7px;" +
            "-fx-background-radius:7px;-fx-font-size:11px;-fx-cursor:hand;-fx-padding:4 10;";
    }
    private String blueOutlineBtn() {
        return "-fx-background-color:rgba(26,110,250,0.1);-fx-text-fill:" + BLUE + ";" +
            "-fx-border-color:rgba(26,110,250,0.3);-fx-border-radius:7px;" +
            "-fx-background-radius:7px;-fx-font-size:11px;-fx-cursor:hand;-fx-padding:4 10;";
    }
    private String dangerBtn() {
        return "-fx-background-color:rgba(239,68,68,0.1);-fx-text-fill:#EF4444;" +
            "-fx-border-color:rgba(239,68,68,0.3);-fx-border-radius:7px;" +
            "-fx-background-radius:7px;-fx-font-size:11px;-fx-cursor:hand;-fx-padding:4 10;";
    }
    private String accentBtn(String c1, String c2) {
        return "-fx-background-color:linear-gradient(to right," + c1 + "," + c2 + ");" +
            "-fx-text-fill:#050D1A;-fx-font-size:13px;-fx-font-weight:bold;" +
            "-fx-background-radius:9px;-fx-padding:9 18;-fx-cursor:hand;" +
            "-fx-effect:dropshadow(gaussian," + c1 + ",14,0.3,0,0);";
    }
    private String accentBtnHov(String c1) {
        return "-fx-background-color:linear-gradient(to right,#00F0C0,#1A80FF);" +
            "-fx-text-fill:#050D1A;-fx-font-size:13px;-fx-font-weight:bold;" +
            "-fx-background-radius:9px;-fx-padding:9 18;-fx-cursor:hand;" +
            "-fx-effect:dropshadow(gaussian," + c1 + ",20,0.5,0,0);";
    }

    public BorderPane getView() { return view; }
}
